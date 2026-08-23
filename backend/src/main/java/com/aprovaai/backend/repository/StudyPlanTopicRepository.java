package com.aprovaai.backend.repository;

import com.aprovaai.backend.entity.StudyPlanTopic;
import com.aprovaai.backend.entity.StudyPlanSubject;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudyPlanTopicRepository
        extends JpaRepository<StudyPlanTopic, Long> {

    List<StudyPlanTopic> findByStudyPlanSubject(
            StudyPlanSubject studyPlanSubject
    );
}