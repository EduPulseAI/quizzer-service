package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.List;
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

  @OneToMany(mappedBy = "question", fetch = FetchType.EAGER,
    cascade = CascadeType.ALL, orphanRemoval = true)
  private final Set<QuestionOption> options = new HashSet<>();

  @OneToOne(cascade = {CascadeType.ALL})
  private QuestionOption answer;

  @ManyToMany(cascade = {PERSIST, DETACH, REFRESH, MERGE})
  @JoinTable(name = "question_topics",
          joinColumns = @JoinColumn(name = "question_id"),
          inverseJoinColumns = @JoinColumn(name = "topic_id"))
  private final Set<Topic> topics = new HashSet<>();


  public void addOptions(List<String> options) {
    options.stream()
      .map(QuestionOption::new)
      .forEach(this.options::add);
  }

  public void addTopic(Topic... topics) {
    this.topics.addAll(List.of(topics));
  }

  public void setAnswer(String answer) {

    QuestionOption option = new QuestionOption(answer);
    if (this.answer != null) {
      this.options.remove(this.answer);
    }
    this.answer = option;
    this.options.add(option);
  }

  @Override
  public String toString() {
    return "Question{" +
      "answer=" + answer +
      ", id=" + id +
      ", question='" + question + '\'' +
      ", options=" + options.size() +
      ", topics=" + topics.size() +
      '}';
  }

}
