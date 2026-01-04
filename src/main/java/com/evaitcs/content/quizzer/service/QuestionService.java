package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.domain.dto.question.BatchQuestionCreation;
import com.evaitcs.content.quizzer.domain.dto.question.QuestionCreation;
import com.evaitcs.content.quizzer.domain.dto.question.QuestionDetails;
import com.evaitcs.content.quizzer.domain.dto.question.QuestionEdit;
import com.evaitcs.content.quizzer.domain.entity.Question;
import com.evaitcs.content.quizzer.domain.entity.Topic;
import com.evaitcs.content.quizzer.exception.QuestionNotFoundException;
import com.evaitcs.content.quizzer.domain.mapper.QuestionMapper;
import com.evaitcs.content.quizzer.domain.repository.QuestionRepository;
import com.evaitcs.content.quizzer.domain.repository.TopicRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import xyz.catuns.spring.base.exception.controller.NotFoundException;

import java.util.List;
import java.util.Map;

@Service
public class QuestionService {

    private final QuestionMapper mapper;
    private final QuestionRepository repository;
    private final TopicRepository topicRepository;

    public QuestionService(QuestionMapper mapper, QuestionRepository repository, TopicRepository topicRepository) {
        this.mapper = mapper;
        this.repository = repository;
        this.topicRepository = topicRepository;
    }

    public Page<QuestionDetails> getAllQuestions(PageRequest pageRequest) {
        Page<Question> all = repository.findAll(pageRequest);
        return all.map(mapper::toDetails);
    }

    public QuestionDetails create(QuestionCreation questionCreation) {
        Topic topic = getOrResolveTopic(questionCreation.topic());
        Question question = mapper.map(questionCreation);
        question.addTopic(topic);
        question = repository.save(question);
        return mapper.toDetails(question);
    }

    private Topic getOrResolveTopic(String topic) {
        return topicRepository.findByTitle(topic)
                .orElseGet(() -> new Topic(topic));
    }

    public Map<String, Integer> createQuestionBatch(Map<String, List<BatchQuestionCreation>> batch) {
        List<Question> questions = batch.entrySet().stream()
                .flatMap(mapper::toCreationStream)
                .map(creation -> {
                    Question question = mapper.map(creation);
                    Topic topic = getOrResolveTopic(creation.topic());
                    question.addTopic(topic);
                    return question;
                })
                .map(repository::save)
                .toList();
        return mapper.toTopicCount(questions);
    }

    public List<QuestionDetails> getAll() {
        return this.repository.findAll().stream()
                .map(mapper::toDetails)
                .toList();
    }

    public QuestionDetails edit(Long questionId, QuestionEdit questionEdit) {
        Question question = this.repository.findById(questionId)
                .orElseThrow(() -> new NotFoundException("No question found"));
        return null;
    }

    public void delete(Long questionId) {

    }

    public QuestionDetails getQuestionDetails(Long questionId) {
        var question = this.repository.findById(questionId).orElseThrow(
                () -> new QuestionNotFoundException(questionId)
        );

        return mapper.toDetails(question);
    }
}
