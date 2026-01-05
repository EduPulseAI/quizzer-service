package com.evaitcs.content.quizzer.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Configuration class for Gemini AI question generation.
 *
 * This configuration loads the prompt template for generating quiz questions
 * using Google's Gemini model via Spring AI Vertex AI integration.
 */
@Slf4j
@Configuration
public class GeminiConfig {

    @Value("classpath:prompts/question-generation.txt")
    private Resource promptResource;

    /**
     * Creates a PromptTemplate bean for question generation.
     *
     * The template supports the following placeholders:
     * - {questionCount}: Number of questions to generate
     * - {topic}: The subject area for question generation
     * - {difficultyLevel}: Target difficulty (beginner, intermediate, advanced, mixed)
     * - {skillTagsSection}: Optional section for specific skills/subtopics
     * - {courseContextSection}: Optional section for course context (grade level, etc.)
     * - {existingQuestionsSection}: Optional section listing existing questions to avoid duplicates
     *
     * @return PromptTemplate configured with the question generation prompt
     * @throws IOException if the prompt template file cannot be read
     */
    @Bean
    PromptTemplate questionGeneratorPromptTemplate() throws IOException {
        String promptText = promptResource.getContentAsString(StandardCharsets.UTF_8);
        return PromptTemplate.builder()
                .renderer(StTemplateRenderer.builder()
                        .startDelimiterToken('<')
                        .endDelimiterToken('>')
                        .build())
                .template(promptText)
                .build();
    }
}
