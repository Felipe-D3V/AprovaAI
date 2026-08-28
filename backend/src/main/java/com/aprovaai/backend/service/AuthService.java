package com.aprovaai.backend.service;

import com.aprovaai.backend.dto.request.ChangePasswordRequest;
import com.aprovaai.backend.dto.request.LoginRequest;
import com.aprovaai.backend.dto.request.RegisterRequest;
import com.aprovaai.backend.dto.response.AuthResponse;
import com.aprovaai.backend.dto.response.UserResponse;
import com.aprovaai.backend.entity.User;
import com.aprovaai.backend.exception.EmailAlreadyExistsException;
import com.aprovaai.backend.mapper.UserMapper;
import com.aprovaai.backend.repository.UserRepository;
import com.aprovaai.backend.security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;


    public UserResponse register(
            RegisterRequest request
    ) {

        if (userRepository.existsByEmail(
                request.getEmail()
        )) {

            throw new EmailAlreadyExistsException(
                    "Email já cadastrado."
            );

        }


        User user = User.builder()

                .name(request.getName())

                .email(request.getEmail())

                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )

                .build();


        User savedUser =
                userRepository.save(user);


        return UserMapper.toResponse(
                savedUser
        );

    }


    public AuthResponse login(
            LoginRequest request
    ) {

        User user =
                userRepository.findByEmail(
                        request.getEmail()
                )

                .orElseThrow(() ->
                        new RuntimeException(
                                "Email ou senha inválidos."
                        )
                );


        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {

            throw new RuntimeException(
                    "Email ou senha inválidos."
            );

        }


        return AuthResponse.builder()

                .token(
                        jwtService.generateToken(
                                user.getEmail(),
                                user.getTokenVersion()
                        )
                )

                .user(
                        UserMapper.toResponse(user)
                )

                .build();

    }


    public void changePassword(
            ChangePasswordRequest request,
            Authentication authentication
    ) {

        String email =
                authentication.getName();


        User user =
                userRepository.findByEmail(email)

                .orElseThrow(() ->
                        new RuntimeException(
                                "Usuário não encontrado."
                        )
                );


        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword()
        )) {

            throw new RuntimeException(
                    "A senha atual está incorreta."
            );

        }


        user.setPassword(
                passwordEncoder.encode(
                        request.getNewPassword()
                )
        );

        user.setTokenVersion(
        user.getTokenVersion() + 1
        );

        userRepository.save(user);

    }


    public void logoutAll(
            Authentication authentication
    ) {

        String email =
                authentication.getName();


        User user =
                userRepository.findByEmail(email)

                .orElseThrow(() ->
                        new RuntimeException(
                                "Usuário não encontrado."
                        )
                );


        int currentVersion =
        user.getTokenVersion() == null
                ? 0
                : user.getTokenVersion();

        user.setTokenVersion(currentVersion + 1);


        userRepository.save(user);

    }

}