package com.aprovaai.backend.service;

import com.aprovaai.backend.dto.external.EnemQuestionResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class EnemApiService {

    private final RestClient enemRestClient;

    public EnemQuestionResponse getQuestions(
            int year,
            int limit,
            int offset
    ) {

        return enemRestClient
                .get()
                .uri(uriBuilder ->
                        uriBuilder
                                .path("/v1/exams/{year}/questions")
                                .queryParam("limit", limit)
                                .queryParam("offset", offset)
                                .build(year)
                )
                .retrieve()
                .body(EnemQuestionResponse.class);
    }
}