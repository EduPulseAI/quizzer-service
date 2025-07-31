package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import static jakarta.persistence.CascadeType.*;

@Getter
@Entity
@Table(name = "quiz_questions")
public class QuestionPosition {

  @Id
  @Setter(value = AccessLevel.NONE)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Setter
  @OneToOne
  private Question question;

  @Setter
  @Column(name = "position", nullable = false)
  private Integer position;

  @ManyToOne(cascade = {PERSIST, DETACH, REFRESH, MERGE})
  @JoinColumn(name = "quiz_id")
  private Quiz quiz;

  public QuestionPosition(Question question, Integer position) {
    this.question = question;
    this.position = position;
  }

  public QuestionPosition() {
  }


}
