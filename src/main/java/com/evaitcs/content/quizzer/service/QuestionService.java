package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.dto.question.BatchQuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionDetails;
import com.evaitcs.content.quizzer.entity.Question;
import com.evaitcs.content.quizzer.entity.Topic;
import com.evaitcs.content.quizzer.mapper.QuestionMapper;
import com.evaitcs.content.quizzer.repository.QuestionRepository;
import com.evaitcs.content.quizzer.repository.TopicRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import xyz.catuns.spring.base.dto.PageList;
import xyz.catuns.spring.base.mapper.EntityMapper;
import xyz.catuns.spring.base.service.JpaCrudService;

import java.util.*;

@Service
public class QuestionService extends JpaCrudService<Question, Long, QuestionDetails> {

    private static final QuestionMapper mapper = QuestionMapper.INSTANCE;
    private final QuestionRepository repository;
    private final TopicRepository topicRepository;

    public QuestionService(QuestionRepository repository, TopicRepository topicRepository) {
        this.repository = repository;
        this.topicRepository = topicRepository;
    }

    public PageList<QuestionDetails> getAllQuestions(PageRequest pageRequest) {
        Page<Question> all = repository.findAll(pageRequest);
        return mapper.toPageList(all);
    }

    public QuestionDetails create(QuestionCreation questionCreation) {
        Topic topic = getTopic(questionCreation.topic());
        Question question = mapper.map(questionCreation);
        question.addTopic(topic);
        question = repository.save(question);
        return mapper.toDetails(question);
    }

    private Topic getTopic(String topic) {
        return topicRepository.findByTitle(topic)
                .orElseGet(() -> new Topic(topic));
    }

    public Map<String, Integer> createQuestionBatch(Map<String, List<BatchQuestionCreation>> batch) {
        List<Question> questions = batch.entrySet().stream()
                .flatMap(mapper::toCreationStream)
                .map(creation -> {
                    Question question = mapper.map(creation);
                    Topic topic = getTopic(creation.topic());
                    question.addTopic(topic);
                    return question;
                })
                .map(repository::save)
                .toList();
        return mapper.toTopicCount(questions);
    }

    @Override
    protected EntityMapper<Question, QuestionDetails, ?> getMapper() {
        return mapper;
    }

    @Override
    protected JpaRepository<Question, Long> getRepository() {
        return this.repository;
    }

  @Override
  public QuestionDetails create(Object object) {
      QuestionCreation questionCreation = objectMapper.convertValue(object, QuestionCreation.class);
      return this.create(questionCreation);
  }
}
