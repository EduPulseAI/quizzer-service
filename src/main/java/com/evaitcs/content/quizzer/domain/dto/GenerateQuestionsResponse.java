package com.evaitcs.content.quizzer.domain.dto;

import com.evaitcs.content.quizzer.domain.dto.question.QuestionDetails;
import com.evaitcs.content.quizzer.domain.dto.topic.TopicCount;

import java.util.List;

/**
 * Response DTO for AI-powered question generation.
 * <p>
 * Returns a map of topic names to the count of questions created for each topic.
 *
 * @param topicCounts Map of topic name to number of questions created
 * @param questions
 */
public record GenerateQuestionsResponse(
        List<TopicCount> topicCounts,
        List<QuestionDetails> questions
) {
}
