package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.dto.quiz.QuizCreation;
import com.evaitcs.content.quizzer.dto.quiz.QuizDetails;
import com.evaitcs.content.quizzer.dto.quiz.QuizEdit;
import com.evaitcs.content.quizzer.entity.Question;
import com.evaitcs.content.quizzer.entity.Quiz;
import com.evaitcs.content.quizzer.exception.QuizNotFoundException;
import com.evaitcs.content.quizzer.mapper.QuizMapper;
import com.evaitcs.content.quizzer.repository.QuestionRepository;
import com.evaitcs.content.quizzer.repository.QuizRepository;
import com.evaitcs.content.quizzer.repository.TopicRepository;
import com.evaitcs.content.quizzer.utils.Randomizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import xyz.catuns.spring.base.dto.PageList;

import java.util.List;
import java.util.Set;

@Service
public class QuizService {

    private final QuizMapper mapper = QuizMapper.INSTANCE;
    private final QuizRepository repository;
    private final TopicRepository topicRepository;
    private final QuestionRepository questionRepository;

    public QuizService(QuizRepository repository, TopicRepository topicRepository, QuestionRepository questionRepository) {
        this.repository = repository;
        this.topicRepository = topicRepository;
        this.questionRepository = questionRepository;
    }

    public PageList<QuizDetails> getAllQuizzes(PageRequest pageRequest) {
        Page<Quiz> all = repository.findAll(pageRequest);
        return mapper.toPageList(all);
    }

    public QuizDetails createQuiz(QuizCreation quizCreation) {
        List<Long> questionIds = topicRepository.findQuestionIdsByTitle(quizCreation.topic());
        Set<Long> randomIds = Randomizer.randomize(questionIds, quizCreation.questions());
        List<Question> questions = questionRepository.findAllById(randomIds);
        Quiz quiz = new Quiz(questions);
        quiz = repository.save(quiz);
        return mapper.toDetails(quiz);
    }

    public QuizDetails editQuiz(Long id, QuizEdit quizEdit) {
        Quiz quiz = repository.findById(id)
                .orElseThrow(() -> new QuizNotFoundException(id));
        mapper.update(quiz, quizEdit);
        quiz = repository.save(quiz);
        return mapper.toDetails(quiz);
    }

    public void disableQuiz(Long id) {
        repository.deleteById(id);
    }

    public QuizDetails getQuiz(Long id) {
        Quiz quiz = repository.findById(id)
                .orElseThrow(() -> new QuizNotFoundException(id));
        return mapper.toDetails(quiz);
    }
}
