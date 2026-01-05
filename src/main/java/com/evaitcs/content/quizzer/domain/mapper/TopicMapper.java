package com.evaitcs.content.quizzer.domain.mapper;

import com.evaitcs.content.quizzer.domain.dto.topic.TopicCreation;
import com.evaitcs.content.quizzer.domain.dto.topic.TopicDetails;
import com.evaitcs.content.quizzer.domain.entity.Question;
import com.evaitcs.content.quizzer.domain.entity.Topic;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;
import static org.mapstruct.MappingConstants.ComponentModel.SPRING;
import static org.mapstruct.ReportingPolicy.IGNORE;

@Mapper(
        componentModel = SPRING,
        injectionStrategy = CONSTRUCTOR,
        unmappedTargetPolicy = IGNORE)
public interface TopicMapper {

    @Mapping(target = "questions", expression = "java((long)entity.getQuestions().size())")
    TopicDetails toDetails(Topic entity);

    Topic map(TopicCreation topicCreation);

    @Named("toTitleList")
    default List<String> toTitleList(Set<Topic> topics) {
        if (topics == null) {
            return Collections.emptyList();
        }
        synchronized (topics) {
            return (new HashSet<>(topics)).stream()
                    .map(Topic::getTitle)
                    .toList();
        }
    }
}
