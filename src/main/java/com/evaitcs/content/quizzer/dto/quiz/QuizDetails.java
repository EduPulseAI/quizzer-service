package com.evaitcs.content.quizzer.dto.quiz;

import java.util.List;

public record QuizDetails(
  long id,
  int questions,
  List<QuizResponseDetails> responses
) {
}
