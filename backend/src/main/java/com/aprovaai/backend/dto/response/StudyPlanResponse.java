package com.aprovaai.backend.dto.response;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyPlanResponse {

    private Long id;

    private List<StudyPlanSubjectResponse> subjects;
}