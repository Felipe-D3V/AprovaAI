package com.aprovaai.backend.service;

import com.aprovaai.backend.dto.response.StudyPlanResponse;
import com.aprovaai.backend.dto.response.StudyPlanSubjectResponse;
import com.aprovaai.backend.dto.response.StudyPlanTopicResponse;
import com.aprovaai.backend.entity.StudyPlan;
import com.aprovaai.backend.entity.StudyPlanSubject;
import com.aprovaai.backend.entity.StudyPlanTopic;
import com.aprovaai.backend.entity.User;
import com.aprovaai.backend.exception.ResourceNotFoundException;
import com.aprovaai.backend.repository.StudyPlanRepository;
import com.aprovaai.backend.repository.StudyPlanTopicRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyPlanService {

    private final StudyPlanRepository studyPlanRepository;
    private final StudyPlanTopicRepository studyPlanTopicRepository;

    @Transactional(readOnly = true)
    public StudyPlanResponse getStudyPlan(User user) {

        StudyPlan studyPlan = studyPlanRepository
                .findByUser(user)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Plano de estudos não encontrado.")   
            
            );

        List<StudyPlanSubjectResponse> subjects =
                studyPlan.getSubjects()
                        .stream()
                        .map(this::toSubjectResponse)
                        .toList();

        return StudyPlanResponse.builder()
                .id(studyPlan.getId())
                .subjects(subjects)
                .build();
    }

    private StudyPlanSubjectResponse toSubjectResponse(
            StudyPlanSubject subject
    ) {

        List<StudyPlanTopicResponse> topics =
                subject.getTopics()
                        .stream()
                        .map(this::toTopicResponse)
                        .toList();

        long completedTopics = subject.getTopics()
                .stream()
                .filter(topic ->
                        Boolean.TRUE.equals(topic.getCompleted())
                )
                .count();

        long totalTopics = subject.getTopics().size();

        double progress = totalTopics == 0
                ? 0.0
                : (double) completedTopics / totalTopics * 100;

        return StudyPlanSubjectResponse.builder()
                .subject(subject.getSubject())
                .progress(progress)
                .topics(topics)
                .build();
    }

    private StudyPlanTopicResponse toTopicResponse(
            StudyPlanTopic topic
    ) {

        return StudyPlanTopicResponse.builder()
                .id(topic.getId())
                .topic(topic.getTopic())
                .completed(
                        Boolean.TRUE.equals(topic.getCompleted())
                )
                .build();
    }

    @Transactional
public void completeTopic(Long topicId, User user) {

    StudyPlanTopic topic = studyPlanTopicRepository
            .findById(topicId)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Tópico não encontrado."
                    )
            );

    StudyPlanSubject subject = topic.getStudyPlanSubject();

    StudyPlan studyPlan = subject.getStudyPlan();

    if (!studyPlan.getUser().getId().equals(user.getId())) {
        throw new RuntimeException(
                "Tópico não pertence ao usuário."
        );
    }

    topic.setCompleted(true);
}
        @Transactional(readOnly = true)
public double getProgress(User user) {

    StudyPlan studyPlan = studyPlanRepository
            .findByUser(user)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Plano de estudos não encontrado."
                    )
            );

    List<StudyPlanTopic> topics =
            studyPlan.getSubjects()
                    .stream()
                    .flatMap(subject ->
                            subject.getTopics().stream()
                    )
                    .toList();

    if (topics.isEmpty()) {
        return 0.0;
    }

    long completedTopics =
            topics.stream()
                    .filter(StudyPlanTopic::getCompleted)
                    .count();

    return (double) completedTopics
            / topics.size()
            * 100;
}
}