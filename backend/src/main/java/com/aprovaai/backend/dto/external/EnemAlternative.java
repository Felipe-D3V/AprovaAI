package com.aprovaai.backend.dto.external;

import lombok.Data;

@Data
public class EnemAlternative {

    private String file;

    private Boolean isCorrect;

    private String letter;

    private String text;
}