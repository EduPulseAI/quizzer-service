package com.evaitcs.content.quizzer.exception;


import xyz.catuns.spring.base.exception.controller.BadRequestException;

public class TopicNotFoundException extends BadRequestException {
  public TopicNotFoundException(String title) {
    super("no topic with title " + title);
  }
}
