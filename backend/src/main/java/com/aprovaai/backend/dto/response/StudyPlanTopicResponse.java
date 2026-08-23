package com.aprovaai.backend.dto.response;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyPlanTopicResponse {

    private Long id;

    private String topic;

    private boolean completed;
}