package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.domain.dto.GenerateQuestionsRequest;
import com.evaitcs.content.quizzer.domain.dto.GenerateQuestionsResponse;
import com.evaitcs.content.quizzer.domain.dto.question.*;
import com.evaitcs.content.quizzer.exception.GeminiGenerationException;
import com.evaitcs.content.quizzer.prompt.PromptBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for generating quiz questions using Google Gemini via Spring AI.
 * <p>
 * This service:
 * 1. Constructs prompts from templates and parameters
 * 2. Calls Gemini API for question generation
 * 3. Validates and parses JSON responses
 * 4. Integrates with QuestionService for persistence
 */
@Service
@Slf4j
public class GeminiQuestionGenerationService {

    private final ChatModel chatModel;
    private final QuestionService questionService;
    private final ObjectMapper objectMapper;
    private final PromptBuilder promptBuilder;

    public GeminiQuestionGenerationService(
            ChatModel chatModel,
            QuestionService questionService,
            PromptBuilder promptBuilder
    ) {
        this.chatModel = chatModel;
        this.promptBuilder = promptBuilder;
        this.questionService = questionService;
        this.objectMapper = createStrictObjectMapper();
    }

    /**
     * Generates quiz questions using Gemini AI.
     *
     * @return Map of topic to question count created
     * @throws GeminiGenerationException if generation fails
     */
    public GenerateQuestionsResponse generateQuestions(GenerateQuestionsRequest request) {

        log.info("Generating {} questions for topic '{}' at difficulty '{}'",
                request.questionCount(), request.topic(), request.difficultyLevel());

        // Step 1: Validate input parameters
        validateParameters(request.topic(), request.questionCount());

        // Step 2: Query existing questions for duplicate detection
        List<String> existingQuestions = queryExistingQuestions(request.topic());

        // Step 3: Construct prompt with parameters
        Prompt prompt = promptBuilder.buildPrompt(
                request.topic(),
                request.questionCount(),
                request.difficultyLevel().name(),
                request.skillTags(),
                request.courseContext(),
                existingQuestions
        );

        log.debug("Generated prompt: {}", prompt);

        // Step 4: Call Gemini API
        String geminiResponse = callGeminiApi(prompt);

        log.debug("Received Gemini response: {}", geminiResponse);

        // Step 5: Extract and parse JSON
        QuestionBatch parsedQuestions = this.parseGeminiResponse(geminiResponse);

        // Step 6: Validate parsed questions
        validateParsedQuestions(parsedQuestions, request.topic(), request.questionCount());

        // Step 7: Persist questions via QuestionService
        CreateQuestionBatchResponse result = questionService.createQuestionBatch(parsedQuestions);

        log.info("Successfully generated and persisted questions: {}", result);

        return new GenerateQuestionsResponse(result.counts(), result.questions());
    }

    /**
     * Validates input parameters for question generation.
     */
    private void validateParameters(String topicOrCourse, int questionCount) {
        if (topicOrCourse == null || topicOrCourse.isBlank()) {
            throw new IllegalArgumentException("Topic or course must not be empty");
        }

        if (questionCount < 1 || questionCount > 50) {
            throw new IllegalArgumentException("Question count must be between 1 and 50");
        }

    }

    /**
     * Queries existing questions for the topic to avoid duplicates.
     */
    private List<String> queryExistingQuestions(String topic) {
        // TODO: Implement query to get existing question stems from database
        // For now, return empty list
        return List.of();
    }


    /**
     * Calls the Gemini API via Spring AI ChatModel.
     */
    private String callGeminiApi(Prompt prompt) {
        try {
            ChatResponse response = chatModel.call(prompt);

            String content = response.getResult()
                    .getOutput()
                    .getText();

            if (content == null || content.isBlank()) {
                throw new GeminiGenerationException("Gemini returned empty response");
            }

            return content;
        } catch (Exception e) {
            log.error("Failed to call Gemini API", e);
            throw new GeminiGenerationException("Failed to reach Gemini API: " + e.getMessage(), e);
        }
    }

    /**
     * Parses the Gemini response JSON into structured questions.
     */
    private QuestionBatch parseGeminiResponse(String jsonContent) {
        if (jsonContent == null) {
            throw new GeminiGenerationException("No valid JSON found in Gemini response");
        }
        try {
            return objectMapper.readValue(jsonContent, QuestionBatch.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Gemini JSON response", e);
            throw new GeminiGenerationException("Invalid JSON in Gemini response: " + e.getMessage(), e);
        }
    }

    /**
     * Validates the parsed questions against business rules.
     */
    private void validateParsedQuestions(QuestionBatch batch, String topic, int questionCount) {
        if (batch == null || batch.questions() == null || batch.questions().isEmpty()) {
            throw new GeminiGenerationException("No questions generated");
        }

//        if (!batch.topic().equals(topic)) {
//            throw new GeminiGenerationException("Topic %s does not match %s"
//                    .formatted(batch.topic(), topic));
//        }

        if (batch.questions().size() != questionCount) {
            throw new GeminiGenerationException("Question count mismatch. Expected: %d, got %d"
                    .formatted(questionCount, batch.questions().size()));
        }
    }

    /**
     * Validates a single BatchQuestionCreation object.
     */
    private void validateQuestion(BatchQuestionCreation question, String topic, int index) {
        // Validate question text
        if (question.question() == null || question.question().isBlank()) {
            throw new GeminiGenerationException(
                    String.format("Question %d in topic '%s': question text is null or empty", index, topic));
        }

        if (question.question().length() > 500) {
            throw new GeminiGenerationException(
                    String.format("Question %d in topic '%s': question text exceeds 500 characters", index, topic));
        }

        // Validate options
        if (question.options() == null || question.options().isEmpty()) {
            throw new GeminiGenerationException(
                    String.format("Question %d in topic '%s': options list is null or empty", index, topic));
        }

        if (question.options().size() < 3 || question.options().size() > 5) {
            throw new GeminiGenerationException(
                    String.format("Question %d in topic '%s': must have 3-5 options, found %d",
                            index, topic, question.options().size()));
        }

        for (int i = 0; i < question.options().size(); i++) {
            String option = question.options().get(i);
            if (option == null || option.isBlank()) {
                throw new GeminiGenerationException(
                        String.format("Question %d in topic '%s': option %d is null or empty", index, topic, i));
            }
            if (option.length() > 200) {
                throw new GeminiGenerationException(
                        String.format("Question %d in topic '%s': option %d exceeds 200 characters", index, topic, i));
            }
        }

        // Check for duplicate options
        long distinctCount = question.options().stream().distinct().count();
        if (distinctCount < question.options().size()) {
            throw new GeminiGenerationException(
                    String.format("Question %d in topic '%s': contains duplicate options", index, topic));
        }

        // Validate correct answer index
        if (question.correct() < 0 || question.correct() >= question.options().size()) {
            throw new GeminiGenerationException(
                    String.format("Question %d in topic '%s': correct answer index %d is out of range [0, %d)",
                            index, topic, question.correct(), question.options().size()));
        }
    }

    /**
     * Creates an ObjectMapper with strict parsing settings.
     */
    private ObjectMapper createStrictObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);  // Map is lenient
        mapper.configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, true);
        return mapper;
    }


}
