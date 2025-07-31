package com.evaitcs.content.quizzer.mapper;

import com.evaitcs.content.quizzer.dto.topic.TopicCreation;
import com.evaitcs.content.quizzer.dto.topic.TopicDetails;
import com.evaitcs.content.quizzer.dto.topic.TopicEdit;
import com.evaitcs.content.quizzer.entity.Question;
import com.evaitcs.content.quizzer.entity.Topic;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import xyz.catuns.spring.base.mapper.EntityMapper;

import java.util.Set;

@Mapper
public interface TopicMapper extends EntityMapper<Topic, TopicDetails, TopicEdit> {

  TopicMapper INSTANCE = Mappers.getMapper(TopicMapper.class);

  @Override
  @Mapping(target = "questions", source = "questions", qualifiedByName = "questionsCount")
  TopicDetails toDetails(Topic entity);

  @Named("questionsCount")
  default Long questionsCount(Set<Question> questions) {
    return (long) questions.size();
  }

  Topic map(TopicCreation topicCreation);
}
