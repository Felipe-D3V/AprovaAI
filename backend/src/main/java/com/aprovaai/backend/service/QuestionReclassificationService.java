
package com.aprovaai.backend.service;

import com.aprovaai.backend.ai.dto.QuestionClassificationResult;
import com.aprovaai.backend.entity.Question;
import com.aprovaai.backend.repository.QuestionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionReclassificationService {

    private final QuestionRepository questionRepository;
    private final QuestionClassificationService classificationService;

    @Transactional
    public ReclassificationResult reclassify(int limit) {
        if (limit < 1 || limit > 20) {
            throw new IllegalArgumentException(
                    "O limite deve estar entre 1 e 20."
            );
        }

        List<String> pendingTopics =
        List.of("Não classificado", "A CLASSIFICAR");

        List<String> pendingDifficulties =
        List.of("Não classificada", "A CLASSIFICAR");

        List<Long> ids =
        questionRepository.findPendingQuestionIds(
                pendingTopics,
                pendingDifficulties,
                org.springframework.data.domain.PageRequest.of(
                        0,
                        limit,
                        org.springframework.data.domain.Sort.by(
                                org.springframework.data.domain.Sort.Direction.ASC,
                                "id"
                        )
                )
        );

        List<Question> questions = ids.isEmpty()
        ? List.of()
        : questionRepository.findByIdsWithAlternatives(ids);


        int processed = 0;
        int updated = 0;
        int failed = 0;

        for (Question question : questions) {
            if (processed >= limit) {
                break;
            }

            processed++;

            QuestionClassificationResult result =
                    classificationService.classify(question);

            if (!isValid(result)) {
                failed++;
                continue;
            }

            updateClassification(question, result);
            updated++;
        }

        return new ReclassificationResult(
                questions.size(),
                processed,
                updated,
                failed
        );
    }

    @Transactional
    public SingleReclassificationResult reclassifyById(Long id) {
        Question question = questionRepository
                .findByIdWithAlternatives(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Questão não encontrada: " + id
                ));

        QuestionClassificationResult result =
                classificationService.classify(question);

        if (!isValid(result)) {
            return new SingleReclassificationResult(
                    id,
                    false,
                    question.getTopic(),
                    question.getDifficulty(),
                    "A IA não retornou uma classificação válida. "
                            + "Os dados não foram alterados."
            );
        }

        question.setTopic(result.topic());
        question.setDifficulty(result.difficulty());
        questionRepository.save(question);

        return new SingleReclassificationResult(
                id,
                true,
                result.topic(),
                result.difficulty(),
                "Questão reclassificada com sucesso."
        );
    }

    private boolean isValid(QuestionClassificationResult result) {
        return result != null
                && result.topic() != null
                && !result.topic().isBlank()
                && result.topic().length() <= 100
                && !result.topic().equalsIgnoreCase("Não classificado")
                && !result.topic().equalsIgnoreCase("Revisão necessária")
                && result.difficulty() != null
                && List.of("Fácil", "Média", "Difícil")
                        .contains(result.difficulty());
    }

    @Transactional
    protected void updateClassification(
            Question question,
            QuestionClassificationResult result
    ) {
        question.setTopic(result.topic());
        question.setDifficulty(result.difficulty());
        questionRepository.save(question);
    }

    public record ReclassificationResult(
            int pending,
            int processed,
            int updated,
            int failed
    ) {}

    public record SingleReclassificationResult(
            Long id,
            boolean updated,
            String topic,
            String difficulty,
            String message
    ) {}
}
