package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.domain.dto.quiz.*;
import com.evaitcs.content.quizzer.domain.entity.*;
import com.evaitcs.content.quizzer.exception.QuestionNotFoundException;
import com.evaitcs.content.quizzer.exception.QuestionOptionNotFoundException;
import com.evaitcs.content.quizzer.exception.QuizNotFoundException;
import com.evaitcs.content.quizzer.exception.QuizResponseExistsException;
import com.evaitcs.content.quizzer.domain.mapper.QuizMapper;
import com.evaitcs.content.quizzer.domain.repository.QuestionRepository;
import com.evaitcs.content.quizzer.domain.repository.QuizRepository;
import com.evaitcs.content.quizzer.domain.specification.QuestionSpecification;
import jakarta.validation.Valid;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    private final QuizMapper mapper;
    private final QuizRepository repository;
    private final QuestionRepository questionRepository;

    public QuizService(QuizMapper mapper, QuizRepository repository, QuestionRepository questionRepository) {
        this.mapper = mapper;
        this.repository = repository;
        this.questionRepository = questionRepository;
    }


    public Page<QuizDetails> getAllQuizzes(PageRequest pageRequest) {
        Page<Quiz> all = repository.findAll(pageRequest);
        return all.map(mapper::toDetails);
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

    public QuizDetails getQuiz(Long id) {
        Quiz quiz = repository.findByIdWithQuestions(id)
                .orElseThrow(() -> new QuizNotFoundException(id));
        return mapper.toDetails(quiz);
    }

    public QuizResponseDetails addQuestionChoice(Long quizId, @Valid QuizChoiceCreation choiceCreation) {
        // Find quiz
        Quiz currentQuiz = repository.findByIdWithResponses(quizId)
                .orElseThrow(() -> new QuizNotFoundException(quizId));

        // Find question
        Question targetQuestion = questionRepository.findById(choiceCreation.questionId())
                .orElseThrow(() -> new QuestionNotFoundException(choiceCreation.questionId()));

        // Find selected option
        QuestionOption selectedOption = targetQuestion.getOptions().stream()
                .filter(o -> o.getId().equals(choiceCreation.optionId()))
                .findFirst().orElseThrow(() ->
                        new QuestionOptionNotFoundException(choiceCreation.optionId())
                );

        // Find existing responses for question
        int previousAttempts = (int) currentQuiz.getResponses().stream()
                .filter(r -> r.getChoice().getQuestion().equals(targetQuestion))
                .count();

        QuizResponse quizResponse = new QuizResponse(selectedOption);
        quizResponse.setAttempt(previousAttempts + 1);
        currentQuiz.addResponse(quizResponse);
        repository.save(currentQuiz);

        return mapper.toQuizResponseDetails(quizResponse);
    }


    public QuizDetails edit(Long quizId, QuizEdit quizEdit) {
        throw new NotImplementedException();
    }

    public void delete(Long quizId) {
        throw new NotImplementedException();
    }
}
