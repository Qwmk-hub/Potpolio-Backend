package com.sungcheol.potpolio.content;

import java.time.Instant;
import java.util.List;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.mock.web.MockMultipartFile;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test") @SpringBootTest @Transactional
class ContentIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired JwtEncoder encoder;
    @Autowired com.sungcheol.potpolio.auth.LoginSessions sessions;
    @MockitoBean StorageService storage;
    @MockitoBean PdfCompressionService pdfCompression;
    MockMvc mvc;
    static final String ADMIN="123456789012345678901";
    static final String BODY="""
      {"section":"video","title":"테스트 글","subtitle":"","summary":"요약","body":"본문",
       "period":"2026.12","sortDate":"2026-12-05","inProgress":true,"links":[],"imageIds":[],"version":0}
      """;
    @BeforeEach void setup() { mvc=MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build(); }
    String token(String subject) {
        var issued = sessions.create(new com.sungcheol.potpolio.auth.AuthController.User(subject, "test@example.com", "Test", "VISITOR"), null);
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),
            JwtClaimsSet.builder().issuer("potpolio-test").subject(subject).audience(List.of("potpolio-api"))
              .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(120)).claim("token_use","access")
              .claim("role","ADMIN").claim("sid", issued.state().id().toString()).build())).getTokenValue();
    }
    String admin() { return "Bearer "+token(ADMIN); }
    @Test void seededContentIsPublicAndMediaSectionsAreEmpty() throws Exception {
        mvc.perform(get("/api/posts")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(39))
          .andExpect(jsonPath("$[?(@.section == 'video')]").isEmpty()).andExpect(jsonPath("$[?(@.section == 'photos')]").isEmpty());
    }
    @Test void anonymousAndVisitorCannotWriteEvenWithAdminClaim() throws Exception {
        mvc.perform(post("/api/admin/posts").contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isUnauthorized());
        String visitor="Bearer "+token("999999999999999999999");
        mvc.perform(post("/api/admin/posts").header("Authorization",visitor).contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isForbidden());
        mvc.perform(put("/api/admin/posts/00000000-0000-0000-0000-000000000000").header("Authorization",visitor).contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/admin/posts/00000000-0000-0000-0000-000000000000?version=0").header("Authorization",visitor)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/media").header("Authorization",visitor)).andExpect(status().isForbidden());
        mvc.perform(multipart("/api/admin/media").file(new MockMultipartFile("file","a.png","image/png",new byte[]{1})).header("Authorization",visitor)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/admin/media/00000000-0000-0000-0000-000000000000").header("Authorization",visitor)).andExpect(status().isForbidden());
        verifyNoInteractions(storage);
    }
    @Test void adminCanCreateUpdateAndDeleteWithVersionProtection() throws Exception {
        String json=mvc.perform(post("/api/admin/posts").header("Authorization",admin()).contentType(MediaType.APPLICATION_JSON).content(BODY))
          .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id=JsonPath.read(json,"$.id");
        mvc.perform(get("/api/posts/"+id)).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("테스트 글"));
        mvc.perform(put("/api/admin/posts/"+id).header("Authorization",admin()).contentType(MediaType.APPLICATION_JSON).content(BODY.replace("테스트 글","수정한 글")))
          .andExpect(status().isOk()).andExpect(jsonPath("$.version").value(1));
        mvc.perform(put("/api/admin/posts/"+id).header("Authorization",admin()).contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isConflict());
        mvc.perform(delete("/api/admin/posts/"+id+"?version=0").header("Authorization",admin())).andExpect(status().isConflict());
        mvc.perform(delete("/api/admin/posts/"+id+"?version=1").header("Authorization",admin())).andExpect(status().isOk());
        mvc.perform(get("/api/posts/"+id)).andExpect(status().isNotFound());
    }
    @Test void rejectsUnsafeLinksAndUnknownImages() throws Exception {
        mvc.perform(post("/api/admin/posts").header("Authorization",admin()).contentType(MediaType.APPLICATION_JSON)
          .content(BODY.replace("\"links\":[]","\"links\":[{\"label\":\"bad\",\"url\":\"javascript:alert(1)\"}]"))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/admin/posts").header("Authorization",admin()).contentType(MediaType.APPLICATION_JSON)
          .content(BODY.replace("\"imageIds\":[]","\"imageIds\":[\"00000000-0000-0000-0000-000000000000\"]"))).andExpect(status().isBadRequest());
    }
    @Test void uploadedImageCannotBeDeletedWhileAttached() throws Exception {
        when(storage.detectType(any())).thenReturn("image/png");
        when(storage.publicUrl(anyString())).thenAnswer(call -> "https://example.com/"+call.getArgument(0));
        String json=mvc.perform(multipart("/api/admin/media").file(new MockMultipartFile("file","a.png","image/png",new byte[]{1,2,3})).header("Authorization",admin()))
          .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String imageId=JsonPath.read(json,"$.id");
        verifyNoInteractions(pdfCompression);
        verify(storage).upload(endsWith(".png"), eq(new byte[]{1,2,3}), eq("image/png"));
        String postJson=mvc.perform(post("/api/admin/posts").header("Authorization",admin()).contentType(MediaType.APPLICATION_JSON)
          .content(BODY.replace("\"imageIds\":[]","\"imageIds\":[\""+imageId+"\"]"))).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        mvc.perform(delete("/api/admin/media/"+imageId).header("Authorization",admin())).andExpect(status().isBadRequest());
        verify(storage,never()).delete(anyString());
        mvc.perform(delete("/api/admin/posts/"+JsonPath.read(postJson,"$.id")+"?version=0").header("Authorization",admin())).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/media/"+imageId).header("Authorization",admin())).andExpect(status().isOk());
        verify(storage).delete(anyString());
    }
    @Test void meReturnsServerDerivedRole() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization",admin())).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));
        mvc.perform(get("/api/auth/me").header("Authorization","Bearer "+token("visitor"))).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("VISITOR"));
    }

    @Test void pdfCanBeAttachedToAwardsAndProjectsAndRemovedAfterDetaching() throws Exception {
        when(storage.detectType(any())).thenReturn("application/pdf");
        byte[] compressed = new byte[]{4,5};
        when(pdfCompression.compress(any())).thenReturn(compressed);
        when(storage.publicUrl(anyString())).thenAnswer(call -> "https://example.com/"+call.getArgument(0));
        String uploaded = mvc.perform(multipart("/api/admin/media")
                .file(new MockMultipartFile("file", "certificate.pdf", "application/octet-stream", new byte[]{1,2,3}))
                .header("Authorization", admin())).andExpect(status().isOk())
                .andExpect(jsonPath("$.contentType").value("application/pdf"))
                .andExpect(jsonPath("$.size").value(compressed.length))
                .andExpect(jsonPath("$.url").value(org.hamcrest.Matchers.endsWith(".pdf")))
                .andReturn().getResponse().getContentAsString();
        String mediaId = JsonPath.read(uploaded, "$.id");
        verify(pdfCompression).compress(new byte[]{1,2,3});
        verify(storage).upload(endsWith(".pdf"), eq(compressed), eq("application/pdf"));
        mvc.perform(get("/api/admin/media").header("Authorization", admin())).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '" + mediaId + "')].size").value(org.hamcrest.Matchers.contains(compressed.length)));
        var postIds = new java.util.ArrayList<String>();
        for (String section : List.of("awards", "projects")) {
            String body = BODY.replace("\"video\"", "\"" + section + "\"")
                    .replace("\"imageIds\":[]", "\"imageIds\":[\"" + mediaId + "\"]");
            String created = mvc.perform(post("/api/admin/posts").header("Authorization", admin())
                    .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated())
                    .andReturn().getResponse().getContentAsString();
            String id = JsonPath.read(created, "$.id"); postIds.add(id);
            mvc.perform(get("/api/posts/" + id)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.images[0].contentType").value("application/pdf"))
                    .andExpect(jsonPath("$.images[0].name").value("certificate.pdf"));
        }
        mvc.perform(delete("/api/admin/media/" + mediaId).header("Authorization", admin())).andExpect(status().isBadRequest());
        for (String id : postIds) mvc.perform(delete("/api/admin/posts/" + id + "?version=0")
                .header("Authorization", admin())).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/media/" + mediaId).header("Authorization", admin())).andExpect(status().isOk());
        verify(storage).delete(endsWith(".pdf"));
    }
}
