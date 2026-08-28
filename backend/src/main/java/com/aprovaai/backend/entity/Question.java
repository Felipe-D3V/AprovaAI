package com.aprovaai.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String context;

    @Column(columnDefinition = "TEXT")
    private String alternativesIntroduction;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false)
    private String topic;

    @Column(nullable = false)
    private String difficulty;

    private String source;

    private Integer year;

    @ElementCollection(fetch = FetchType.EAGER)
        @CollectionTable(
        name = "question_files",
        joinColumns = @JoinColumn(name = "question_id")
        )
        @Column(name = "file_url", columnDefinition = "TEXT")
        @Builder.Default
        private List<String> files = new ArrayList<>();

    @OneToMany(
            mappedBy = "question",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<Alternative> alternatives = new ArrayList<>();
}