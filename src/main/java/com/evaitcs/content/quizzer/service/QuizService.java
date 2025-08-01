package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.dto.quiz.QuizChoiceCreation;
import com.evaitcs.content.quizzer.dto.quiz.QuizCreation;
import com.evaitcs.content.quizzer.dto.quiz.QuizDetails;
import com.evaitcs.content.quizzer.dto.quiz.QuizResponseDetails;
import com.evaitcs.content.quizzer.entity.*;
import com.evaitcs.content.quizzer.exception.QuestionNotFoundException;
import com.evaitcs.content.quizzer.exception.QuestionOptionNotFoundException;
import com.evaitcs.content.quizzer.exception.QuizNotFoundException;
import com.evaitcs.content.quizzer.exception.QuizResponseExistsException;
import com.evaitcs.content.quizzer.mapper.QuizMapper;
import com.evaitcs.content.quizzer.repository.QuestionRepository;
import com.evaitcs.content.quizzer.repository.QuizRepository;
import com.evaitcs.content.quizzer.specification.QuestionSpecification;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import xyz.catuns.spring.base.dto.PageList;
import xyz.catuns.spring.base.service.JpaCrudService;

import java.util.List;
import java.util.Optional;

@Service
public class QuizService extends JpaCrudService<Quiz, Long, QuizDetails> {

    private final static QuizMapper mapper = QuizMapper.INSTANCE;
    private final QuizRepository repository;
    private final QuestionRepository questionRepository;

    public QuizService(QuizRepository repository, QuestionRepository questionRepository) {
        this.repository = repository;
        this.questionRepository = questionRepository;
    }


    public PageList<QuizDetails> getAllQuizzes(PageRequest pageRequest) {
        Page<Quiz> all = repository.findAll(pageRequest);
        return mapper.toPageList(all);
    }

    public QuizDetails createQuiz(QuizCreation quizCreation) {
        List<Question> questions = getQuestions(quizCreation);

        List<QuestionPosition> positions = mapper.toPosition(questions);

        Quiz quiz = new Quiz(positions);
        quiz.setTopic(quizCreation.topic());

        quiz = repository.save(quiz);
        return mapper.toDetails(quiz);
    }

    private List<Question> getQuestions(QuizCreation creation) {
        Pageable pageable = PageRequest.of(0, creation.questions());
        Specification<Question> spec = QuestionSpecification.hasTopicTitle(creation.topic());
        Page<Question> all = questionRepository.findAll(spec, pageable);
        return all.getContent();
    }

    @Override
    protected QuizMapper getMapper() {
        return mapper;
    }

    @Override
    protected JpaRepository<Quiz, Long> getRepository() {
        return this.repository;
    }

    @Override
    public <C> QuizDetails create(C creation) {
        if (creation instanceof QuizCreation) {
            return createQuiz((QuizCreation) creation);
        }
        return null;
    }

    public QuizDetails getQuiz(Long id) {
        Quiz quiz = repository.findByIdWithQuestions(id)
                .orElseThrow(() -> new QuizNotFoundException(id));
        return mapper.toDetails(quiz);
    }

    public QuizResponseDetails addQuestionChoice(Long quizId, @Valid QuizChoiceCreation choiceCreation) {
        Quiz quiz = repository.findByIdWithResponses(quizId).orElseThrow(
                () -> new QuizNotFoundException(quizId));
        boolean anyMatch = quiz.getResponses().stream().anyMatch(r -> {
            return r.getChoice().getQuestion().getId().equals(choiceCreation.questionId());
        });

        if (anyMatch) {
            throw new QuizResponseExistsException(choiceCreation.questionId());
        }
        Question question = questionRepository.findById(choiceCreation.questionId()).orElseThrow(
                () -> new QuestionNotFoundException(choiceCreation.questionId()));
        Optional<QuestionOption> questionOption = question.getOptions().stream()
                .filter(o -> o.getId().equals(choiceCreation.optionId()))
                .findFirst();
        if (questionOption.isEmpty()) {
            throw new QuestionOptionNotFoundException(choiceCreation.optionId());
        }
        QuizResponse quizResponse = new QuizResponse(questionOption.get());
        quiz.addResponse(quizResponse);
        repository.save(quiz);

        return mapper.toQuizResponseDetails(quizResponse);
    }
}
