package com.evaitcs.content.quizzer.domain.mapper;

import com.evaitcs.content.quizzer.domain.dto.question.QuestionRequest;
import com.evaitcs.content.quizzer.domain.entity.Question;
import com.evaitcs.content.quizzer.mapper.AbstractMapperTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

class QuestionMapperTest extends AbstractMapperTest<QuestionMapper> {


    @Nested
    @DisplayName("to entity tests")
    class ToEntityTests {

        @Test
        @DisplayName("should map correctly")
        void shouldMapCorrectly() {
            QuestionRequest request = new QuestionRequest(
                "",
                    Collections.emptyList()
            );

            Question entity = mapper.toEntity(request);
            assertThat(entity).isNotNull();
        }
    }
}