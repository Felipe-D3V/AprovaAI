package com.aprovaai.backend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubjectProgressResponse {

    private String subject;

    private double accuracy;
}