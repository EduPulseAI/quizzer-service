package com.evaitcs.content.quizzer.exception;

import xyz.catuns.spring.base.exception.NotFoundException;

public class QuizNotFoundException extends NotFoundException {
  public QuizNotFoundException(Long id) {
    super("Quiz not found with id %s".formatted(id));
  }
}
