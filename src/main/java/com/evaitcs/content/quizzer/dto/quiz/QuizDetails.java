package com.evaitcs.content.quizzer.dto.quiz;

import com.evaitcs.content.quizzer.dto.question.QuestionDetails;

import java.util.List;

public record QuizDetails(
  long id,
  String topic,
  List<QuizQuestionDetails> questions,
  List<QuizResponseDetails> responses
) {
}
