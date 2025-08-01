package com.evaitcs.content.quizzer.exception;

import xyz.catuns.spring.base.exception.controller.BadRequestException;

public class QuestionNotFoundException extends BadRequestException {
  public QuestionNotFoundException(long id) {
    super("no question with id %d".formatted(id));
  }
}
