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

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper
public interface TopicMapper extends EntityMapper<Topic, TopicDetails, TopicCreation,TopicEdit> {
  TopicMapper INSTANCE = Mappers.getMapper(TopicMapper.class);

  @Override
  @Mapping(target = "questions", source = "questions", qualifiedByName = "questionToString")
  TopicDetails toDetails(Topic entity);

  @Named("questionToString")
  default Set<String> questionToString(Set<Question> questions) {
    return questions.stream()
      .map(Question::getQuestion)
      .collect(Collectors.toSet());
  }

  @Override
  List<TopicDetails> toDetails(Collection<Topic> entity);
}
