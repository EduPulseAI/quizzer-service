package com.evaitcs.content.quizzer.dto.topic;

import com.evaitcs.content.quizzer.entity.Question;

import java.util.List;

public record TopicDetails(
  String title,
  List<Question> questions
) {
}
