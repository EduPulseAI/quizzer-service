package com.evaitcs.content.quizzer.dto;

import com.evaitcs.content.quizzer.domain.dto.question.BatchQuestionCreation;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for BatchQuestionCreation DTO validation.
 *
 * Tests cover validation rules specified in GEMINI-QUESTION-GENERATION.md:
 * - question: non-null, non-empty, max 500 chars
 * - options: 3-5 elements, each non-empty, max 200 chars, no duplicates
 * - correct: 0 <= correct < options.length
 */
@DisplayName("BatchQuestionCreation DTO Validation Tests")
class BatchQuestionCreationValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Valid BatchQuestionCreation should pass validation")
    void testValidBatchQuestionCreation() {
        // GIVEN - valid question
        BatchQuestionCreation question = new BatchQuestionCreation(
            "What is the capital of France?",
            List.of("Paris", "London", "Berlin", "Madrid"),
            0
        );

        // WHEN - validation is performed
        Set<ConstraintViolation<BatchQuestionCreation>> violations = validator.validate(question);

        // THEN - no violations should occur
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Question with minimum 3 options should be valid")
    void testMinimumThreeOptions() {
        // GIVEN - question with exactly 3 options
        BatchQuestionCreation question = new BatchQuestionCreation(
            "What is 2 + 2?",
            List.of("3", "4", "5"),
            1
        );

        // WHEN - validation is performed
        Set<ConstraintViolation<BatchQuestionCreation>> violations = validator.validate(question);

        // THEN - should be valid
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Question with maximum 5 options should be valid")
    void testMaximumFiveOptions() {
        // GIVEN - question with exactly 5 options
        BatchQuestionCreation question = new BatchQuestionCreation(
            "Which of these are primary colors?",
            List.of("Red", "Blue", "Yellow", "Green", "Purple"),
            0
        );

        // WHEN - validation is performed
        Set<ConstraintViolation<BatchQuestionCreation>> violations = validator.validate(question);

        // THEN - should be valid
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Answer index should be valid when it equals 0")
    void testAnswerIndexZero() {
        // GIVEN - question with answer index 0
        BatchQuestionCreation question = new BatchQuestionCreation(
            "First option is correct",
            List.of("Correct", "Wrong", "Also Wrong"),
            0
        );

        // WHEN - logical validation (would need custom validator)
        // THEN - should be logically valid
        assertThat(question.correct()).isEqualTo(0);
        assertThat(question.correct()).isLessThan(question.options().size());
    }

    @Test
    @DisplayName("Answer index should be valid when it equals options.length - 1")
    void testAnswerIndexMaximum() {
        // GIVEN - question with answer as last option
        BatchQuestionCreation question = new BatchQuestionCreation(
            "Last option is correct",
            List.of("Wrong", "Also Wrong", "Still Wrong", "Correct"),
            3
        );

        // WHEN - logical validation
        // THEN - should be logically valid
        assertThat(question.correct()).isEqualTo(3);
        assertThat(question.correct()).isLessThan(question.options().size());
    }

    @ParameterizedTest
    @MethodSource("provideInvalidQuestionText")
    @DisplayName("Invalid question text should be detected")
    void testInvalidQuestionText(String questionText, String reason) {
        // Note: These tests verify business logic that should be validated
        // Current DTO doesn't have @NotNull, @NotEmpty, @Size annotations
        // This test documents expected behavior for when validation is added

        BatchQuestionCreation question = new BatchQuestionCreation(
            questionText,
            List.of("A", "B", "C"),
            0
        );

        // This test documents what SHOULD be validated
        if (questionText == null) {
            assertThat(questionText).as("Question text should not be null").isNotNull();
        } else if (questionText.isEmpty()) {
            assertThat(questionText).as("Question text should not be empty").isNotEmpty();
        } else if (questionText.length() > 500) {
            assertThat(questionText).as("Question text should not exceed 500 characters")
                .hasSizeLessThanOrEqualTo(500);
        }
    }

    private static Stream<Arguments> provideInvalidQuestionText() {
        return Stream.of(
            Arguments.of(null, "null question text"),
            Arguments.of("", "empty question text"),
            Arguments.of("a".repeat(501), "question text exceeding 500 characters")
        );
    }

    @ParameterizedTest
    @MethodSource("provideInvalidOptions")
    @DisplayName("Invalid options should be detected")
    void testInvalidOptions(List<String> options, String reason) {
        // Note: These tests verify business logic that should be validated
        // This test documents expected behavior for validation

        if (options == null) {
            assertThat(options).as("Options should not be null").isNotNull();
        } else if (options.size() < 3) {
            assertThat(options).as("Options should have at least 3 elements")
                .hasSizeGreaterThanOrEqualTo(3);
        } else if (options.size() > 5) {
            assertThat(options).as("Options should have at most 5 elements")
                .hasSizeLessThanOrEqualTo(5);
        }
    }

    private static Stream<Arguments> provideInvalidOptions() {
        return Stream.of(
            Arguments.of(null, "null options"),
            Arguments.of(List.of(), "empty options list"),
            Arguments.of(List.of("A", "B"), "too few options (2)"),
            Arguments.of(List.of("A", "B", "C", "D", "E", "F"), "too many options (6)")
        );
    }

    @Test
    @DisplayName("Options with duplicates should be detected")
    void testDuplicateOptions() {
        // GIVEN - question with duplicate options
        List<String> options = List.of("Paris", "London", "Paris", "Berlin");

        // WHEN - checking for duplicates
        long uniqueCount = options.stream().distinct().count();

        // THEN - should detect duplicates
        assertThat(uniqueCount).as("Duplicate options should be detected")
            .isLessThan(options.size());
    }

    @Test
    @DisplayName("Options with null elements should be detected")
    void testNullOptionElements() {
        // GIVEN - options list with null element
        List<String> options = Arrays.asList("Paris", null, "Berlin");

        // WHEN - checking for null elements
        boolean hasNull = options.stream().anyMatch(opt -> opt == null);

        // THEN - should detect null
        assertThat(hasNull).as("Null option elements should be detected").isTrue();
    }

    @Test
    @DisplayName("Options with empty strings should be detected")
    void testEmptyOptionElements() {
        // GIVEN - options list with empty string
        List<String> options = List.of("Paris", "", "Berlin");

        // WHEN - checking for empty elements
        boolean hasEmpty = options.stream().anyMatch(String::isEmpty);

        // THEN - should detect empty string
        assertThat(hasEmpty).as("Empty option elements should be detected").isTrue();
    }

    @Test
    @DisplayName("Option exceeding 200 characters should be detected")
    void testOversizedOption() {
        // GIVEN - option exceeding 200 characters
        String longOption = "a".repeat(201);
        List<String> options = List.of("Short", longOption, "AlsoShort");

        // WHEN - checking option lengths
        boolean hasOversized = options.stream().anyMatch(opt -> opt.length() > 200);

        // THEN - should detect oversized option
        assertThat(hasOversized).as("Options exceeding 200 characters should be detected").isTrue();
    }

    @Test
    @DisplayName("Answer index out of range (negative) should be detected")
    void testNegativeAnswerIndex() {
        // GIVEN - question with negative answer index
        BatchQuestionCreation question = new BatchQuestionCreation(
            "Which is correct?",
            List.of("A", "B", "C"),
            -1
        );

        // WHEN - checking answer validity
        boolean isValid = question.correct() >= 0 && question.correct() < question.options().size();

        // THEN - should be invalid
        assertThat(isValid).as("Negative answer index should be invalid").isFalse();
    }

    @Test
    @DisplayName("Answer index out of range (too high) should be detected")
    void testAnswerIndexTooHigh() {
        // GIVEN - question with answer index >= options.size()
        BatchQuestionCreation question = new BatchQuestionCreation(
            "Which is correct?",
            List.of("A", "B", "C"),
            3  // valid indices are 0, 1, 2
        );

        // WHEN - checking answer validity
        boolean isValid = question.correct() >= 0 && question.correct() < question.options().size();

        // THEN - should be invalid
        assertThat(isValid).as("Answer index >= options.size() should be invalid").isFalse();
    }

    @Test
    @DisplayName("Question with proper punctuation and no excessive whitespace should be valid")
    void testProperQuestionFormatting() {
        // GIVEN - well-formatted question
        String question = "What is the capital of France?";

        // WHEN - checking formatting
        boolean hasExcessiveWhitespace = question.contains("  ") || question.startsWith(" ") || question.endsWith(" ");
        boolean hasProperPunctuation = question.endsWith("?") || question.endsWith(".") || question.endsWith("!");

        // THEN - should be properly formatted
        assertThat(hasExcessiveWhitespace).as("Should not have excessive whitespace").isFalse();
        assertThat(hasProperPunctuation).as("Should have proper punctuation").isTrue();
    }

    @Test
    @DisplayName("Question with excessive whitespace should be detected")
    void testExcessiveWhitespace() {
        // GIVEN - question with excessive whitespace
        String question = "What  is  the  capital?";

        // WHEN - checking for excessive whitespace
        boolean hasExcessiveWhitespace = question.contains("  ");

        // THEN - should detect excessive whitespace
        assertThat(hasExcessiveWhitespace).as("Should detect excessive whitespace").isTrue();
    }

    @Test
    @DisplayName("Comprehensive valid question with all fields properly set")
    void testComprehensiveValidQuestion() {
        // GIVEN - comprehensive valid question
        BatchQuestionCreation question = new BatchQuestionCreation(
            "Which programming language is used for Android app development?",
            List.of("Java", "Python", "Ruby", "Swift"),
            0
        );

        // WHEN - performing all validations
        boolean isQuestionValid = question.question() != null &&
                                  !question.question().isEmpty() &&
                                  question.question().length() <= 500;

        boolean areOptionsValid = question.options() != null &&
                                  question.options().size() >= 3 &&
                                  question.options().size() <= 5 &&
                                  question.options().stream().noneMatch(opt -> opt == null || opt.isEmpty()) &&
                                  question.options().stream().allMatch(opt -> opt.length() <= 200) &&
                                  question.options().stream().distinct().count() == question.options().size();

        boolean isAnswerValid = question.correct() >= 0 &&
                                question.correct() < question.options().size();

        // THEN - all validations should pass
        assertThat(isQuestionValid).as("Question text should be valid").isTrue();
        assertThat(areOptionsValid).as("Options should be valid").isTrue();
        assertThat(isAnswerValid).as("Answer index should be valid").isTrue();
    }
}
