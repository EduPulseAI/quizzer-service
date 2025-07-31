package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.CascadeType.*;

@Data
@Entity
@Table(name = "quizzes")
public class Quiz {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "topic", nullable = false)
  private String topic;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(name = "quiz_questions",
          joinColumns = @JoinColumn(name = "quiz_id"),
          inverseJoinColumns = @JoinColumn(name = "question_id"))
  private final List<Question> questions = new ArrayList<>();

  @OneToMany(mappedBy = "quiz", cascade = ALL)
  private final List<QuizResponse> responses = new ArrayList<>();

  public Quiz(List<Question> questions) {
    this.questions.addAll(0, questions);
  }

  public Quiz() {
    this(new ArrayList<>());
  }

  @Override
  public String toString() {
    return "Quiz{" +
      "id=" + id +
      ", topic='" + topic + '\'' +
      ", questions=" + questions.size() +
      ", responses=" + responses.size() +
      '}';
  }
}
