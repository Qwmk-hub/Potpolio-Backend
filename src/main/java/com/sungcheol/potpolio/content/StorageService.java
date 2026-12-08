package com.sungcheol.potpolio.content;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.apache.pdfbox.Loader;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class StorageService {
    public static final int MAX_BYTES = 5 * 1024 * 1024;
    private final StorageProperties properties;
    private final RestClient client;
    public StorageService(StorageProperties properties) {
        this.properties = properties;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000); factory.setReadTimeout(30000);
        var builder = RestClient.builder().baseUrl(properties.url()).requestFactory(factory)
                .defaultHeader("apikey", properties.secretKey());
        if (!properties.secretKey().startsWith("sb_secret_")) builder.defaultHeader("Authorization", "Bearer " + properties.secretKey());
        client = builder.build();
    }
    public String publicUrl(String path) { return properties.url() + "/storage/v1/object/public/" + properties.bucket() + "/" + path; }
    public String detectType(byte[] bytes) {
        if (bytes.length == 0 || bytes.length > MAX_BYTES) throw ContentException.invalid("첨부 파일은 비어 있지 않은 5MB 이하 파일을 선택해 주세요.");
        if (bytes.length >= 5 && new String(bytes, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-")) {
            try (var document = Loader.loadPDF(bytes)) {
                if (document.isEncrypted() || document.getNumberOfPages() < 1) {
                    throw ContentException.invalid("암호화되지 않고 페이지가 있는 PDF를 업로드해 주세요.");
                }
                return "application/pdf";
            } catch (IOException exception) { throw ContentException.invalid("PDF 파일을 확인해 주세요. 암호화되거나 손상된 PDF는 업로드할 수 없습니다."); }
        }
        String type;
        if (bytes.length > 8 && bytes[0] == (byte)0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G') type = "image/png";
        else if (bytes.length > 3 && bytes[0] == (byte)0xff && bytes[1] == (byte)0xd8 && bytes[2] == (byte)0xff) type = "image/jpeg";
        else if (bytes.length > 16 && new String(bytes,0,4,StandardCharsets.US_ASCII).equals("RIFF")
                && new String(bytes,8,4,StandardCharsets.US_ASCII).equals("WEBP")
                && new String(bytes,12,3,StandardCharsets.US_ASCII).equals("VP8")) type = "image/webp";
        else throw ContentException.invalid("JPEG, PNG, WebP 사진과 PDF만 업로드할 수 있습니다.");
        if (!type.equals("image/webp")) {
            try (var input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
                var readers = ImageIO.getImageReaders(input);
                if (!readers.hasNext()) throw ContentException.invalid("이미지 파일을 확인해 주세요.");
                var reader = readers.next();
                try {
                    reader.setInput(input);
                    long pixels = (long)reader.getWidth(0) * reader.getHeight(0);
                    if (pixels <= 0 || pixels > 40_000_000) throw ContentException.invalid("사진은 4,000만 화소 이하로 업로드해 주세요.");
                } finally { reader.dispose(); }
            } catch (IOException exception) { throw ContentException.invalid("이미지 파일을 확인해 주세요."); }
        }
        return type;
    }
    public void upload(String path, byte[] bytes, String contentType) {
        try {
            client.post().uri("/storage/v1/object/" + properties.bucket() + "/" + path)
                    .contentType(MediaType.parseMediaType(contentType)).header("x-upsert", "false")
                    .body(bytes).retrieve().toBodilessEntity();
        } catch (RestClientException exception) { throw unavailable(); }
    }
    public void delete(String path) {
        try {
            client.method(HttpMethod.DELETE).uri("/storage/v1/object/{bucket}", properties.bucket())
                    .contentType(MediaType.APPLICATION_JSON).body(Map.of("prefixes", List.of(path)))
                    .retrieve().toBodilessEntity();
        } catch (RestClientException exception) { throw unavailable(); }
    }
    private ContentException unavailable() { return new ContentException(HttpStatus.BAD_GATEWAY, "STORAGE_UNAVAILABLE", "파일 저장소에 연결하지 못했습니다. 잠시 후 다시 시도해 주세요."); }
}
