package com.evaitcs.content.quizzer.domain.mapper;

import com.evaitcs.content.quizzer.domain.dto.question.*;
import com.evaitcs.content.quizzer.domain.dto.topic.TopicCount;
import com.evaitcs.content.quizzer.domain.entity.Question;
import com.evaitcs.content.quizzer.domain.entity.QuestionOption;
import org.mapstruct.*;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;
import static org.mapstruct.MappingConstants.ComponentModel.SPRING;
import static org.mapstruct.ReportingPolicy.IGNORE;

@Mapper(
        uses = TopicMapper.class,
        componentModel = SPRING,
        injectionStrategy = CONSTRUCTOR,
        unmappedTargetPolicy = IGNORE)
public interface QuestionMapper {

    @Mapping(target = "answerId", source = "answer.id")
    @Mapping(target = "topics", source = "topics", qualifiedByName = "toTitleList")
    QuestionDetails toDetails(Question entity);


    default List<CreateQuestionRequest> toCreateQuestionList(QuestionBatch batch) {
        return batch.questions().stream()
                .map(r -> new CreateQuestionRequest(batch.topic(), r))
                .toList();
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "topics", ignore = true)
    @Mapping(target = "answer", ignore = true)
    Question toEntity(QuestionRequest request);

    @AfterMapping
    default void setAnswer(@MappingTarget Question target, QuestionRequest source) {
        Optional<QuestionOptionRequest> answerOptional = source.options().stream()
                .filter(QuestionOptionRequest::correct)
                .findFirst();
        if (answerOptional.isPresent()) {
            String answer = answerOptional.get().value();
            target.setAnswer(answer);
        }

    }

    QuestionOption toOptionEntity(QuestionOptionRequest request);

    default List<TopicCount> toTopicCount(List<QuestionDetails> questions) {
        return questions.stream()
                .flatMap(q -> q.topics().stream())
                .collect(Collectors.groupingBy(
                        Function.identity(),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .map(entry -> new TopicCount(entry.getKey(), entry.getValue()))
                .toList();
    }
}
