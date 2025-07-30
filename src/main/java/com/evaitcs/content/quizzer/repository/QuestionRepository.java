package com.evaitcs.content.quizzer.repository;

import com.evaitcs.content.quizzer.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {
}
