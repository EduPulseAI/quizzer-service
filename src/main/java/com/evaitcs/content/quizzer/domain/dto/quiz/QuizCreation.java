package com.evaitcs.content.quizzer.domain.dto.quiz;

public record QuizCreation(
  String topic,
  Integer questions
) {

  public QuizCreation {
    questions = Math.max(questions, 1); // require at least one question
  }
}
