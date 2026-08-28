package com.aprovaai.backend.specification;

import com.aprovaai.backend.entity.Question;
import com.aprovaai.backend.entity.QuestionAttempt;
import com.aprovaai.backend.entity.User;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import org.springframework.data.jpa.domain.Specification;

public class QuestionSpecification {

    public static Specification<Question> notAnsweredBy(User user) {

        return (root, query, criteriaBuilder) -> {

            Subquery<Long> subquery =
                    query.subquery(Long.class);

            Root<QuestionAttempt> attempt =
                    subquery.from(QuestionAttempt.class);

            subquery.select(
                    attempt.get("question").get("id")
            );

            subquery.where(
                    criteriaBuilder.equal(
                            attempt.get("user"),
                            user
                    )
            );

            return criteriaBuilder.not(
                    root.get("id").in(subquery)
            );
        };
    }


    public static Specification<Question> hasSubject(String subject) {

    return (root, query, criteriaBuilder) ->
            criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("subject")),
                    subject.toLowerCase()
            );
}


    public static Specification<Question> hasTopic(
            String topic
    ) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("topic"),
                        topic
                );
    }


    public static Specification<Question> hasDifficulty(
            String difficulty
    ) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("difficulty"),
                        difficulty
                );
    }


    public static Specification<Question> statementContains(
            String search
    ) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(
                                root.get("title")
                        ),
                        "%" + search.toLowerCase() + "%"
                );
    }
}