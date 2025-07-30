package com.evaitcs.content.quizzer.mapper;

import com.evaitcs.content.quizzer.dto.quiz.QuizCreation;
import com.evaitcs.content.quizzer.dto.quiz.QuizDetails;
import com.evaitcs.content.quizzer.dto.quiz.QuizEdit;
import com.evaitcs.content.quizzer.entity.Quiz;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import xyz.catuns.spring.base.mapper.EntityMapper;

@Mapper
public interface QuizMapper extends EntityMapper<Quiz, QuizDetails, QuizCreation, QuizEdit> {
  QuizMapper INSTANCE = Mappers.getMapper(QuizMapper.class);

  @Override
  @Mapping(target = "topic", ignore = true)
  Quiz map(QuizCreation creation);
}
