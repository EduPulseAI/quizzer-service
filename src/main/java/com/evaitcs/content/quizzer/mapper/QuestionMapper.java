package com.evaitcs.content.quizzer.mapper;

import com.evaitcs.content.quizzer.dto.question.BatchQuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionDetails;
import com.evaitcs.content.quizzer.dto.question.QuestionEdit;
import com.evaitcs.content.quizzer.entity.Question;
import com.evaitcs.content.quizzer.entity.QuestionOption;
import com.evaitcs.content.quizzer.entity.Topic;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import xyz.catuns.spring.base.mapper.EntityMapper;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper
public interface QuestionMapper extends EntityMapper<Question, QuestionDetails, QuestionCreation, QuestionEdit> {
    QuestionMapper INSTANCE = Mappers.getMapper(QuestionMapper.class);

    @Override
    @Mapping(target = "topics", ignore = true)
    @Mapping(target = "options", source = "options", qualifiedByName = "asQuestionOption")
    Question map(QuestionCreation creation);

    @Named("asQuestionOption")
    default Set<QuestionOption> asQuestionOption(List<String> options) {
        return options.stream()
                .map(QuestionOption::new)
                .collect(Collectors.toSet());
    }

    @Override
    @Mapping(target = "answerId", source = "answer.id")
    @Mapping(target = "topics", source = "topics", qualifiedByName = "topicToString")
    QuestionDetails toDetails(Question entity);

    @Named("topicToString")
    default Set<String> topicToString(Set<Topic> topics) {
        return topics.stream()
                .map(Topic::getTitle)
                .collect(Collectors.toSet());
    }

    default QuestionCreation toCreation(String topic, BatchQuestionCreation c) {
        String answer = c.options().get(c.correct());
        return new QuestionCreation(topic, c.question(), answer, c.options());
    }

}
