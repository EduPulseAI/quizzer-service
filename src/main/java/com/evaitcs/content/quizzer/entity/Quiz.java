package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "quizzes")
public class Quiz {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;


}
