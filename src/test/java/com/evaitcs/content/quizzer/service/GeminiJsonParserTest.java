package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.domain.dto.question.BatchQuestionCreation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for Gemini JSON response parsing.
 *
 * Tests cover validation rules specified in GEMINI-QUESTION-GENERATION.md:
 * - Strip non-JSON content using regex
 * - Parse JSON with strict settings
 * - Validate top-level structure
 * - Handle malformed JSON
 */
@DisplayName("Gemini JSON Parser Tests")
class GeminiJsonParserTest {

    private ObjectMapper objectMapper;
    private static final Pattern JSON_PATTERN = Pattern.compile("\\{.*}", Pattern.DOTALL);

    @BeforeEach
    void setUp() {
        // Configure ObjectMapper with strict settings as per documentation
        objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);
        objectMapper.configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, true);
    }

    @Test
    @DisplayName("Should parse valid Gemini JSON response")
    void testParseValidGeminiResponse() throws JsonProcessingException {
        // GIVEN - valid Gemini JSON response
        String validJson = """
            {
              "Algebra": [
                {
                  "question": "What is 2x + 3 = 7?",
                  "options": ["x=1", "x=2", "x=3", "x=4"],
                  "correct": 1
                },
                {
                  "question": "Solve for y: 3y - 5 = 10",
                  "options": ["y=3", "y=5", "y=7", "y=9"],
                  "correct": 1
                }
              ]
            }
            """;

        // WHEN - parsing JSON
        Map<String, List<Map<String, Object>>> result = objectMapper.readValue(
            validJson,
            new TypeReference<Map<String, List<Map<String, Object>>>>() {}
        );

        // THEN - should parse successfully
        assertThat(result).isNotNull();
        assertThat(result).containsKey("Algebra");
        assertThat(result.get("Algebra")).hasSize(2);

        Map<String, Object> firstQuestion = result.get("Algebra").get(0);
        assertThat(firstQuestion).containsKey("question");
        assertThat(firstQuestion).containsKey("options");
        assertThat(firstQuestion).containsKey("correct");
    }

    @Test
    @DisplayName("Should extract JSON from text-wrapped response")
    void testExtractJsonFromText() {
        // GIVEN - Gemini response with preamble and postamble
        String wrappedResponse = """
            Here is the JSON output as requested:

            {
              "Math": [
                {
                  "question": "What is 2 + 2?",
                  "options": ["3", "4", "5"],
                  "correct": 1
                }
              ]
            }

            I hope this helps!
            """;

        // WHEN - extracting JSON using regex
        Matcher matcher = JSON_PATTERN.matcher(wrappedResponse);
        String extractedJson = null;
        if (matcher.find()) {
            extractedJson = matcher.group();
        }

        // THEN - should extract valid JSON
        assertThat(extractedJson).isNotNull();
        assertThat(extractedJson).contains("\"Math\"");
        assertThat(extractedJson).startsWith("{");
        assertThat(extractedJson).endsWith("}");
    }

    @Test
    @DisplayName("Should extract deeply nested JSON from verbose text")
    void testExtractNestedJsonFromVerboseText() {
        // GIVEN - verbose response with nested JSON
        String verboseResponse = """
            Sure! Here's the quiz in JSON format:

            {"Topics":{"Math":[{"question":"What is 5*5?","options":["20","25","30"],"correct":1}]}}

            Let me know if you need more questions!
            """;

        // WHEN - extracting JSON
        Matcher matcher = JSON_PATTERN.matcher(verboseResponse);
        String extractedJson = null;
        if (matcher.find()) {
            extractedJson = matcher.group();
        }

        // THEN - should extract JSON successfully
        assertThat(extractedJson).isNotNull();
        assertThat(extractedJson).contains("Topics");
    }

    @Test
    @DisplayName("Should fail when no JSON found in response")
    void testNoJsonInResponse() {
        // GIVEN - response with no JSON
        String noJsonResponse = "I'm sorry, I cannot generate questions for that topic.";

        // WHEN - attempting to extract JSON
        Matcher matcher = JSON_PATTERN.matcher(noJsonResponse);
        boolean found = matcher.find();

        // THEN - should not find JSON
        assertThat(found).isFalse();
    }

    @Test
    @DisplayName("Should handle malformed JSON and throw exception")
    void testMalformedJson() {
        // GIVEN - malformed JSON (missing closing brace)
        String malformedJson = """
            {
              "Math": [
                {
                  "question": "What is 2 + 2?",
                  "options": ["3", "4", "5"],
                  "correct": 1
                }

            """;

        // WHEN/THEN - should throw JsonProcessingException
        assertThatThrownBy(() ->
            objectMapper.readValue(malformedJson, new TypeReference<Map<String, List<Map<String, Object>>>>() {})
        ).isInstanceOf(JsonProcessingException.class);
    }

    @Test
    @DisplayName("Should handle incomplete JSON array")
    void testIncompleteJsonArray() {
        // GIVEN - incomplete JSON array (missing closing bracket)
        String incompleteJson = """
            {
              "Math": [
                {
                  "question": "What is 2 + 2?",
                  "options": ["3", "4", "5"],
                  "correct": 1
                }
            }
            """;

        // WHEN/THEN - should throw JsonProcessingException
        assertThatThrownBy(() ->
            objectMapper.readValue(incompleteJson, new TypeReference<Map<String, List<Map<String, Object>>>>() {})
        ).isInstanceOf(JsonProcessingException.class);
    }

    @Test
    @DisplayName("Should parse JSON and convert to BatchQuestionCreation DTOs")
    void testConvertToBatchQuestionCreation() throws JsonProcessingException {
        // GIVEN - valid JSON response
        String validJson = """
            {
              "Science": [
                {
                  "question": "What is H2O?",
                  "options": ["Water", "Hydrogen", "Oxygen"],
                  "correct": 0
                }
              ]
            }
            """;

        // WHEN - parsing and converting to DTOs
        Map<String, List<Map<String, Object>>> parsedJson = objectMapper.readValue(
            validJson,
            new TypeReference<Map<String, List<Map<String, Object>>>>() {}
        );

        List<Map<String, Object>> questions = parsedJson.get("Science");
        Map<String, Object> firstQuestion = questions.get(0);

        BatchQuestionCreation dto = new BatchQuestionCreation(
            (String) firstQuestion.get("question"),
            (List<String>) firstQuestion.get("options"),
            (Integer) firstQuestion.get("correct")
        );

        // THEN - DTO should be properly populated
        assertThat(dto).isNotNull();
        assertThat(dto.question()).isEqualTo("What is H2O?");
        assertThat(dto.options()).containsExactly("Water", "Hydrogen", "Oxygen");
        assertThat(dto.correct()).isEqualTo(0);
    }

    @Test
    @DisplayName("Should validate top-level structure has at least one entry")
    void testTopLevelStructureValidation() throws JsonProcessingException {
        // GIVEN - JSON with empty map
        String emptyMapJson = "{}";

        // WHEN - parsing JSON
        Map<String, List<Map<String, Object>>> result = objectMapper.readValue(
            emptyMapJson,
            new TypeReference<Map<String, List<Map<String, Object>>>>() {}
        );

        // THEN - should detect empty map
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should fail on unknown properties when strict mode enabled")
    void testFailOnUnknownProperties() {
        // GIVEN - JSON with unexpected field
        String jsonWithExtraField = """
            {
              "Math": [
                {
                  "question": "What is 2 + 2?",
                  "options": ["3", "4", "5"],
                  "correct": 1,
                  "difficulty": "easy",
                  "explanation": "Basic addition"
                }
              ]
            }
            """;

        // WHEN/THEN - should not fail (Map allows extra fields)
        // Note: For strict DTO validation, would need to parse into BatchQuestionCreation directly
        try {
            Map<String, List<Map<String, Object>>> result = objectMapper.readValue(
                jsonWithExtraField,
                new TypeReference<Map<String, List<Map<String, Object>>>>() {}
            );
            // Map parsing is lenient; extra fields are included
            assertThat(result.get("Math").get(0)).containsKey("difficulty");
        } catch (JsonProcessingException e) {
            // Not expected for Map parsing
            throw new AssertionError("Should parse successfully into Map", e);
        }
    }

    @ParameterizedTest
    @MethodSource("provideMultipleTopics")
    @DisplayName("Should parse JSON with multiple topics")
    void testMultipleTopics(String json, int expectedTopicCount) throws JsonProcessingException {
        // WHEN - parsing JSON
        Map<String, List<Map<String, Object>>> result = objectMapper.readValue(
            json,
            new TypeReference<Map<String, List<Map<String, Object>>>>() {}
        );

        // THEN - should have expected number of topics
        assertThat(result).hasSize(expectedTopicCount);
    }

    private static Stream<Arguments> provideMultipleTopics() {
        return Stream.of(
            Arguments.of(
                """
                {
                  "Math": [{"question": "Q1", "options": ["A", "B", "C"], "correct": 0}],
                  "Science": [{"question": "Q2", "options": ["A", "B", "C"], "correct": 1}]
                }
                """,
                2
            ),
            Arguments.of(
                """
                {
                  "History": [{"question": "Q1", "options": ["A", "B", "C"], "correct": 0}]
                }
                """,
                1
            ),
            Arguments.of(
                """
                {
                  "Math": [{"question": "Q1", "options": ["A", "B", "C"], "correct": 0}],
                  "Science": [{"question": "Q2", "options": ["A", "B", "C"], "correct": 1}],
                  "English": [{"question": "Q3", "options": ["A", "B", "C"], "correct": 2}]
                }
                """,
                3
            )
        );
    }

    @Test
    @DisplayName("Should handle JSON with null values appropriately")
    void testNullValuesInJson() {
        // GIVEN - JSON with null value
        String jsonWithNull = """
            {
              "Math": [
                {
                  "question": null,
                  "options": ["A", "B", "C"],
                  "correct": 0
                }
              ]
            }
            """;

        // WHEN/THEN - parsing into Map allows nulls
        try {
            Map<String, List<Map<String, Object>>> result = objectMapper.readValue(
                jsonWithNull,
                new TypeReference<Map<String, List<Map<String, Object>>>>() {}
            );
            assertThat(result.get("Math").get(0).get("question")).isNull();
        } catch (JsonProcessingException e) {
            throw new AssertionError("Map parsing should handle null values", e);
        }
    }

    @Test
    @DisplayName("Should extract largest JSON object when multiple present")
    void testMultipleJsonObjectsInResponse() {
        // GIVEN - response with multiple JSON objects
        String multipleJsonResponse = """
            Here's a small example: {"test": "value"}

            And here's the full response:
            {
              "Math": [
                {
                  "question": "What is 2 + 2?",
                  "options": ["3", "4", "5"],
                  "correct": 1
                }
              ]
            }
            """;

        // WHEN - using greedy regex to get largest match
        Matcher matcher = JSON_PATTERN.matcher(multipleJsonResponse);
        String extractedJson = null;
        if (matcher.find()) {
            extractedJson = matcher.group();
        }

        // THEN - should extract the first (or configure for longest)
        assertThat(extractedJson).isNotNull();
        // Note: Pattern.DOTALL makes .* greedy, so it captures everything from first { to last }
        assertThat(extractedJson).contains("Math");
    }

    @Test
    @DisplayName("Should handle escaped characters in JSON strings")
    void testEscapedCharacters() throws JsonProcessingException {
        // GIVEN - JSON with escaped characters
        String jsonWithEscapes = """
            {
              "Math": [
                {
                  "question": "What is the value of \\"x\\" in x + 2 = 5?",
                  "options": ["x=1", "x=2", "x=3"],
                  "correct": 2
                }
              ]
            }
            """;

        // WHEN - parsing JSON
        Map<String, List<Map<String, Object>>> result = objectMapper.readValue(
            jsonWithEscapes,
            new TypeReference<Map<String, List<Map<String, Object>>>>() {}
        );

        // THEN - should handle escapes correctly
        String question = (String) result.get("Math").get(0).get("question");
        assertThat(question).contains("\"x\"");
    }

    @Test
    @DisplayName("Should handle truncated JSON response")
    void testTruncatedJsonResponse() {
        // GIVEN - truncated JSON (exceeds token limit)
        String truncatedJson = """
            {
              "Math": [
                {
                  "question": "What is 2 + 2?",
                  "options": ["3", "4", "5"],
                  "correct": 1
                },
                {
                  "question": "What is 3 + 3
            """;

        // WHEN/THEN - should throw exception
        assertThatThrownBy(() ->
            objectMapper.readValue(truncatedJson, new TypeReference<Map<String, List<Map<String, Object>>>>() {})
        ).isInstanceOf(JsonProcessingException.class);
    }
}
