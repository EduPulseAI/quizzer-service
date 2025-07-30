package com.evaitcs.content.quizzer.config;

import com.evaitcs.content.quizzer.dto.question.BatchQuestionCreation;
import com.evaitcs.content.quizzer.mapper.QuestionMapper;
import com.evaitcs.content.quizzer.repository.QuestionRepository;
import com.evaitcs.content.quizzer.service.QuestionService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Slf4j
//@Configuration
public class QuestionConfig {

  private static final String QUESTIONS_JSON_PATH = "classpath:static/questions.json";
  private final QuestionService service;
  private final ResourceLoader loader;
  private final ObjectMapper mapper;

  public QuestionConfig(QuestionService service, ResourceLoader loader, ObjectMapper mapper) {
    this.service = service;
    this.loader = loader;
    this.mapper = mapper;
  }

  @PostConstruct
  void setup() throws IOException {
    Map<String, List<BatchQuestionCreation>> data = loadQuestions();
    Map<String, Integer> questionBatch = service.createQuestionBatch(data);
    log.info("question batch {}", questionBatch);
  }

  private Map<String, List<BatchQuestionCreation>> loadQuestions() throws IOException {
    Resource resource = loader.getResource(QUESTIONS_JSON_PATH);
    InputStream is = resource.getInputStream();
    return mapper.readValue(is, new TypeReference<>() {
    });
  }
}
