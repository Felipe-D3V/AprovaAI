package com.aprovaai.backend.controller;

import com.aprovaai.backend.dto.response.DashboardResponse;
import com.aprovaai.backend.entity.User;
import com.aprovaai.backend.service.DashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(
            @AuthenticationPrincipal User user
    ) {

        return ResponseEntity.ok(
                dashboardService.getDashboard(user)
        );
    }
}