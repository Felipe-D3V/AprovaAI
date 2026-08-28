package com.aprovaai.backend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserExportResponse {

    private UserResponse user;

    private ProgressResponse progress;

}