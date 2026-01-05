package com.evaitcs.content.quizzer.domain.dto.question;

public record QuestionOptionRequest(
        boolean correct,
        String value
) {}
