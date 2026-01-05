package com.evaitcs.content.quizzer.domain.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;

import java.util.*;

import static jakarta.persistence.CascadeType.*;

@Data
@Entity
@Table(name = "questions")
public class Question {

  @Id
  @Setter(value = AccessLevel.NONE)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "question", nullable = false, columnDefinition = "TEXT")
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

  public void setOptions(List<QuestionOption> options) {
    this.options.clear();
    options.forEach(this::addOption);
  }

  public void addOption(String value) {
    addOption(new QuestionOption(value));
  }

  public void addOption(QuestionOption option) {
    option.setQuestion(this);
    this.options.add(option);
  }

  public void addTopic(Topic... topics) {
    this.topics.addAll(List.of(topics));
  }

  public void setAnswer(String answerValue) {

    Optional<QuestionOption> first = this.options.stream()
      .filter(o -> o.getValue().equals(answerValue))
      .findFirst();

    if (first.isEmpty()) {
        QuestionOption option = new QuestionOption(answerValue);
        this.addOption(option);
        this.answer = option;
        return;
    }

    first.ifPresent(option -> {
      this.answer = option;
    });
  }

  public void removeOption(QuestionOption option) {
    this.options.remove(option);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Question question1 = (Question) o;
    return Objects.equals(id, question1.id)
            && Objects.equals(question, question1.question)
            && Objects.equals(options, question1.options)
            && Objects.equals(answer, question1.answer);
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
