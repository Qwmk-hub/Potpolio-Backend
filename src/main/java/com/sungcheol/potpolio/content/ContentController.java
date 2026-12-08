package com.sungcheol.potpolio.content;

import static com.sungcheol.potpolio.content.ContentModels.*;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class ContentController {
    private final ContentRepository repository;
    public ContentController(ContentRepository repository) { this.repository = repository; }
    @GetMapping("/posts") @Operation(summary="공개 포트폴리오 글 목록")
    public List<Post> list() { return repository.list(); }
    @GetMapping("/posts/{id}") @Operation(summary="공개 글 상세")
    public Post get(@PathVariable UUID id) { return repository.get(id); }
    @PostMapping("/admin/posts") @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary="글 작성",security=@SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<Post> create(@Valid @RequestBody PostInput input) {
        Post post=repository.create(input);
        return ResponseEntity.created(URI.create("/api/posts/"+post.id())).body(post);
    }
    @PutMapping("/admin/posts/{id}") @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary="글 수정",security=@SecurityRequirement(name="bearerAuth"))
    public Post update(@PathVariable UUID id,@Valid @RequestBody PostInput input) { return repository.update(id,input); }
    @DeleteMapping("/admin/posts/{id}") @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary="글 삭제",security=@SecurityRequirement(name="bearerAuth"))
    public Map<String,Boolean> delete(@PathVariable UUID id,@RequestParam long version) {
        repository.delete(id,version); return Map.of("deleted",true);
    }
    @GetMapping("/admin/media") @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary="업로드한 사진 및 PDF 관리",security=@SecurityRequirement(name="bearerAuth"))
    public List<Media> media() { return repository.mediaList(); }
    @PostMapping(value="/admin/media",consumes="multipart/form-data") @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary="사진 및 PDF 업로드 (JPEG, PNG, WebP, PDF / 최대 5MB)",security=@SecurityRequirement(name="bearerAuth"))
    public Media upload(@RequestPart("file") MultipartFile file) throws IOException {
        if(file.isEmpty() || file.getSize()>StorageService.MAX_BYTES) throw ContentException.invalid("첨부 파일은 비어 있지 않은 5MB 이하 파일을 선택해 주세요.");
        return repository.addMedia(file.getOriginalFilename(),file.getBytes());
    }
    @DeleteMapping("/admin/media/{id}") @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary="사용하지 않는 파일 삭제",security=@SecurityRequirement(name="bearerAuth"))
    public Map<String,Boolean> deleteMedia(@PathVariable UUID id) { repository.deleteMedia(id); return Map.of("deleted",true); }
}
