package com.learnclass.document;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ContentDisposition;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Document endpoints (docs/api.md §DOC) — authenticated qua JwtAuthFilter (AU-04).
 *
 * POST /classes/{classId}/documents — DOC-01: multipart {title, description?, file} → 201 DocumentResponse.
 */
@RestController
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/classes/{classId}/documents")
    public ResponseEntity<List<DocumentResponse>> list(@PathVariable Long classId) {
        return ResponseEntity.ok(documentService.list(classId));
    }

    @PostMapping(value = "/classes/{classId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> upload(@PathVariable Long classId,
                                                   @RequestParam(value = "title", required = false) String title,
                                                   @RequestParam(value = "description", required = false) String description,
                                                   @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.upload(classId, title, description, file));
    }

    @GetMapping("/documents/{documentId}/download")
    public ResponseEntity<org.springframework.core.io.Resource> download(@PathVariable Long documentId) {
        DocumentDownload download = documentService.download(documentId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(download.fileSize())
                .header("Content-Disposition", ContentDisposition.attachment()
                        .filename(download.originalFileName(), StandardCharsets.UTF_8)
                        .build().toString())
                .body(download.resource());
    }

    @PutMapping(value = "/documents/{documentId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> update(@PathVariable Long documentId,
                                                   @RequestParam(value = "title", required = false) String title,
                                                   @RequestParam(value = "description", required = false) String description,
                                                   @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.ok(documentService.update(documentId, title, description, file));
    }

    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<Void> delete(@PathVariable Long documentId) {
        documentService.delete(documentId);
        return ResponseEntity.ok().build();
    }
}
