package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.domain.dto.question.*;
import com.evaitcs.content.quizzer.domain.dto.topic.TopicCount;
import com.evaitcs.content.quizzer.domain.entity.Question;
import com.evaitcs.content.quizzer.domain.entity.Topic;
import com.evaitcs.content.quizzer.domain.mapper.QuestionMapper;
import com.evaitcs.content.quizzer.domain.repository.QuestionRepository;
import com.evaitcs.content.quizzer.domain.repository.TopicRepository;
import com.evaitcs.content.quizzer.exception.QuestionNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import xyz.catuns.spring.base.exception.controller.ControllerException;
import xyz.catuns.spring.base.exception.controller.NotFoundException;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionMapper mapper;
    private final QuestionRepository repository;
    private final TopicRepository topicRepository;

    public QuestionService(
            QuestionMapper mapper,
            QuestionRepository repository,
            TopicRepository topicRepository
    ) {
        this.mapper = mapper;
        this.repository = repository;
        this.topicRepository = topicRepository;
    }

    public Page<QuestionDetails> getAllQuestions(Pageable pageable) {
        Page<Question> all = repository.findAll(pageable);
        return all.map(mapper::toDetails);
    }

    private Topic getOrResolveTopic(String topic) {
        return topicRepository.findByTitle(topic)
                .orElseGet(() -> new Topic(topic));
    }

    @Transactional
    public QuestionDetails edit(Long questionId, EditQuestionRequest editQuestionRequest) {
        Question question = this.repository.findById(questionId)
                .orElseThrow(() -> new NotFoundException("No question found"));
        return null;
    }

    @Transactional
    public void delete(Long questionId) {
        throw new ControllerException("Not implemented");
    }

    public QuestionDetails getQuestionDetails(Long questionId) {
        var question = this.repository.findById(questionId).orElseThrow(
                () -> new QuestionNotFoundException(questionId)
        );

        return mapper.toDetails(question);
    }


    @Transactional
    public QuestionDetails createQuestion(@Valid CreateQuestionRequest request) {
        Question question = mapper.toEntity(request.question());
        Topic topic = getOrResolveTopic(request.topic());
        question.addTopic(topic);
        question = repository.save(question);

        return mapper.toDetails(question);
    }

    public CreateQuestionBatchResponse createQuestionBatch(QuestionBatch request) {
        List<QuestionDetails> questions = mapper.toCreateQuestionList(request).stream()
                .map(this::createQuestion)
                .toList();
        List<TopicCount> topicCounts = mapper.toTopicCount(questions);

        return new CreateQuestionBatchResponse(topicCounts, questions);
    }
}
