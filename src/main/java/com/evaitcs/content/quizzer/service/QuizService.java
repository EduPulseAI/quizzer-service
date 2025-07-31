package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.dto.quiz.QuizCreation;
import com.evaitcs.content.quizzer.dto.quiz.QuizDetails;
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
import xyz.catuns.spring.base.service.JpaCrudService;

import java.util.List;
import java.util.Set;

@Service
public class QuizService extends JpaCrudService<Quiz, Long, QuizDetails> {

    private final static QuizMapper mapper = QuizMapper.INSTANCE;
    private final TopicRepository topicRepository;
    private final QuestionRepository questionRepository;

    public QuizService(QuizRepository repository, TopicRepository topicRepository, QuestionRepository questionRepository) {
        super(repository);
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
        quiz.setTopic(quizCreation.topic());

        quiz = repository.save(quiz);
        return mapper.toDetails(quiz);
    }

    @Override
    protected QuizMapper mapper() {
        return mapper;
    }

    @Override
    public <C> QuizDetails create(C creation) {
        if (creation instanceof QuizCreation) {
            return createQuiz((QuizCreation) creation);
        }
        return null;
    }
}
