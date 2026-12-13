package dev.youssef.docuinsight.api;

import dev.youssef.docuinsight.application.DocumentProcessingService;

import dev.youssef.docuinsight.infrastructure.persistence.*;

import jakarta.validation.constraints.NotNull;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import java.util.UUID;
@RestController @RequestMapping("/api/v1/documents")
public class DocumentController {
    private final DocumentProcessingService processing;
    private final DocumentRepository repository;
    public DocumentController(DocumentProcessingService processing, DocumentRepository repository) {
        this.processing=processing;
        this.repository=repository;
    }
    @PostMapping("/{jobId}") public DocumentResponse upload(@PathVariable UUID jobId, @RequestPart("file") @NotNull MultipartFile file) throws Exception {
        if(file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an image first.");
        if(file.getSize()>8L*1024*1024) throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE, "Maximum image size is 8 MB.");
        String type=file.getContentType();
        if(type==null || !List.of("image/png", "image/jpeg", "image/webp").contains(type)) throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only PNG, JPEG and WebP images are supported.");
        return DocumentResponse.from(processing.process(jobId, file));
    }
    @GetMapping public List<DocumentResponse> recent() {
        return repository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, DocumentEntity::getCreatedAt)).stream().limit(10).map(DocumentResponse::from).toList();
    }
    @GetMapping("/{id}") public DocumentResponse get(@PathVariable UUID id) {
        return repository.findById(id).map(DocumentResponse::from).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    public record DocumentResponse(UUID id, String originalFilename, String extractedText, String summary, String documentType, List<String> keyPoints, List<String> actionItems, java.time.Instant createdAt) {
        static DocumentResponse from(DocumentEntity e) {
            return new DocumentResponse(e.getId(), e.getOriginalFilename(), e.getExtractedText(), e.getSummary(), e.getDocumentType(), e.getKeyPoints(), e.getActionItems(), e.getCreatedAt());
        }
    }
}
