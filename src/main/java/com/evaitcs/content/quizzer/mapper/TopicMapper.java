package com.evaitcs.content.quizzer.mapper;

import com.evaitcs.content.quizzer.dto.topic.TopicCreation;
import com.evaitcs.content.quizzer.dto.topic.TopicDetails;
import com.evaitcs.content.quizzer.dto.topic.TopicEdit;
import com.evaitcs.content.quizzer.entity.Topic;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import xyz.catuns.spring.base.mapper.EntityMapper;

@Mapper
public interface TopicMapper extends EntityMapper<Topic, TopicDetails, TopicCreation,TopicEdit> {
  TopicMapper INSTANCE = Mappers.getMapper(TopicMapper.class);
}
