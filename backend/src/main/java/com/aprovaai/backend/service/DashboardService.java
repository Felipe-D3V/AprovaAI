package com.aprovaai.backend.service;

import com.aprovaai.backend.dto.response.DashboardResponse;
import com.aprovaai.backend.dto.response.SubjectProgressResponse;
import com.aprovaai.backend.dto.response.ProgressResponse;
import com.aprovaai.backend.dto.response.UserResponse;
import com.aprovaai.backend.entity.QuestionAttempt;
import com.aprovaai.backend.entity.User;
import com.aprovaai.backend.repository.QuestionAttemptRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserService userService;
    private final QuestionAttemptRepository questionAttemptRepository;
    private final StudyPlanService studyPlanService;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(User user) {

        UserResponse userResponse =
                com.aprovaai.backend.mapper.UserMapper.toResponse(user);

        ProgressResponse progress =
                userService.getProgress(user);

        List<QuestionAttempt> attempts =
                questionAttemptRepository.findByUser(user);

        List<SubjectProgressResponse> subjects =
                attempts.stream()
                        .collect(Collectors.groupingBy(
                                attempt ->
                                        attempt.getQuestion().getSubject()
                        ))
                        .entrySet()
                        .stream()
                        .map(entry -> {

                            List<QuestionAttempt> subjectAttempts =
                                    entry.getValue();

                            long correct =
                                    subjectAttempts.stream()
                                            .filter(attempt ->
                                                    Boolean.TRUE.equals(
                                                            attempt.getCorrect()
                                                    )
                                            )
                                            .count();

                            double accuracy =
                                    subjectAttempts.isEmpty()
                                            ? 0.0
                                            : (double) correct
                                            / subjectAttempts.size()
                                            * 100;

                            return SubjectProgressResponse.builder()
                                    .subject(entry.getKey())
                                    .accuracy(accuracy)
                                    .build();

                        })
                        .toList();

        double studyPlanProgress =
                studyPlanService.getProgress(user);

        return DashboardResponse.builder()
                .user(userResponse)
                .progress(progress)
                .subjects(subjects)
                .studyPlanProgress(studyPlanProgress)
                .build();
    }
}