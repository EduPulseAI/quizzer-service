package com.evaitcs.content.quizzer.dto.question;

import com.evaitcs.content.quizzer.entity.QuestionOption;

import java.util.Set;

public record QuestionDetails(
  String question,
  long answerId,
  Set<String> topics,
  Set<QuestionOption> options
) {
}
