package com.evaitcs.content.quizzer.controller;

import com.evaitcs.content.quizzer.domain.dto.quiz.*;
import com.evaitcs.content.quizzer.service.QuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

  private final QuizService quizService;

  public QuizController(QuizService quizService) {
      this.quizService = quizService;
  }

  @GetMapping("")
  @Operation(
          summary = "Get All Quizzes",
          description = "REST API to fetch quizzes")
  @ApiResponse(
          responseCode = "200",
          description = "HTTP Status OK")
  public ResponseEntity<Page<QuizDetails>> getAllQuizzes(
          @RequestParam(defaultValue = "0") int page,
          @RequestParam(defaultValue = "20") int size
  ){
      PageRequest pageRequest = PageRequest.of(page, size);
      Page<QuizDetails> quizs = quizService.getAllQuizzes(pageRequest);
      return ResponseEntity.status(HttpStatus.OK).body(quizs);
  }

  @PostMapping("")
  @Operation(
          summary = "Create Quiz",
          description = "REST API to create a quiz")
  @ApiResponse(
          responseCode = "201",
          description = "HTTP Status CREATED")
  public ResponseEntity<QuizDetails> createQuiz(
          @Valid @RequestBody QuizCreation quizCreation
  ) {
      QuizDetails quiz = quizService.createQuiz(quizCreation);
      return ResponseEntity.status(HttpStatus.CREATED).body(quiz);
  }

  @GetMapping("/{quizId}")
  @Operation(
          summary = "Get Quiz",
          description = "REST API to get Quiz")
  @ApiResponse(
          responseCode = "200",
          description = "HTTP Status OK")
  public ResponseEntity<QuizDetails> getQuiz(
          @PathVariable("quizId") Long id
  ) {
      QuizDetails quiz = quizService.getQuiz(id);
      return ResponseEntity.status(HttpStatus.OK).body(quiz);
  }

  @PostMapping("/{id}")
  @Operation(
          summary = "Add choice for Quiz",
          description = "REST API to create a quiz")
  @ApiResponse(
          responseCode = "201",
          description = "HTTP Status CREATED")
  public ResponseEntity<QuizResponseDetails> addQuestionChoice(
          @PathVariable("id") Long quizId,
          @Valid @RequestBody QuizChoiceCreation choiceCreation
  ){
      QuizResponseDetails quiz = quizService.addQuestionChoice(quizId,choiceCreation);
      return ResponseEntity.status(HttpStatus.CREATED).body(quiz);
  }

  @PutMapping("/{quizId}")
  @Operation(
          summary = "Edit Quiz",
          description = "REST API to edit existing quiz")
  @ApiResponse(
          responseCode = "200",
          description = "HTTP Status OK")
  public ResponseEntity<QuizDetails> editQuiz(
          @PathVariable("quizId") Long quizId,
          @RequestBody QuizEdit quizEdit
  ){
      QuizDetails editedQuiz = quizService.edit(quizId, quizEdit);
      return ResponseEntity.status(HttpStatus.OK).body(editedQuiz);
  }

  @DeleteMapping("/{quizId}")
  @Operation(
          summary = "Disable Quiz",
          description = "REST API to disable a quiz")
  @ApiResponse(
          responseCode = "204",
          description = "HTTP Status NO CONTENT")
  public ResponseEntity<Void> disableQuiz(
          @PathVariable("quizId") Long quizId
  ){
      quizService.delete(quizId);
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }
}
