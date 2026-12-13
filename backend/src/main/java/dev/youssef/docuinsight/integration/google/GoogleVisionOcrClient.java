package dev.youssef.docuinsight.integration.google;

import tools.jackson.databind.JsonNode;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.http.MediaType;

import org.springframework.stereotype.Component;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import dev.youssef.docuinsight.integration.OcrService;

import org.springframework.web.client.RestClient;

import java.util.Base64;
@Component
@ConditionalOnProperty(prefix = "app.integrations", name = "ocr", havingValue = "google")
public class GoogleVisionOcrClient implements OcrService {
    private final RestClient client;
    @Value("${app.google.vision-key:}") private String apiKey;
    public GoogleVisionOcrClient(RestClient client) {
        this.client=client;
    }
    public String extractText(byte[] image, String filename, String contentType) {
        if (apiKey == null || apiKey.isBlank()) throw new IllegalStateException("GOOGLE_VISION_API_KEY is not configured");
        var request = java.util.Map.of("requests", java.util.List.of(java.util.Map.of(
        "image", java.util.Map.of("content", Base64.getEncoder().encodeToString(image)),
        "features", java.util.List.of(java.util.Map.of("type", "DOCUMENT_TEXT_DETECTION"))
        )));
        JsonNode response = client.post().uri("https://vision.googleapis.com/v1/images:annotate?key=" + apiKey)
        .contentType(MediaType.APPLICATION_JSON).body(request).retrieve().body(JsonNode.class);
        JsonNode error = response == null ? null : response.path("responses").path(0).path("error");
        if (error != null && !error.isMissingNode() && error.has("message")) throw new IllegalStateException("Google Vision: " + error.path("message").asString());
        String text = response == null ? "" : response.path("responses").path(0).path("fullTextAnnotation").path("text").asString("");
        if (text.isBlank()) throw new IllegalStateException("No readable text found in this image.");
        return text;
    }
}
