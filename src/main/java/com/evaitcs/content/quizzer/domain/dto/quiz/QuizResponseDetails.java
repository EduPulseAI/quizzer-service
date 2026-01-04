package com.evaitcs.content.quizzer.domain.dto.quiz;

public record QuizResponseDetails(
  String choice,
  long question,
  long option,
  boolean correct
) {
}
