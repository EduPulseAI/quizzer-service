package com.evaitcs.content.quizzer.repository;

import com.evaitcs.content.quizzer.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

}
