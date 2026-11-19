package com.aprovaai.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CompleteDiagnosticRequest {

    private List<Long> questionIds;

}