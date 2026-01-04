package com.evaitcs.content.quizzer.domain.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import static jakarta.persistence.CascadeType.*;

@Setter
@Getter
@Entity
@Table(name = "quiz_questions")
public class QuestionPosition {

  @Id
  @Setter(value = AccessLevel.NONE)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "question_id")
  private Question question;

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

  @Override
  public String toString() {

    return "QuestionPosition{" +
      "id=" + id +
      ", position=" + position +
      ", question=" +  (question != null ? question.getId() : null) +
      '}';
  }
}
