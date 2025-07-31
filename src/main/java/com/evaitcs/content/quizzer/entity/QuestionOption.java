package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Objects;

@Data
@Entity
@Table(name = "question_options")
public class QuestionOption {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "value", nullable = false)
  private String value;

  @ManyToOne
  @JoinColumn(name = "question_id")
  private Question question;

  public QuestionOption(String value) {
    this.value = value;
  }

  public QuestionOption() {
  }

  public boolean isCorrect() {
    return question.getAnswer().equals(this);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    QuestionOption that = (QuestionOption) o;
    return Objects.equals(value, that.value) && Objects.equals(question, that.question);
  }

  @Override
  public int hashCode() {
    return Objects.hash(value, question);
  }

  @Override
  public String toString() {
    return "QuestionOption{'" + value + '\'' + '}';
  }
}
