package com.aprovaai.backend.repository;

import com.aprovaai.backend.entity.StudyPlanSubject;
import com.aprovaai.backend.entity.StudyPlan;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudyPlanSubjectRepository
        extends JpaRepository<StudyPlanSubject, Long> {

    List<StudyPlanSubject> findByStudyPlan(StudyPlan studyPlan);
}