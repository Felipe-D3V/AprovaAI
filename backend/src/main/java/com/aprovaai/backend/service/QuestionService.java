package com.aprovaai.backend.service;

import com.aprovaai.backend.dto.external.EnemAlternative;
import com.aprovaai.backend.dto.external.EnemQuestion;
import com.aprovaai.backend.dto.external.EnemQuestionResponse;
import com.aprovaai.backend.dto.request.CreateAlternativeRequest;
import com.aprovaai.backend.dto.request.CreateQuestionRequest;
import com.aprovaai.backend.dto.response.QuestionPageResponse;
import com.aprovaai.backend.dto.response.QuestionResponse;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.Collections;

import com.aprovaai.backend.entity.Alternative;
import com.aprovaai.backend.entity.Question;
import com.aprovaai.backend.entity.User;

import com.aprovaai.backend.mapper.QuestionMapper;

import com.aprovaai.backend.repository.QuestionRepository;
import com.aprovaai.backend.repository.UserRepository;

import com.aprovaai.backend.specification.QuestionSpecification;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final EnemApiService enemApiService;
    private final UserRepository userRepository;
    
    
    


    @Transactional
    public QuestionResponse create(
            CreateQuestionRequest request
    ) {

        Question question = Question.builder()
                .title(request.getTitle())
                .subject(request.getSubject())
                .topic(request.getTopic())
                .difficulty(request.getDifficulty())
                .source(request.getSource())
                .year(request.getYear())
                .build();

        for (CreateAlternativeRequest alternativeRequest :
                request.getAlternatives()) {

            Alternative alternative = Alternative.builder()
                    .text(alternativeRequest.getText())
                    .correct(alternativeRequest.getCorrect())
                    .question(question)
                    .build();

            question.getAlternatives().add(alternative);
        }

        Question savedQuestion =
                questionRepository.save(question);

        return QuestionMapper.toResponse(savedQuestion);
    }


    @Transactional(readOnly = true)
    public QuestionResponse findById(Long id) {

        Question question =
                questionRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Questão não encontrada."
                                )
                        );

        return QuestionMapper.toResponse(question);
    }


    @Transactional(readOnly = true)
public QuestionPageResponse find(
        String subject,
        String topic,
        String difficulty,
        String search,
        Pageable pageable,
        Authentication authentication
) {

    User user = userRepository.findByEmail(
            authentication.getName()
    ).orElseThrow(() ->
            new RuntimeException("Usuário não encontrado.")
    );


    Specification<Question> specification =
            Specification.unrestricted();


    // Não trazer questões que o usuário já respondeu
    specification = specification.and(
            QuestionSpecification.notAnsweredBy(user)
    );


    if (subject != null && !subject.isBlank()) {

        specification = specification.and(
                QuestionSpecification.hasSubject(subject)
        );
    }


    if (topic != null && !topic.isBlank()) {

        specification = specification.and(
                QuestionSpecification.hasTopic(topic)
        );
    }


    if (difficulty != null && !difficulty.isBlank()) {

        specification = specification.and(
                QuestionSpecification.hasDifficulty(difficulty)
        );
    }


    if (search != null && !search.isBlank()) {

        specification = specification.and(
                QuestionSpecification.statementContains(search)
        );
    }


    Page<Question> page =
            questionRepository.findAll(
                    specification,
                    pageable
            );


    List<QuestionResponse> questions =
            page.getContent()
                    .stream()
                    .map(QuestionMapper::toResponse)
                    .toList();


    return QuestionPageResponse.builder()
            .questions(questions)
            .currentPage(page.getNumber())
            .totalPages(page.getTotalPages())
            .totalElements(page.getTotalElements())
            .pageSize(page.getSize())
            .build();
}

    @Transactional
    public int importQuestions(
            int year,
            String discipline,
            int limit,
            int offset
    ) {

        EnemQuestionResponse response =
                enemApiService.getQuestions(
                        year,
                        limit,
                        offset
                );

        int imported = 0;

        for (EnemQuestion enemQuestion :
                response.getQuestions()) {

            Question question = Question.builder()
                    .title(enemQuestion.getTitle())
                    .context(enemQuestion.getContext())
                    .alternativesIntroduction(
                            enemQuestion.getAlternativesIntroduction()
                    )
                    .subject(enemQuestion.getDiscipline())
                    .topic("A CLASSIFICAR")
                    .difficulty("A CLASSIFICAR")
                    .source("ENEM")
                    .year(enemQuestion.getYear())
                    .files(enemQuestion.getFiles())
                    .build();

            for (EnemAlternative enemAlternative :
                    enemQuestion.getAlternatives()) {

                Alternative alternative =
                        Alternative.builder()
                                .text(enemAlternative.getText())
                                .file(enemAlternative.getFile())
                                .correct(
                                        Boolean.TRUE.equals(
                                                enemAlternative
                                                        .getIsCorrect()
                                        )
                                )
                                .question(question)
                                .build();

                question.getAlternatives()
                        .add(alternative);
            }

            questionRepository.save(question);

            imported++;
        }

        return imported;
    }

@Transactional(readOnly = true)
public List<QuestionResponse> getDiagnosticQuestions(
        Authentication authentication
) {

    User user = userRepository.findByEmail(
            authentication.getName()
    ).orElseThrow(() ->
            new RuntimeException("Usuário não encontrado.")
    );

    List<String> subjects = List.of(
            "ciencias-humanas",
            "ciencias-natureza",
            "linguagens",
            "matematica"
    );

    List<QuestionResponse> diagnosticQuestions =
            new ArrayList<>();

    for (String subject : subjects) {
        diagnosticQuestions.addAll(
                getQuestionsByDifficulty(
                        subject,
                        "Média",
                        5
                )
        );
    }

    Collections.shuffle(diagnosticQuestions);

    return diagnosticQuestions;
}

private List<QuestionResponse> getQuestionsByDifficulty(
        String subject,
        String difficulty,
        int quantity
) {


    List<Question> candidates =
        new ArrayList<>(
                questionRepository.findDiagnosticCandidates(
                        subject,
                        difficulty
                )
        );

    if (candidates.size() < quantity) {

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Não há questões suficientes para o diagnóstico. "
                        + "Matéria: " + subject
                        + ", dificuldade: " + difficulty
                        + ". Necessárias: " + quantity
                        + ", disponíveis: " + candidates.size()
        );
    }

    Collections.shuffle(candidates);

    return candidates
            .subList(0, quantity)
            .stream()
            .map(QuestionMapper::toResponse)
            .toList();
}
}