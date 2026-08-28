package com.aprovaai.backend.service;

import com.aprovaai.backend.dto.external.EnemQuestion;
import com.aprovaai.backend.dto.external.EnemQuestionResponse;
import com.aprovaai.backend.entity.Alternative;
import com.aprovaai.backend.entity.Question;
import com.aprovaai.backend.repository.QuestionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuestionImportService {

    private final EnemApiService enemApiService;
    private final QuestionRepository questionRepository;

    @Transactional
    public int importQuestions(
            int year,
            String discipline,
            int limit,
            int offset
    ) {

        int imported = 0;
        int currentOffset = offset;

        while (imported < limit) {

            EnemQuestionResponse response =
                    enemApiService.getQuestions(
                            year,
                            50,
                            currentOffset
                    );

            if (response.getQuestions().isEmpty()) {
                break;
            }

            for (EnemQuestion enemQuestion : response.getQuestions()) {

                if (!enemQuestion.getDiscipline().equalsIgnoreCase(discipline)) {
                    continue;
                }

                if (imported >= limit) {
                    break;
                }
                

                System.out.println(
                        "DISCIPLINA RECEBIDA: [" +
                        enemQuestion.getDiscipline() +
                        "]"
                );

                Question question = Question.builder()
                        .title(enemQuestion.getTitle())
                        .context(enemQuestion.getContext())
                        .alternativesIntroduction(
                                enemQuestion.getAlternativesIntroduction()
                        )
                        .subject(enemQuestion.getDiscipline())
                        .topic("Não classificado")
                        .difficulty("Não classificada")
                        .source("ENEM")
                        .year(enemQuestion.getYear())
                        .files(enemQuestion.getFiles())
                        .build();

                        System.out.println("QUESTÃO: " + enemQuestion.getIndex());
                        System.out.println("ALTERNATIVAS: " + enemQuestion.getAlternatives().size());

                for (var enemAlternative : enemQuestion.getAlternatives()) {

                System.out.println(
                "TEXT: " + enemAlternative.getText()
                + " | FILE: " + enemAlternative.getFile()
                + " | CORRETA: " + enemAlternative.getIsCorrect()
                );

    if (enemAlternative.getText() == null &&
        enemAlternative.getFile() == null) {

        System.out.println(
            "ALTERNATIVA INVÁLIDA: sem texto e sem arquivo"
        );

        continue;
    }

    Alternative alternative = Alternative.builder()
            .text(enemAlternative.getText())
            .file(enemAlternative.getFile())
            .correct(
                    Boolean.TRUE.equals(
                            enemAlternative.getIsCorrect()
                    )
            )
            .question(question)
            .build();

    question.getAlternatives().add(alternative);
}

                questionRepository.save(question);

                imported++;
            }

            currentOffset += 50;

            if (!response.getMetadata().isHasMore()) {
                break;
            }
        }
        

        return imported;
    }

    
}