package com.evaitcs.content.quizzer.domain.dto.quiz;

import java.util.List;

public record QuizDetails(
  long id,
  String topic,
  List<QuizQuestionDetails> questions,
  List<QuizResponseDetails> responses
) {
}
