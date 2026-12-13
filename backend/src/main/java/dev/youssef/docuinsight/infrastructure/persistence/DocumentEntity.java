package dev.youssef.docuinsight.infrastructure.persistence;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;

import org.hibernate.type.SqlTypes;

import java.time.Instant;

import java.util.List;

import java.util.UUID;
@Entity @Table(name = "documents")
public class DocumentEntity {
    @Id private UUID id;
    @Column(name="original_filename", nullable=false) private String originalFilename;
    @Column(name="extracted_text", nullable=false, columnDefinition="text") private String extractedText;
    @Column(nullable=false, columnDefinition="text") private String summary;
    @Column(name="document_type", nullable=false) private String documentType;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="key_points", nullable=false, columnDefinition="jsonb") private List<String> keyPoints;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="action_items", nullable=false, columnDefinition="jsonb") private List<String> actionItems;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    protected DocumentEntity() {
    }
    public DocumentEntity(UUID id, String filename, String text, String summary, String type, List<String> points, List<String> actions) {
        this.id=id;
        this.originalFilename=filename;
        this.extractedText=text;
        this.summary=summary;
        this.documentType=type;
        this.keyPoints=points;
        this.actionItems=actions;
        this.createdAt=Instant.now();
    }
    public UUID getId() {
        return id;
    }
    public String getOriginalFilename() {
        return originalFilename;
    }
    public String getExtractedText() {
        return extractedText;
    }
    public String getSummary() {
        return summary;
    }
    public String getDocumentType() {
        return documentType;
    }
    public List<String> getKeyPoints() {
        return keyPoints;
    }
    public List<String> getActionItems() {
        return actionItems;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
}
