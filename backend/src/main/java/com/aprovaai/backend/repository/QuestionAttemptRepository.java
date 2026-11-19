package com.aprovaai.backend.repository;

import com.aprovaai.backend.entity.QuestionAttempt;
import com.aprovaai.backend.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionAttemptRepository
        extends JpaRepository<QuestionAttempt, Long> {

    List<QuestionAttempt> findByUserOrderByAnsweredAtDesc(User user);

    long countByUser(User user);
    
    long countByUserAndCorrectTrue(User user);

    long countByUserAndCorrectFalse(User user);

    List<QuestionAttempt> findByUserAndCorrectFalseOrderByAnsweredAtDesc(User user);

    List<QuestionAttempt> findByUser(User user);

    @Modifying
    @Query("DELETE FROM QuestionAttempt q WHERE q.user = :user")
    void deleteAllByUser(@Param("user") User user);

    @Query("""
    SELECT qa.question.id
    FROM QuestionAttempt qa
    WHERE qa.user = :user
    """)
    List<Long> findAnsweredQuestionIds(@Param("user") User user);

    @Query("""
    SELECT COUNT(DISTINCT qa.question.id)
    FROM QuestionAttempt qa
    WHERE qa.user = :user
      AND qa.question.id IN :questionIds
    """)
long countAnsweredQuestions(
        @Param("user") User user,
        @Param("questionIds") List<Long> questionIds
);
}