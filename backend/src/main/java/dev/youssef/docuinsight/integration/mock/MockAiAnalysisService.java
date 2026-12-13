package dev.youssef.docuinsight.integration.mock;

import dev.youssef.docuinsight.domain.AnalysisResult;

import dev.youssef.docuinsight.integration.AiAnalysisService;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import org.springframework.stereotype.Component;

import java.util.List;

import java.util.Locale;
/** Deterministic local demo analysis; no network or API key is used. */
@Component
@ConditionalOnProperty(prefix = "app.integrations", name = "ai", havingValue = "mock", matchIfMissing = true)
public class MockAiAnalysisService implements AiAnalysisService {
    @Override
    public AnalysisResult analyze(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        String type = lower.contains("invoice") || lower.contains("subtotal") || lower.contains("payment terms")
        ? "Invoice" : lower.contains("agreement") || lower.contains("contract")
        ? "Contract" : lower.contains("quarterly") || lower.contains("report")
        ? "Report" : "Business document";
        return new AnalysisResult(
        "This is a locally generated demonstration analysis. The sample OCR text describes a "
        + type.toLowerCase(Locale.ROOT) + " from Northstar Business Services, including a "
        + "professional services subscription, payment terms and a stated total of 576.00 EUR. "
        + "No external AI model was called.",
        type,
        List.of(
        "Document reference: DI-2026-1042",
        "Document date: 05 December 2026",
        "Issuer: Northstar Business Services",
        "Total amount: 576.00 EUR",
        "Payment terms: due within 30 days"
        ),
        List.of(
        "Verify the issuer and document reference.",
        "Review the stated total of 576.00 EUR.",
        "If valid, arrange payment within the stated 30-day term."
        )
        );
    }
}
