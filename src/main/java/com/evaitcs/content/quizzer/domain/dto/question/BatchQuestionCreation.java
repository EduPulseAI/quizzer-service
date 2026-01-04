package com.evaitcs.content.quizzer.domain.dto.question;

import java.util.List;

public record BatchQuestionCreation (
        String question,
        List<String> options,
        int correct
) {
}
