package com.evaitcs.content.quizzer.domain.dto.question;

public record CreateQuestionRequest(
  String topic,
  QuestionRequest question
) {}
