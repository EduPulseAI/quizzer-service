package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;
import lombok.Data;

import static jakarta.persistence.CascadeType.*;

@Data
@Entity
@Table(name = "question_options")
public class QuestionOption {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "value", nullable = false)
  private String value;

  @ManyToOne(cascade = {PERSIST, DETACH, REFRESH, MERGE})
  @JoinColumn(name = "question_id")
  private Question question;
}
