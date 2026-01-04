package com.evaitcs.content.quizzer.domain.dto.quiz;

import com.evaitcs.content.quizzer.domain.dto.question.QuestionDetails;

public record QuizQuestionDetails(
        int position,
        QuestionDetails question
) {
}
