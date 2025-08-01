package com.evaitcs.content.quizzer.exception;

import xyz.catuns.spring.base.exception.controller.BadRequestException;

public class QuizResponseExistsException extends BadRequestException {
    public QuizResponseExistsException(Long questionId) {
        super("response exists for question " + questionId);
    }
}
