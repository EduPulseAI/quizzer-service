package com.evaitcs.content.quizzer.dto.quiz;

public record QuizResponseDetails(
  String choice,
  long question,
  long option,
  boolean correct
) {
}
