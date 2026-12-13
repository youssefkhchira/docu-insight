package dev.youssef.docuinsight.integration;

import dev.youssef.docuinsight.domain.AnalysisResult;
public interface AiAnalysisService {
    AnalysisResult analyze(String extractedText);
}
