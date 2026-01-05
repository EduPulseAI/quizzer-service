package com.evaitcs.content.quizzer.prompt;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class PromptBuilder {

    private final PromptTemplate questionGeneratorPromptTemplate;

    /**
     * Builds the prompt using the template and parameters.
     */
    public Prompt buildPrompt(
            String topicOrCourse,
            int questionCount,
            String difficultyLevel,
            List<String> skillTags,
            String courseContext,
            List<String> existingQuestions) {

        Map<String, Object> promptVariables = Map.of(
                "topicOrCourse", topicOrCourse,
                "questionCount", String.valueOf(questionCount),
                "difficultyLevel", difficultyLevel,
                "skillTagsSection", buildSkillTagsSection(skillTags),
                "courseContextSection", buildCourseContextSection(courseContext),
                "existingQuestionsSection", buildExistingQuestionsSection(existingQuestions)
        );

        return questionGeneratorPromptTemplate.create(promptVariables);
    }

    private String buildSkillTagsSection(List<String> skillTags) {
        if (skillTags == null || skillTags.isEmpty()) {
            return "";
        }
        return "FOCUS ON THESE SKILLS: " + String.join(", ", skillTags);
    }

    private String buildCourseContextSection(String courseContext) {
        if (courseContext == null || courseContext.isBlank()) {
            return "";
        }
        return "COURSE CONTEXT: " + courseContext;
    }

    private String buildExistingQuestionsSection(List<String> existingQuestions) {
        if (existingQuestions == null || existingQuestions.isEmpty()) {
            return "";
        }

        StringBuilder section = new StringBuilder("\nEXISTING QUESTIONS TO AVOID:\n");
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

}
