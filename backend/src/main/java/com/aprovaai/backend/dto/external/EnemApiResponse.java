package com.aprovaai.backend.dto.external;

import lombok.Data;

import java.util.List;

@Data
public class EnemApiResponse {

    private EnemMetadata metadata;
    private List<EnemQuestion> questions;
}