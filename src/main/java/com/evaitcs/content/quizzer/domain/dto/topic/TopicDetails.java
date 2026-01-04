package com.evaitcs.content.quizzer.domain.dto.topic;

import java.util.Set;

public record TopicDetails(
  String title,
  Long questions
) {
}
