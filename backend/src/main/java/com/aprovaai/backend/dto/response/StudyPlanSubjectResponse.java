package com.aprovaai.backend.dto.response;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyPlanSubjectResponse {

    private String subject;

    private double progress;

    private List<StudyPlanTopicResponse> topics;
}