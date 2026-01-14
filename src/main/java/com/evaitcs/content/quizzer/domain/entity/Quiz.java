package com.evaitcs.content.quizzer.domain.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    @OneToMany(mappedBy = "quiz", cascade = ALL)
    private final List<QuestionPosition> questions = new ArrayList<>();

    @OneToMany(mappedBy = "quiz", cascade = ALL)
    private final List<QuizResponse> responses = new ArrayList<>();

    public Quiz(List<QuestionPosition> questions) {
        this.setQuestions(questions);
    }

    public void setQuestions(List<QuestionPosition> questions) {
        this.questions.clear();
        questions.forEach(q -> {
            q.setQuiz(this);
            this.questions.add(q);
        });
    }

    public void addResponse(QuizResponse response) {
        response.setQuiz(this);
        this.responses.add(response);
    }

    public Quiz() {
        this(new ArrayList<>());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Quiz quiz = (Quiz) o;
        return Objects.equals(id, quiz.id) && Objects.equals(topic, quiz.topic);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, topic);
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
