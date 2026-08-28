package com.aprovaai.backend.dto.external;

import lombok.Data;

import java.util.List;

@Data
public class EnemQuestion {

    private List<EnemAlternative> alternatives;

    private String alternativesIntroduction;

    private String context;

    private String correctAlternative;

    private String discipline;

    private List<String> files;

    private Integer index;

    private String language;

    private String title;

    private Integer year;
}