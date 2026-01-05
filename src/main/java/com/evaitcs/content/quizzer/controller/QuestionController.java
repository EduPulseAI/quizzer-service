package com.evaitcs.content.quizzer.controller;

import com.evaitcs.content.quizzer.domain.dto.GenerateQuestionsRequest;
import com.evaitcs.content.quizzer.domain.dto.GenerateQuestionsResponse;
import com.evaitcs.content.quizzer.domain.dto.question.*;
import com.evaitcs.content.quizzer.service.GeminiQuestionGenerationService;
import com.evaitcs.content.quizzer.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@Tag(name = "Questions")
public class QuestionController {

  private final QuestionService questionService;
  private final GeminiQuestionGenerationService questionGenerationService;

  public QuestionController(QuestionService questionService, GeminiQuestionGenerationService questionGenerationService) {
      this.questionService = questionService;
      this.questionGenerationService = questionGenerationService;
  }


  @GetMapping("")
  @Operation(
          summary = "Get All Questions",
          description = "REST API to fetch questions")
  @ApiResponse(
          responseCode = "200",
          description = "HTTP Status OK")
  public ResponseEntity<Page<QuestionDetails>> getAllQuestions(
          @PageableDefault Pageable pageable,
          @RequestParam(required = false) String topic
  ){
      Page<QuestionDetails> questions = questionService.getAllQuestions(pageable);
      return ResponseEntity.status(HttpStatus.OK).body(questions);
  }

  @PostMapping("")
  @Operation(
          summary = "Create Question",
          description = "REST API to create a question")
  @ApiResponse(
          responseCode = "201",
          description = "HTTP Status CREATED")
  public ResponseEntity<QuestionDetails> createQuestion(
          @Valid @RequestBody CreateQuestionRequest request
  ) {
      QuestionDetails question = questionService.createQuestion(request);
      return ResponseEntity.status(HttpStatus.CREATED).body(question);
  }

  @PostMapping("/batch/{topic}")
  @Operation(
          summary = "Create batch Question",
          description = "REST API to create a question")
  @ApiResponse(
          responseCode = "201",
          description = "HTTP Status CREATED")
  public ResponseEntity<CreateQuestionBatchResponse> createQuestionBatchForTopic(
          @PathVariable("topic") String topic,
          @Valid @RequestBody List<QuestionRequest> questions
  ){
      QuestionBatch request = new QuestionBatch(topic, questions);
      CreateQuestionBatchResponse response = questionService.createQuestionBatch(request);
      return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @PutMapping("/{questionId}")
  @Operation(
          summary = "Edit Question",
          description = "REST API to edit existing question")
  @ApiResponse(
          responseCode = "200",
          description = "HTTP Status OK")
  public ResponseEntity<QuestionDetails> editQuestion(
          @PathVariable("questionId") Long questionId,
          @Valid @RequestBody EditQuestionRequest editQuestionRequest
  ){
      QuestionDetails editedQuestion = questionService.edit(questionId, editQuestionRequest);
      return ResponseEntity.status(HttpStatus.OK).body(editedQuestion);
  }

  @GetMapping(value = "/{questionId}")
  @Operation(
          summary = "Get Question Details",
          description = "REST API Get to QuestionDetails")
  @ApiResponse(
          responseCode = "200",
          description = "HTTP Status OK")
  public ResponseEntity<QuestionDetails> getQuestionDetails(
          @PathVariable Long questionId
  ){

      QuestionDetails response = questionService.getQuestionDetails(questionId);
      return ResponseEntity.status(HttpStatus.OK).body(response);
  }

  @DeleteMapping("/{questionId}")
  @Operation(
          summary = "Disable Question",
          description = "REST API to disable a question")
  @ApiResponse(
          responseCode = "204",
          description = "HTTP Status NO CONTENT")
  public ResponseEntity<Void> disableQuestion(
          @PathVariable("questionId") Long questionId
  ){
      questionService.delete(questionId);
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }

  @PostMapping(value = "/generate")
  @Operation(
          summary = "Generate Questions",
          description = "REST API Post to GenerateQuestions")
  @ApiResponse(
          responseCode = "201",
          description = "HTTP Status CREATED")
  public ResponseEntity<GenerateQuestionsResponse> generateQuestions(
          @Valid @RequestBody GenerateQuestionsRequest request
  ){
      GenerateQuestionsResponse response = questionGenerationService.generateQuestions(request);
      return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }
}
