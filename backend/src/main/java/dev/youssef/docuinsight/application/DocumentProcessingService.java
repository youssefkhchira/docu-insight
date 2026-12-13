package dev.youssef.docuinsight.application;

import dev.youssef.docuinsight.domain.JobUpdate;

import dev.youssef.docuinsight.infrastructure.persistence.*;

import dev.youssef.docuinsight.integration.OcrService;

import dev.youssef.docuinsight.integration.AiAnalysisService;

import org.springframework.messaging.simp.SimpMessagingTemplate;

import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;
@Service
public class DocumentProcessingService {
    private final OcrService ocr;
    private final AiAnalysisService gemini;
    private final DocumentRepository repository;
    private final SimpMessagingTemplate messaging;
    public DocumentProcessingService(OcrService ocr, AiAnalysisService gemini, DocumentRepository repository, SimpMessagingTemplate messaging) {
        this.ocr=ocr;
        this.gemini=gemini;
        this.repository=repository;
        this.messaging=messaging;
    }
    public DocumentEntity process(UUID id, MultipartFile file) throws Exception {
        notify(id, "QUEUED", "Document received");
        try {
            notify(id, "OCR_STARTED", "Extracting document text…");
            String extracted=ocr.extractText(file.getBytes(), file.getOriginalFilename(), file.getContentType());
            notify(id, "OCR_COMPLETED", "Text extraction complete");
            notify(id, "AI_STARTED", "Analyzing document…");
            var analysis=gemini.analyze(extracted);
            var saved=repository.save(new DocumentEntity(id, file.getOriginalFilename()==null?"document":file.getOriginalFilename(), extracted,
            analysis.summary(), analysis.documentType(), analysis.keyPoints(), analysis.actionItems()));
            notify(id, "COMPLETED", "Analysis complete");
            return saved;
        }
        catch (Exception ex) {
            notify(id, "FAILED", safeMessage(ex));
            throw ex;
        }
    }
    private void notify(UUID id, String status, String message) {
        messaging.convertAndSend("/topic/jobs/"+id, JobUpdate.of(id, status, message));
    }
    private String safeMessage(Exception ex) {
        String m=ex.getMessage();
        return m==null?"Processing failed":m.substring(0, Math.min(m.length(), 180));
    }
}
