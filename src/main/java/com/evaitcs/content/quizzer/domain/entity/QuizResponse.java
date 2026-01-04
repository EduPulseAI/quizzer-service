package com.evaitcs.content.quizzer.domain.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;

import java.util.Objects;

import static jakarta.persistence.CascadeType.*;

@Data
@Entity
@Table(name = "quiz_responses")
public class QuizResponse {

    @Id
    @Setter(value = AccessLevel.NONE)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private QuestionOption choice;

    @ManyToOne(cascade = {PERSIST, DETACH, REFRESH, MERGE})
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    public QuizResponse(QuestionOption choice) {
        this.choice = choice;
    }

    public QuizResponse() {
    }

    @Override
    public String toString() {
        return "QuizResponse{" +
                "choice=" + choice +
                ", id=" + id +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QuizResponse that = (QuizResponse) o;
        return Objects.equals(id, that.id) && Objects.equals(choice, that.choice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, choice);
    }
}
