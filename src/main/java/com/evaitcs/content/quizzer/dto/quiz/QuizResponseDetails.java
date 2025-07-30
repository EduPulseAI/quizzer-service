package com.evaitcs.content.quizzer.dto.quiz;

public record QuizResponseDetails(
  String question,
  String choice,
  boolean correct
) {
}
