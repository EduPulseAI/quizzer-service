package com.evaitcs.content.quizzer.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;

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
}
