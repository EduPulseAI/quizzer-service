package com.evaitcs.content.quizzer.domain.dto;

import com.evaitcs.content.quizzer.domain.entity.QuestionDifficulty;
import jakarta.validation.constraints.*;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.List;

/**
 * Request DTO for AI-powered question generation using Gemini.
 *
 * @param topic   The subject area for question generation
 * @param questionCount   Number of questions to generate (1-50)
 * @param difficultyLevel Target difficulty: beginner, intermediate, advanced, or mixed
 * @param skillTags       Optional specific skills or subtopics to focus on
 * @param courseContext   Optional additional context (grade level, course type, etc.)
 * @param questionStyle   Optional question style preference (computational, conceptual, etc.)
 */
public record GenerateQuestionsRequest(
        @NotBlank(message = "Topic or course must not be empty")
        @Size(max = 200, message = "Topic or course must not exceed 200 characters")
        String topic,

        @NotNull(message = "Question count is required")
        @Min(value = 1, message = "Must generate at least 1 question")
        @Max(value = 50, message = "Cannot generate more than 50 questions at once")
        int questionCount,

        @NotNull(message = "Difficulty level is required")
        QuestionDifficulty difficultyLevel,

        List<String> skillTags,

        @Size(max = 500, message = "Course context must not exceed 500 characters")
        String courseContext,

        @Size(max = 100, message = "Question style must not exceed 100 characters")
        String questionStyle
) {
}
