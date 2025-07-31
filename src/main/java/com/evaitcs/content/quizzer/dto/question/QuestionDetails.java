package com.evaitcs.content.quizzer.dto.question;

import java.util.List;

public record QuestionDetails(
  long id,
  String question,
  long answerId,
  List<String> topics,
  List<QuestionOptionDetails> options
) {
}
