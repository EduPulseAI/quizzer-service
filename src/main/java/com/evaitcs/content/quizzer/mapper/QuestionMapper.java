package com.evaitcs.content.quizzer.mapper;

import com.evaitcs.content.quizzer.dto.question.BatchQuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionCreation;
import com.evaitcs.content.quizzer.dto.question.QuestionDetails;
import com.evaitcs.content.quizzer.entity.Question;
import com.evaitcs.content.quizzer.entity.Topic;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;
import static org.mapstruct.MappingConstants.ComponentModel.SPRING;
import static org.mapstruct.ReportingPolicy.IGNORE;

@Mapper(
    componentModel = SPRING,
    injectionStrategy = CONSTRUCTOR,
    unmappedTargetPolicy = IGNORE)
public interface QuestionMapper {

    QuestionMapper INSTANCE = Mappers.getMapper(QuestionMapper.class);

    @Mapping(target = "topics", ignore = true)
    default Question map(QuestionCreation creation) {
        if (creation == null) {
            return new Question();
        }

        Question question = new Question();
        question.setQuestion(creation.question());
        question.setOptions(creation.options());
        question.setAnswer(creation.answer());
        return question;
    }

    @Mapping(target = "answerId", source = "answer.id")
    @Mapping(target = "topics", source = "topics", qualifiedByName = "topicToTitle")
    QuestionDetails toDetails(Question entity);

    @Named("topicToTitle")
    default List<String> topicToTitle(Set<Topic> topics) {
        if (topics == null) {
            return Collections.emptyList();
        }
        synchronized (topics) {
            return (new HashSet<>(topics)).stream()
                    .map(Topic::getTitle)
                    .toList();
        }
    }

    default QuestionCreation toCreation(String topic, BatchQuestionCreation c) {
        String answer = c.options().get(c.correct());
        return new QuestionCreation(topic, c.question(), answer, c.options());
    }

    default Stream<QuestionCreation> toCreationStream(Map.Entry<String, List<BatchQuestionCreation>> entry) {
        String topic = entry.getKey();
        return entry.getValue().stream()
                .map(c -> this.toCreation(topic, c));
    }

    default Map<String, Integer> toTopicCount(List<Question> questions) {
        return questions.stream()
                .map(this::toDetails)
                .flatMap(d -> d.topics().stream())
                .collect(Collectors.toMap(
                        topic -> topic,
                        topic -> 1,
                        Integer::sum
                ));
    }
}
