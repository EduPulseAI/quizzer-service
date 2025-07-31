package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.dto.question.BatchQuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionDetails;
import com.evaitcs.content.quizzer.dto.question.QuestionEdit;
import com.evaitcs.content.quizzer.entity.Question;
import com.evaitcs.content.quizzer.entity.Topic;
import com.evaitcs.content.quizzer.exception.QuestionNotFoundException;
import com.evaitcs.content.quizzer.mapper.QuestionMapper;
import com.evaitcs.content.quizzer.repository.QuestionRepository;
import com.evaitcs.content.quizzer.repository.TopicRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import xyz.catuns.spring.base.dto.PageList;

import java.util.*;

@Service
public class QuestionService {

    private static final Logger log = LoggerFactory.getLogger(QuestionService.class);
    private final QuestionMapper mapper = QuestionMapper.INSTANCE;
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

    public QuestionDetails createQuestion(QuestionCreation questionCreation) {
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

    public QuestionDetails editQuestion(Long id, QuestionEdit questionEdit) {
        Question question = repository.findById(id)
                .orElseThrow(() -> new QuestionNotFoundException(id));
        mapper.update(question, questionEdit);
        question = repository.save(question);
        return mapper.toDetails(question);
    }

    public void disableQuestion(Long id) {
        repository.deleteById(id);
    }

    public Map<String, Integer> createQuestionBatch(Map<String, List<BatchQuestionCreation>> batch) {
        List<Question> questions = batch.entrySet().stream()
                .flatMap(mapper::toCreationStream)
                .map(mapper::map)
                .toList();
        repository.saveAll(questions);
        return mapper.toTopicCount(questions);

    }

}
