package dev.youssef.docuinsight.integration;
public interface OcrService {
    String extractText(byte[] fileBytes, String filename, String contentType);
}
