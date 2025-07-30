package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.dto.question.QuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionDetails;
import com.evaitcs.content.quizzer.dto.question.QuestionEdit;
import com.evaitcs.content.quizzer.entity.Question;
import com.evaitcs.content.quizzer.mapper.QuestionMapper;
import com.evaitcs.content.quizzer.repository.QuestionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import xyz.catuns.spring.base.dto.PageList;

@Service
public class QuestionService {


    private final QuestionMapper mapper = QuestionMapper.INSTANCE;
    private final QuestionRepository repository;

    public QuestionService(QuestionRepository repository) {
        this.repository = repository;
    }

    public PageList<QuestionDetails> getAllQuestions(PageRequest pageRequest) {
        Page<Question> all = repository.findAll(pageRequest);
        return mapper.toPageList(all);
    }

    public QuestionDetails createQuestion(QuestionCreation questionCreation) {
        Question question = mapper.map(questionCreation);
        question = repository.save(question);
        return mapper.toDetails(question);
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

}
