package com.aprovaai.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "study_plan_topics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudyPlanTopic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "study_plan_subject_id", nullable = false)
    private StudyPlanSubject studyPlanSubject;

    @Column(nullable = false)
    private String topic;

    @Column(nullable = false)
    @Builder.Default
    private Boolean completed = false;
}