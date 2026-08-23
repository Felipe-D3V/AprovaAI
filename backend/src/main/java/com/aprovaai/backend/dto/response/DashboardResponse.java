package com.aprovaai.backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DashboardResponse {

    private UserResponse user;

    private ProgressResponse progress;

    private List<SubjectProgressResponse> subjects;

    private double studyPlanProgress;
}