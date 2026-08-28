package com.aprovaai.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@JsonPropertyOrder({
        "id",
        "title",
        "context",
        "alternativesIntroduction",
        "subject",
        "topic",
        "difficulty",
        "source",
        "year",
        "files",
        "alternatives"
})
public class QuestionResponse {

    private long id;

    private String title;

    private String context;

    private String alternativesIntroduction;

    private String subject;

    private String topic;

    private String difficulty;

    private String source;

    private Integer year;

    private List<String> files;

    private List<AlternativeResponse> alternatives;
}