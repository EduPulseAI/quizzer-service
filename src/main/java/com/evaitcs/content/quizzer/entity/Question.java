package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "questions")
public class Question {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "question", nullable = false)
  private String question;

  @OneToMany(mappedBy = "question", cascade = {CascadeType.ALL})
  private final Set<QuestionOption> questionOptions = new HashSet<>();


}
