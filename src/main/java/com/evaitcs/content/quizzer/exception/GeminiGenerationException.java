package com.evaitcs.content.quizzer.exception;

public class GeminiGenerationException extends RuntimeException {
    public GeminiGenerationException(String message) {
        super(message);
    }

    public GeminiGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
