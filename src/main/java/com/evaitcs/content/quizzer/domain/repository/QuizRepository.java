package com.evaitcs.content.quizzer.domain.repository;

import com.evaitcs.content.quizzer.domain.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    @Query("SELECT q FROM Quiz q LEFT JOIN FETCH q.questions WHERE q.id = :id")
    Optional<Quiz> findByIdWithQuestions(@Param("id") Long id);


    @Query("SELECT q FROM Quiz q LEFT JOIN FETCH q.responses WHERE q.id = :id")
    Optional<Quiz> findByIdWithResponses(@Param("id") Long quizId);
}
