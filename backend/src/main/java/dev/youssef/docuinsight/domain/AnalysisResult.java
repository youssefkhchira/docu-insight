package dev.youssef.docuinsight.domain;

import java.util.List;
public record AnalysisResult(String summary, String documentType, List<String> keyPoints, List<String> actionItems) {
}
