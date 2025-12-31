package com.evaitcs.content.quizzer.mapper;

import com.evaitcs.content.quizzer.dto.topic.TopicCreation;
import com.evaitcs.content.quizzer.dto.topic.TopicDetails;
import com.evaitcs.content.quizzer.entity.Question;
import com.evaitcs.content.quizzer.entity.Topic;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.Set;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;
import static org.mapstruct.MappingConstants.ComponentModel.SPRING;
import static org.mapstruct.ReportingPolicy.IGNORE;

@Mapper(
    componentModel = SPRING,
    injectionStrategy = CONSTRUCTOR,
    unmappedTargetPolicy = IGNORE)
public interface TopicMapper {

  @Mapping(target = "questions", source = "questions", qualifiedByName = "questionsCount")
  TopicDetails toDetails(Topic entity);

  @Named("questionsCount")
  default Long questionsCount(Set<Question> questions) {
    return (long) questions.size();
  }

  Topic map(TopicCreation topicCreation);
}
