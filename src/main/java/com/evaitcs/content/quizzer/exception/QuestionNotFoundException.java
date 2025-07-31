package com.evaitcs.content.quizzer.exception;

import xyz.catuns.spring.base.exception.NotFoundException;

public class QuestionNotFoundException extends NotFoundException {
  public QuestionNotFoundException(long id) {
    super("no question with id %d".formatted(id));
  }
}
