
package com.aprovaai.backend.repository;

import com.aprovaai.backend.entity.Question;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.aprovaai.backend.entity.User;
import com.aprovaai.backend.entity.QuestionAttempt;


import java.util.List;
import java.util.Optional;

public interface QuestionRepository
        extends JpaRepository<Question, Long>,
                JpaSpecificationExecutor<Question> {

    List<Question> findByTopicInOrDifficultyIn(
            List<String> topics,
            List<String> difficulties
    );

    @Query("""
        SELECT q.id
        FROM Question q
        WHERE q.topic IN :topics
           OR q.difficulty IN :difficulties
        ORDER BY q.id ASC
        """)
    List<Long> findPendingQuestionIds(
            @Param("topics") List<String> topics,
            @Param("difficulties") List<String> difficulties,
            Pageable pageable
    );

    @Query("""
        SELECT DISTINCT q
        FROM Question q
        LEFT JOIN FETCH q.alternatives
        WHERE q.id IN :ids
        """)
    List<Question> findByIdsWithAlternatives(
            @Param("ids") List<Long> ids
    );

    @Query("""
        SELECT DISTINCT q
        FROM Question q
        LEFT JOIN FETCH q.alternatives
        WHERE q.id = :id
        """)
    Optional<Question> findByIdWithAlternatives(
            @Param("id") Long id
    );

    @Query("""
        SELECT DISTINCT q
        FROM Question q
        LEFT JOIN FETCH q.alternatives
        WHERE q.subject = :subject
          AND q.difficulty = :difficulty
        ORDER BY q.id ASC
        """)
    List<Question> findDiagnosticCandidates(
            @Param("subject") String subject,
            @Param("difficulty") String difficulty
    );
}
