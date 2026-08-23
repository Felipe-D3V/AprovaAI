package com.aprovaai.backend.controller;

import com.aprovaai.backend.dto.response.StudyPlanResponse;
import com.aprovaai.backend.entity.User;
import com.aprovaai.backend.service.StudyPlanService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/study-plan")
@RequiredArgsConstructor
public class StudyPlanController {

    private final StudyPlanService studyPlanService;

    @GetMapping
    public ResponseEntity<StudyPlanResponse> getStudyPlan(
            @AuthenticationPrincipal User user
    ) {

        return ResponseEntity.ok(
                studyPlanService.getStudyPlan(user)
        );
    }

    @PutMapping("/topics/{id}/complete")
    public ResponseEntity<Void> completeTopic(
        @PathVariable Long id,
        @AuthenticationPrincipal User user
    ) {

    studyPlanService.completeTopic(id, user);

    return ResponseEntity.noContent().build();
    }
}