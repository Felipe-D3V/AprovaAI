package com.aprovaai.backend.mapper;

import com.aprovaai.backend.dto.response.AlternativeResponse;
import com.aprovaai.backend.dto.response.QuestionResponse;
import com.aprovaai.backend.entity.Alternative;
import com.aprovaai.backend.entity.Question;

import java.util.List;

public class QuestionMapper {

    private QuestionMapper() {
    }

    public static QuestionResponse toResponse(Question question) {

        List<AlternativeResponse> alternatives =
                question.getAlternatives()
                        .stream()
                        .map(QuestionMapper::toAlternativeResponse)
                        .toList();

        return QuestionResponse.builder()
                .id(question.getId())
                .title(question.getTitle())
                .context(question.getContext())
                .alternativesIntroduction(
                        question.getAlternativesIntroduction()
                )
                .subject(question.getSubject())
                .topic(question.getTopic())
                .difficulty(question.getDifficulty())
                .source(question.getSource())
                .year(question.getYear())
                .files(question.getFiles())
                .alternatives(alternatives)
                .build();
    }

    private static AlternativeResponse toAlternativeResponse(
            Alternative alternative
    ) {

        return AlternativeResponse.builder()
                .id(alternative.getId())
                .text(alternative.getText())
                .file(alternative.getFile())
                .build();
    }
}