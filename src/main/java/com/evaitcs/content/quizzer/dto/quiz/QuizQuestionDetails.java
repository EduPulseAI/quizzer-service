package com.evaitcs.content.quizzer.dto.quiz;

import com.evaitcs.content.quizzer.dto.question.QuestionDetails;

public record QuizQuestionDetails(
        int position,
        QuestionDetails question
) {
}
