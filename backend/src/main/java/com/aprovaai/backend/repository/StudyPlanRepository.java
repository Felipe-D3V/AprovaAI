package com.aprovaai.backend.repository;

import com.aprovaai.backend.entity.StudyPlan;
import com.aprovaai.backend.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudyPlanRepository
        extends JpaRepository<StudyPlan, Long> {

    Optional<StudyPlan> findByUser(User user);
}