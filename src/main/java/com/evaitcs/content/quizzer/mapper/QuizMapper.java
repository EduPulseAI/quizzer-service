package com.evaitcs.content.quizzer.mapper;

import com.evaitcs.content.quizzer.dto.quiz.QuizCreation;
import com.evaitcs.content.quizzer.dto.quiz.QuizDetails;
import com.evaitcs.content.quizzer.dto.quiz.QuizEdit;
import com.evaitcs.content.quizzer.dto.quiz.QuizResponseDetails;
import com.evaitcs.content.quizzer.entity.Quiz;
import com.evaitcs.content.quizzer.entity.QuizResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import xyz.catuns.spring.base.mapper.EntityMapper;

@Mapper(uses = QuestionMapper.class)
public interface QuizMapper extends EntityMapper<Quiz, QuizDetails, QuizEdit> {
  QuizMapper INSTANCE = Mappers.getMapper(QuizMapper.class);

  @Mapping(target = "questions", ignore = true)
  Quiz map(QuizCreation creation);

  @Override
  QuizDetails toDetails(Quiz entity);

  @Mapping(target = "question", source = "choice.question.question")
  @Mapping(target = "choice", source = "choice.value")
  @Mapping(target = "correct", source = "choice.correct")
  QuizResponseDetails toQuizResponseDetails(QuizResponse responses);

}
