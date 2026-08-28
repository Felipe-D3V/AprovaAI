package com.aprovaai.backend.controller;

import com.aprovaai.backend.dto.request.DeleteAccountRequest;
import com.aprovaai.backend.dto.request.UpdateUserRequest;
import com.aprovaai.backend.dto.response.UserResponse;
import com.aprovaai.backend.entity.User;
import com.aprovaai.backend.mapper.UserMapper;
import com.aprovaai.backend.service.UserService;
import com.aprovaai.backend.dto.response.ProgressResponse;
import com.aprovaai.backend.dto.response.UserExportResponse;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getCurrentUser(
            @AuthenticationPrincipal User user
    ) {

        return UserMapper.toResponse(user);
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMe(
            @Valid @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal User user
    ) {

        return ResponseEntity.ok(
                userService.updateMe(request, user)
        );
    }

    @GetMapping("/me/progress")
    public ResponseEntity<ProgressResponse> getProgress(
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(userService.getProgress(user));
    }

    @GetMapping("/me/export")
    public ResponseEntity<UserExportResponse> exportMyData(
        @AuthenticationPrincipal User user
    ) {

    return ResponseEntity.ok(
            userService.exportMyData(user)
    );

}

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMyAccount(
        @Valid @RequestBody DeleteAccountRequest request,
        @AuthenticationPrincipal User user
) {

    userService.deleteMyAccount(
            user,
            request
    );

    return ResponseEntity.noContent().build();
}
    
}