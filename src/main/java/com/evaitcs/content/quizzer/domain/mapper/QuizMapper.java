package com.evaitcs.content.quizzer.domain.mapper;

import com.evaitcs.content.quizzer.domain.dto.quiz.QuizCreation;
import com.evaitcs.content.quizzer.domain.dto.quiz.QuizDetails;
import com.evaitcs.content.quizzer.domain.dto.quiz.QuizResponseDetails;
import com.evaitcs.content.quizzer.domain.entity.Question;
import com.evaitcs.content.quizzer.domain.entity.QuestionPosition;
import com.evaitcs.content.quizzer.domain.entity.Quiz;
import com.evaitcs.content.quizzer.domain.entity.QuizResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;
import static org.mapstruct.MappingConstants.ComponentModel.SPRING;
import static org.mapstruct.ReportingPolicy.*;

@Mapper(
        componentModel = SPRING,
        injectionStrategy = CONSTRUCTOR,
        unmappedTargetPolicy = IGNORE,
        uses = QuestionMapper.class)
public interface QuizMapper {

    @Mapping(target = "questions", ignore = true)
    Quiz map(QuizCreation creation);

    QuizDetails toDetails(Quiz entity);

    @Mapping(target = "questionId", source = "choice.question.id")
    @Mapping(target = "choice", source = "choice.value")
    @Mapping(target = "optionId", source = "choice.id")
    @Mapping(target = "correct", source = "choice.correct")
    @Mapping(target = "attempt", source = "attempt")
    @Mapping(target = "createdAt", source = "createdAt")
    QuizResponseDetails toQuizResponseDetails(QuizResponse responses);

    default List<QuestionPosition> toPosition(List<Question> questionsToShuffle) {
        List<Question> shuffled = new ArrayList<>(questionsToShuffle);
        Collections.shuffle(shuffled);
        AtomicInteger position = new AtomicInteger(1);
        return shuffled.stream()
                .map(q -> new QuestionPosition(q, position.getAndIncrement()))
                .toList();
    }
}
