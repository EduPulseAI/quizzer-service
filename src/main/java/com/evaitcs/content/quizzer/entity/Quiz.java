package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "quizzes")
public class Quiz {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne
  private Topic topic;

  public Quiz(Topic topic) {
    this.topic = topic;
  }

  public Quiz() {
  }
}
