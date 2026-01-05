package com.evaitcs.content.quizzer.domain.dto.question;

import com.evaitcs.content.quizzer.domain.dto.topic.TopicCount;

import java.util.List;

public record CreateQuestionBatchResponse(
        List<TopicCount> counts,
        List<QuestionDetails> questions) {
}
