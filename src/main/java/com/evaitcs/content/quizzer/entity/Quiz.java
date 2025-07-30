package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;
import lombok.Data;

import static jakarta.persistence.CascadeType.*;

@Data
@Entity
@Table(name = "quizzes")
public class Quiz {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(cascade = {PERSIST, DETACH, REFRESH, MERGE})
  @JoinColumn(name = "topic_id")
  private Topic topic;

  public Quiz(Topic topic) {
    this.topic = topic;
  }

  public Quiz() {
  }
}
