package com.evaitcs.content.quizzer.domain.dto.question;

import java.util.List;

public record QuestionRequest(
        String question,
        List<QuestionOptionRequest> options
) {
}
