package com.aprovaai.backend.dto.external;

import lombok.Data;

@Data
public class EnemMetadata {

    private boolean hasMore;
    private int limit;
    private int offset;
    private int total;
}