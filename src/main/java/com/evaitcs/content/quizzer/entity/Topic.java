package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.CascadeType.*;

@Data
@Entity
@Table(name = "topics")
public class Topic {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "title", nullable = false, unique = true)
  private String title;

  @ManyToMany(cascade = {PERSIST, DETACH, REFRESH, MERGE})
  @JoinTable(name = "topic_questions",
          joinColumns = @JoinColumn(name = "topic_id"),
          inverseJoinColumns = @JoinColumn(name = "question_id")
  )
  private final List<Question> questions = new ArrayList<>();

  public Topic(String title) {
    this.title = title;
  }

  public Topic() {
  }
}
