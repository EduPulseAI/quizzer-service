package com.evaitcs.content.quizzer.mapper;

import com.evaitcs.content.quizzer.dto.quiz.QuizCreation;
import com.evaitcs.content.quizzer.dto.quiz.QuizDetails;
import com.evaitcs.content.quizzer.dto.quiz.QuizEdit;
import com.evaitcs.content.quizzer.dto.quiz.QuizResponseDetails;
import com.evaitcs.content.quizzer.entity.Question;
import com.evaitcs.content.quizzer.entity.Quiz;
import com.evaitcs.content.quizzer.entity.QuizResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import xyz.catuns.spring.base.mapper.EntityMapper;

import java.util.List;

@Mapper
public interface QuizMapper extends EntityMapper<Quiz, QuizDetails, QuizCreation, QuizEdit> {
  QuizMapper INSTANCE = Mappers.getMapper(QuizMapper.class);

  @Override
  @Mapping(target = "questions", ignore = true)
  Quiz map(QuizCreation creation);

  @Override
  @Mapping(target = "questions", source = "questions", qualifiedByName = "questionsSize")
  QuizDetails toDetails(Quiz entity);

  @Named("questionsSize")
  default int questionsSize(List<Question> questions) {
    return questions.size();
  }

  @Mapping(target = "question", source = "choice.question.question")
  @Mapping(target = "choice", source = "choice.value")
  @Mapping(target = "correct", source = "choice.correct")
  QuizResponseDetails toQuizResponseDetails(QuizResponse responses);
}
