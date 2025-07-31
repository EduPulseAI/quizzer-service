package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import static jakarta.persistence.CascadeType.*;

@Data
@Entity
@Table(name = "topics")
public class Topic {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "title", nullable = false, unique = true)
  private String title;

  @ManyToMany(mappedBy = "topics")
  private final Set<Question> questions = new HashSet<>();

  public Topic(String title) {
    this.title = title;
  }

  public Topic() {
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Topic topic = (Topic) o;
    return Objects.equals(id, topic.id) && Objects.equals(title, topic.title);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, title);
  }

  @Override
  public String toString() {
    return "Topic{" +
      "id=" + id +
      ", title='" + title + '\'' +
      '}';
  }
}
