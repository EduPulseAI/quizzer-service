package com.evaitcs.content.quizzer.exception;

import xyz.catuns.spring.base.exception.NotFoundException;

public class TopicNotFoundException extends NotFoundException {
  public TopicNotFoundException(String title) {
    super("no topic with title " + title);
  }
}
