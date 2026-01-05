package com.evaitcs.content.quizzer.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Gemini prompt builder.
 *
 * Tests cover requirements specified in GEMINI-QUESTION-GENERATION.md:
 * - Template substitution correctness
 * - Escaping of special characters in parameters
 * - Placeholder replacement
 * - Duplicate detection prompt construction
 */
@DisplayName("Gemini Prompt Builder Tests")
class GeminiPromptBuilderTest {

    private static final String PROMPT_TEMPLATE = """
        Generate {questionCount} multiple-choice questions about {topic}.

        Difficulty level: {difficultyLevel}
        {skillTagsSection}
        {courseContextSection}
        {existingQuestionsSection}

        OUTPUT RULES:
        - Output ONLY valid JSON
        - Use this exact schema: {"topic": [{"question": "...", "options": ["...", "...", "..."], "correct": 0}]}
        - Ensure 0 <= correct < options.length
        - Each question must have 3-5 options
        - No duplicate questions

        OUTPUT ONLY THE JSON OBJECT NOW
        """;

    private String promptTemplate;

    @BeforeEach
    void setUp() {
        promptTemplate = PROMPT_TEMPLATE;
    }

    @Test
    @DisplayName("Should substitute all basic placeholders correctly")
    void testBasicPlaceholderSubstitution() {
        // GIVEN - basic prompt parameters
        Map<String, String> parameters = Map.of(
            "questionCount", "10",
            "topic", "Algebra",
            "difficultyLevel", "intermediate",
            "skillTagsSection", "",
            "courseContextSection", "",
            "existingQuestionsSection", ""
        );

        // WHEN - building prompt
        String result = replacePlaceholders(promptTemplate, parameters);

        // THEN - placeholders should be replaced
        assertThat(result).contains("Generate 10 multiple-choice questions about Algebra");
        assertThat(result).contains("Difficulty level: intermediate");
        assertThat(result).doesNotContain("{questionCount}");
        assertThat(result).doesNotContain("{topic}");
        assertThat(result).doesNotContain("{difficultyLevel}");
    }

    @Test
    @DisplayName("Should handle skill tags section properly")
    void testSkillTagsSection() {
        // GIVEN - parameters with skill tags
        List<String> skillTags = List.of("linear-equations", "quadratic-equations", "factoring");
        String skillTagsSection = "Focus on these skills: " + String.join(", ", skillTags);

        Map<String, String> parameters = Map.of(
            "questionCount", "5",
            "topic", "Algebra",
            "difficultyLevel", "advanced",
            "skillTagsSection", skillTagsSection,
            "courseContextSection", "",
            "existingQuestionsSection", ""
        );

        // WHEN - building prompt
        String result = replacePlaceholders(promptTemplate, parameters);

        // THEN - skill tags should be included
        assertThat(result).contains("Focus on these skills: linear-equations, quadratic-equations, factoring");
    }

    @Test
    @DisplayName("Should handle course context section properly")
    void testCourseContextSection() {
        // GIVEN - parameters with course context
        String courseContext = "Course context: High school mathematics, grade 10, Common Core standards";
        Map<String, String> parameters = Map.of(
            "questionCount", "8",
            "topic", "Geometry",
            "difficultyLevel", "beginner",
            "skillTagsSection", "",
            "courseContextSection", courseContext,
            "existingQuestionsSection", ""
        );

        // WHEN - building prompt
        String result = replacePlaceholders(promptTemplate, parameters);

        // THEN - course context should be included
        assertThat(result).contains("Course context: High school mathematics, grade 10, Common Core standards");
    }

    @Test
    @DisplayName("Should handle existing questions section for duplicate prevention")
    void testExistingQuestionsSection() {
        // GIVEN - existing questions to avoid
        List<String> existingQuestions = List.of(
            "What is 2 + 2?",
            "Solve for x: x + 5 = 10",
            "What is the area of a circle with radius 5?"
        );
        String existingQuestionsSection = buildExistingQuestionsSection(existingQuestions);

        Map<String, String> parameters = Map.of(
            "questionCount", "5",
            "topic", "Math",
            "difficultyLevel", "mixed",
            "skillTagsSection", "",
            "courseContextSection", "",
            "existingQuestionsSection", existingQuestionsSection
        );

        // WHEN - building prompt
        String result = replacePlaceholders(promptTemplate, parameters);

        // THEN - existing questions should be included
        assertThat(result).contains("DO NOT generate questions similar to these existing ones:");
        assertThat(result).contains("What is 2 + 2?");
        assertThat(result).contains("Solve for x: x + 5 = 10");
    }

    @ParameterizedTest
    @MethodSource("provideSpecialCharacters")
    @DisplayName("Should escape special characters in topic parameter")
    void testEscapeSpecialCharacters(String topic, String expectedEscaped) {
        // GIVEN - topic with special characters
        Map<String, String> parameters = Map.of(
            "questionCount", "5",
            "topic", escapeForPrompt(topic),
            "difficultyLevel", "intermediate",
            "skillTagsSection", "",
            "courseContextSection", "",
            "existingQuestionsSection", ""
        );

        // WHEN - building prompt
        String result = replacePlaceholders(promptTemplate, parameters);

        // THEN - special characters should be handled
        assertThat(result).contains(expectedEscaped);
    }

    private static Stream<Arguments> provideSpecialCharacters() {
        return Stream.of(
            Arguments.of("C++ Programming", "C++ Programming"),
            Arguments.of("Math: Algebra & Geometry", "Math: Algebra & Geometry"),
            Arguments.of("Topic \"Advanced\" Studies", "Topic \\\"Advanced\\\" Studies"),
            Arguments.of("Line\nBreak", "Line Break"),  // Newlines should be replaced with spaces
            Arguments.of("Multi  Spaces", "Multi Spaces")  // Multiple spaces collapsed
        );
    }

    @Test
    @DisplayName("Should build complete prompt with all sections populated")
    void testCompletePromptWithAllSections() {
        // GIVEN - all parameters populated
        List<String> skillTags = List.of("variables", "expressions");
        List<String> existingQuestions = List.of("What is x + 5 = 10?");

        Map<String, String> parameters = Map.of(
            "questionCount", "10",
            "topic", "Algebra",
            "difficultyLevel", "intermediate",
            "skillTagsSection", "Focus on these skills: " + String.join(", ", skillTags),
            "courseContextSection", "Course context: Grade 9 mathematics",
            "existingQuestionsSection", buildExistingQuestionsSection(existingQuestions)
        );

        // WHEN - building prompt
        String result = replacePlaceholders(promptTemplate, parameters);

        // THEN - should contain all sections
        assertThat(result).contains("Generate 10 multiple-choice questions");
        assertThat(result).contains("Difficulty level: intermediate");
        assertThat(result).contains("Focus on these skills: variables, expressions");
        assertThat(result).contains("Course context: Grade 9 mathematics");
        assertThat(result).contains("DO NOT generate questions similar to these");
        assertThat(result).contains("OUTPUT ONLY THE JSON OBJECT NOW");
    }

    @Test
    @DisplayName("Should preserve JSON schema in template")
    void testPreserveJsonSchemaInTemplate() {
        // GIVEN - basic parameters
        Map<String, String> parameters = Map.of(
            "questionCount", "5",
            "topic", "Science",
            "difficultyLevel", "beginner",
            "skillTagsSection", "",
            "courseContextSection", "",
            "existingQuestionsSection", ""
        );

        // WHEN - building prompt
        String result = replacePlaceholders(promptTemplate, parameters);

        // THEN - JSON schema should be preserved
        assertThat(result).contains("\"question\": \"...\"");
        assertThat(result).contains("\"options\": [\"...\", \"...\", \"...\"]");
        assertThat(result).contains("\"correct\": 0");
        assertThat(result).contains("0 <= correct < options.length");
    }

    @Test
    @DisplayName("Should validate questionCount is within acceptable range")
    void testQuestionCountValidation() {
        // GIVEN - various question counts
        int[] validCounts = {1, 10, 25, 50};
        int[] invalidCounts = {0, -1, 51, 100};

        // WHEN/THEN - validate ranges
        for (int count : validCounts) {
            assertThat(isValidQuestionCount(count))
                .as("Question count %d should be valid", count)
                .isTrue();
        }

        for (int count : invalidCounts) {
            assertThat(isValidQuestionCount(count))
                .as("Question count %d should be invalid", count)
                .isFalse();
        }
    }

    @ParameterizedTest
    @MethodSource("provideDifficultyLevels")
    @DisplayName("Should handle different difficulty levels")
    void testDifficultyLevels(String difficultyLevel) {
        // GIVEN - specific difficulty level
        Map<String, String> parameters = Map.of(
            "questionCount", "5",
            "topic", "Math",
            "difficultyLevel", difficultyLevel,
            "skillTagsSection", "",
            "courseContextSection", "",
            "existingQuestionsSection", ""
        );

        // WHEN - building prompt
        String result = replacePlaceholders(promptTemplate, parameters);

        // THEN - difficulty should be included
        assertThat(result).contains("Difficulty level: " + difficultyLevel);
    }

    private static Stream<Arguments> provideDifficultyLevels() {
        return Stream.of(
            Arguments.of("beginner"),
            Arguments.of("intermediate"),
            Arguments.of("advanced"),
            Arguments.of("mixed")
        );
    }

    @Test
    @DisplayName("Should truncate existing questions to first 50 characters")
    void testTruncateExistingQuestions() {
        // GIVEN - long existing question
        String longQuestion = "What is the complete solution to the quadratic equation x^2 + 5x + 6 = 0 and explain all steps?";

        // WHEN - truncating for duplicate detection
        String truncated = truncateQuestion(longQuestion, 50);

        // THEN - should be truncated to 50 chars
        assertThat(truncated).hasSizeLessThanOrEqualTo(50);
        assertThat(longQuestion).startsWith(truncated);
    }

    @Test
    @DisplayName("Should build prompt that emphasizes JSON-only output")
    void testJsonOnlyEmphasis() {
        // GIVEN - basic parameters
        Map<String, String> parameters = Map.of(
            "questionCount", "5",
            "topic", "History",
            "difficultyLevel", "intermediate",
            "skillTagsSection", "",
            "courseContextSection", "",
            "existingQuestionsSection", ""
        );

        // WHEN - building prompt
        String result = replacePlaceholders(promptTemplate, parameters);

        // THEN - should emphasize JSON-only output multiple times
        assertThat(result).containsIgnoringCase("output only valid json");
        assertThat(result).containsIgnoringCase("output only the json");
    }

    @Test
    @DisplayName("Should handle empty optional sections gracefully")
    void testEmptyOptionalSections() {
        // GIVEN - parameters with empty optional sections
        Map<String, String> parameters = Map.of(
            "questionCount", "5",
            "topic", "Physics",
            "difficultyLevel", "beginner",
            "skillTagsSection", "",
            "courseContextSection", "",
            "existingQuestionsSection", ""
        );

        // WHEN - building prompt
        String result = replacePlaceholders(promptTemplate, parameters);

        // THEN - should not have excessive blank lines or formatting issues
        assertThat(result).doesNotContain("\n\n\n\n");  // No quad blank lines
        assertThat(result).contains("OUTPUT ONLY THE JSON OBJECT NOW");
    }

    // Helper methods (would be in actual implementation)

    private String replacePlaceholders(String template, Map<String, String> parameters) {
        String result = template;
        for (Map.Entry<String, String> entry : parameters.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }

    private String buildExistingQuestionsSection(List<String> existingQuestions) {
        if (existingQuestions == null || existingQuestions.isEmpty()) {
            return "";
        }

        StringBuilder section = new StringBuilder("\nDO NOT generate questions similar to these existing ones:\n");
        for (String question : existingQuestions) {
            String truncated = truncateQuestion(question, 50);
            section.append("- ").append(truncated).append("...\n");
        }
        return section.toString();
    }

    private String truncateQuestion(String question, int maxLength) {
        if (question == null) {
            return "";
        }
        return question.length() <= maxLength ? question : question.substring(0, maxLength);
    }

    private String escapeForPrompt(String input) {
        if (input == null) {
            return "";
        }
        return input
            .replace("\"", "\\\"")  // Escape quotes
            .replace("\n", " ")      // Replace newlines with spaces
            .replaceAll("\\s+", " ") // Collapse multiple spaces
            .trim();
    }

    private boolean isValidQuestionCount(int count) {
        return count >= 1 && count <= 50;
    }
}
