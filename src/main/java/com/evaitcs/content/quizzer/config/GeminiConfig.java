package com.evaitcs.content.quizzer.config;

import com.google.cloud.vertexai.VertexAI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.model.vertexai.autoconfigure.gemini.VertexAiGeminiChatProperties;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatModel;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatOptions;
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
