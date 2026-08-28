package com.aprovaai.backend.config;

import com.aprovaai.backend.entity.*;
import com.aprovaai.backend.repository.StudyPlanRepository;
import com.aprovaai.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StudyPlanSeeder implements CommandLineRunner {

    private final StudyPlanRepository studyPlanRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {

        User user = userRepository
                .findByEmail("felipe@email.com")
                .orElse(null);

        if (user == null) {
            return;
        }

        if (studyPlanRepository.findByUser(user).isPresent()) {
            return;
        }

        StudyPlan studyPlan = StudyPlan.builder()
                .user(user)
                .build();

        StudyPlanSubject matematica = StudyPlanSubject.builder()
                .studyPlan(studyPlan)
                .subject("MATEMATICA")
                .build();

        matematica.getTopics().add(
                StudyPlanTopic.builder()
                        .studyPlanSubject(matematica)
                        .topic("ARITMETICA")
                        .build()
        );

        matematica.getTopics().add(
                StudyPlanTopic.builder()
                        .studyPlanSubject(matematica)
                        .topic("ALGEBRA")
                        .build()
        );

        matematica.getTopics().add(
                StudyPlanTopic.builder()
                        .studyPlanSubject(matematica)
                        .topic("GEOMETRIA")
                        .build()
        );

        StudyPlanSubject portugues = StudyPlanSubject.builder()
                .studyPlan(studyPlan)
                .subject("PORTUGUES")
                .build();

        portugues.getTopics().add(
                StudyPlanTopic.builder()
                        .studyPlanSubject(portugues)
                        .topic("INTERPRETACAO")
                        .build()
        );

        portugues.getTopics().add(
                StudyPlanTopic.builder()
                        .studyPlanSubject(portugues)
                        .topic("GRAMATICA")
                        .build()
        );

        studyPlan.getSubjects().add(matematica);
        studyPlan.getSubjects().add(portugues);

        studyPlanRepository.save(studyPlan);
    }
}