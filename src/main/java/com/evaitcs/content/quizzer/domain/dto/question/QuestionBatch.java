package com.evaitcs.content.quizzer.domain.dto.question;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record QuestionBatch(
        @NotEmpty
        String topic,
        @Size(min = 1)
        List<QuestionRequest> questions
) {
}
