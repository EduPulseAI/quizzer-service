package com.evaitcs.content.quizzer.exception;


import xyz.catuns.spring.base.exception.controller.BadRequestException;

public class QuestionOptionNotFoundException extends BadRequestException {
    public QuestionOptionNotFoundException(Long optionId) {
        super("option not found " + optionId);
    }
}
