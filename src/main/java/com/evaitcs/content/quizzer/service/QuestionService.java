package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.dto.question.BatchQuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionDetails;
import com.evaitcs.content.quizzer.dto.question.QuestionEdit;
import com.evaitcs.content.quizzer.entity.Question;
import com.evaitcs.content.quizzer.entity.QuestionOption;
import com.evaitcs.content.quizzer.entity.Topic;
import com.evaitcs.content.quizzer.mapper.QuestionMapper;
import com.evaitcs.content.quizzer.repository.QuestionRepository;
import com.evaitcs.content.quizzer.repository.TopicRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import xyz.catuns.spring.base.dto.PageList;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
                .orElseThrow(() -> new EntityNotFoundException("no question " + id));
        mapper.update(question, questionEdit);
        question = repository.save(question);
        return mapper.toDetails(question);
    }

    public void disableQuestion(Long id) {
        repository.deleteById(id);
    }

    public Map<String, Integer> createQuestionBatch(Map<String, List<BatchQuestionCreation>> batch) {
        List<QuestionDetails> questions = batch.entrySet().stream()
                .flatMap(this::mapToQuestionCreation)
                .map(this::mapToQuestion)
                .map(this::saveQuestion)
                .filter(Objects::nonNull)
                .map(mapper::toDetails)
                .toList();

        return questions.stream()
                .flatMap(question -> question.topics().stream())
                .collect(Collectors.toMap(
                        topic -> topic,
                        topic -> 1,
                        Integer::sum
                ));
    }

    private Stream<QuestionCreation> mapToQuestionCreation(Map.Entry<String, List<BatchQuestionCreation>> entry) {
        String topic = entry.getKey();
        return entry.getValue().stream()
                .map(c -> mapper.toCreation(topic, c));
    }

    private Question saveQuestion(Question question) {
        try {
            return repository.save(question);
        } catch (Exception e) {
            log.info(e.getMessage());
        }
        return null;
    }

    private Question mapToQuestion(QuestionCreation creation) {
        Topic topic = getTopic(creation.topic());

        Set<QuestionOption> options = creation.options().stream()
                .map(QuestionOption::new)
                .collect(Collectors.toSet());

        Question question = new Question();
        question.setQuestion(creation.question());
        question.setAnswer(creation.answer());
        question.addOptions(options);
        question.addTopic(topic);

        return question;
    }
}
