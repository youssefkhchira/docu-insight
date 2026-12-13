package dev.youssef.docuinsight;

import dev.youssef.docuinsight.integration.mock.MockAiAnalysisService;

import dev.youssef.docuinsight.integration.mock.MockOcrService;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
class MockProviderTests {
    private final MockOcrService ocr = new MockOcrService();
    private final MockAiAnalysisService ai = new MockAiAnalysisService();
    @Test
    void mockOcrReturnsClearlyMarkedSampleTextWithoutCallingExternalServices() {
        String extracted = ocr.extractText(new byte[]{1, 2, 3}, "invoice-demo.png", "image/png");
        assertTrue(extracted.contains("MOCK OCR RESULT"));
        assertTrue(extracted.contains("invoice-demo.png"));
        assertTrue(extracted.contains("576.00 EUR"));
    }
    @Test
    void mockAiProducesStructuredAnalysis() {
        var result = ai.analyze("Invoice subtotal payment terms");
        assertEquals("Invoice", result.documentType());
        assertFalse(result.summary().isBlank());
        assertFalse(result.keyPoints().isEmpty());
        assertFalse(result.actionItems().isEmpty());
    }
}
