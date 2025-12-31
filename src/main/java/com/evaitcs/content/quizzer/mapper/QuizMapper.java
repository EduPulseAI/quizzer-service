package com.evaitcs.content.quizzer.mapper;

import com.evaitcs.content.quizzer.dto.quiz.QuizCreation;
import com.evaitcs.content.quizzer.dto.quiz.QuizDetails;
import com.evaitcs.content.quizzer.dto.quiz.QuizEdit;
import com.evaitcs.content.quizzer.dto.quiz.QuizResponseDetails;
import com.evaitcs.content.quizzer.entity.Question;
import com.evaitcs.content.quizzer.entity.QuestionPosition;
import com.evaitcs.content.quizzer.entity.Quiz;
import com.evaitcs.content.quizzer.entity.QuizResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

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

    @Mapping(target = "question", source = "choice.question.id")
    @Mapping(target = "choice", source = "choice.value")
    @Mapping(target = "option", source = "choice.id")
    @Mapping(target = "correct", source = "choice.correct")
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
