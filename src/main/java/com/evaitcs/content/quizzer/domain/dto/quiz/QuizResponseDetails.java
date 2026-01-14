package com.evaitcs.content.quizzer.domain.dto.quiz;

import java.time.Instant;

public record QuizResponseDetails(
  String choice,
  long questionId,
  long optionId,
  boolean correct,
  int attempt,
  Instant createdAt
) {
}
