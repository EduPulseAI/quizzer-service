package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static jakarta.persistence.CascadeType.*;

@Data
@Entity
@Table(name = "questions")
public class Question {

  @Id
  @Setter(value = AccessLevel.NONE)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "question", nullable = false)
  private String question;

  @OneToMany(mappedBy = "question", fetch = FetchType.EAGER, cascade = ALL, orphanRemoval = true)
  private final Set<QuestionOption> options = new HashSet<>();

  @OneToOne(cascade = CascadeType.ALL)
  private QuestionOption answer;

  @ManyToMany(cascade = {PERSIST, DETACH, REFRESH, MERGE})
  @JoinTable(name = "question_topics",
          joinColumns = @JoinColumn(name = "question_id"),
          inverseJoinColumns = @JoinColumn(name = "topic_id"))
  private final Set<Topic> topics = new HashSet<>();


  public void setOptions(List<String> options) {
    this.options.clear();
    options.forEach(this::addOption);
  }

  public void addOption(String value) {
    QuestionOption o = new QuestionOption(value);
    o.setQuestion(this);
    addOption(o);
  }

  public void addOption(QuestionOption option) {
    option.setQuestion(this);
    this.options.add(option);
  }

  public void addTopic(Topic... topics) {
    this.topics.addAll(List.of(topics));
  }

  public void setAnswer(String answer) {
    if (this.answer != null) {
      this.options.remove(this.answer);
    }

    QuestionOption option = new QuestionOption(answer);
    this.answer = option;
    addOption(option);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Question question1 = (Question) o;
    return Objects.equals(id, question1.id) && Objects.equals(question, question1.question) && Objects.equals(options, question1.options) && Objects.equals(answer, question1.answer);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, question, options, answer);
  }

  @Override
  public String toString() {
    return "Question{" +
      "id=" + id +
      ", question='" + question + '\'' +
      ", options=" + options.size() +
      ", topics=" + topics.size() +
      '}';
  }

}
