package com.evaitcs.content.quizzer.exception;

import xyz.catuns.spring.base.exception.controller.BadRequestException;

public class QuizNotFoundException extends BadRequestException {
  public QuizNotFoundException(Long id) {
    super("Quiz not found with id %s".formatted(id));
  }
}
