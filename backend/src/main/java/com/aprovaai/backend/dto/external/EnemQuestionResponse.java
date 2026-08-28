package com.aprovaai.backend.dto.external;

import lombok.Data;

import java.util.List;

@Data
public class EnemQuestionResponse {

    private Metadata metadata;

    private List<EnemQuestion> questions;

    @Data
    public static class Metadata {

        private int limit;
        private int offset;
        private int total;
        private boolean hasMore;
    }
}