package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.dto.quiz.QuizCreation;
import com.evaitcs.content.quizzer.dto.quiz.QuizDetails;
import com.evaitcs.content.quizzer.dto.quiz.QuizEdit;
import com.evaitcs.content.quizzer.entity.Quiz;
import com.evaitcs.content.quizzer.entity.Topic;
import com.evaitcs.content.quizzer.mapper.QuizMapper;
import com.evaitcs.content.quizzer.repository.QuizRepository;
import com.evaitcs.content.quizzer.repository.TopicRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import xyz.catuns.spring.base.dto.PageList;

@Service
public class QuizService {

    private final QuizMapper mapper = QuizMapper.INSTANCE;
    private final QuizRepository repository;
    private final TopicRepository topicRepository;

    public QuizService(QuizRepository repository, TopicRepository topicRepository) {
        this.repository = repository;
        this.topicRepository = topicRepository;
    }

    public PageList<QuizDetails> getAllQuizzes(PageRequest pageRequest) {
        Page<Quiz> all = repository.findAll(pageRequest);
        return mapper.toPageList(all);
    }

    public QuizDetails createQuiz(QuizCreation quizCreation) {
        Topic topic = topicRepository.findByTitle(quizCreation.topic())
                .orElseGet(() -> new Topic(quizCreation.topic()));
        Quiz quiz = new Quiz(topic);
        quiz = repository.save(quiz);
        return mapper.toDetails(quiz);
    }

    public QuizDetails editQuiz(Long id, QuizEdit quizEdit) {
        Quiz quiz = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("no quiz " + id));
        mapper.update(quiz, quizEdit);
        quiz = repository.save(quiz);
        return mapper.toDetails(quiz);
    }

    public void disableQuiz(Long id) {
        repository.deleteById(id);
    }

}
