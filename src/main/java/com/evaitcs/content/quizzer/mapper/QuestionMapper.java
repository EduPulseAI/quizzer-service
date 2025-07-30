package com.evaitcs.content.quizzer.mapper;

import com.evaitcs.content.quizzer.dto.question.QuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionDetails;
import com.evaitcs.content.quizzer.dto.question.QuestionEdit;
import com.evaitcs.content.quizzer.entity.Question;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import xyz.catuns.spring.base.mapper.EntityMapper;

@Mapper
public interface QuestionMapper extends EntityMapper<Question, QuestionDetails, QuestionCreation, QuestionEdit> {
    QuestionMapper INSTANCE = Mappers.getMapper(QuestionMapper.class);
}
