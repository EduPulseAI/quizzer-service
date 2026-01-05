package com.evaitcs.content.quizzer.domain.dto.question;

import java.util.List;

public record CreateQuestionBatchRequest(
        List<QuestionBatch> batches
) {
}
