package com.aprovaai.backend.ai.dto;

public record QuestionClassificationResult(
        String topic,
        String difficulty
) {
    public static QuestionClassificationResult unclassified() {
        return new QuestionClassificationResult(
                "Não classificado",
                "Não classificada"
        );
    }
}