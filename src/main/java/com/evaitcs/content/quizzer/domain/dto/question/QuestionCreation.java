package com.evaitcs.content.quizzer.domain.dto.question;

import java.util.List;

public record QuestionCreation(
  String topic,
  String question,
  String answer,
  List<String> options
) {
}
