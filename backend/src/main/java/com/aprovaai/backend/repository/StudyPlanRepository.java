package com.aprovaai.backend.repository;

import com.aprovaai.backend.entity.StudyPlan;
import com.aprovaai.backend.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudyPlanRepository
        extends JpaRepository<StudyPlan, Long> {

    Optional<StudyPlan> findByUser(User user);

    @Modifying
    @Query("DELETE FROM StudyPlan s WHERE s.user = :user")
    void deleteAllByUser(@Param("user") User user);
}