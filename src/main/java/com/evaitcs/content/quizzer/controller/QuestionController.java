package com.evaitcs.content.quizzer.controller;

import com.evaitcs.content.quizzer.domain.dto.question.BatchQuestionCreation;
import com.evaitcs.content.quizzer.domain.dto.question.QuestionCreation;
import com.evaitcs.content.quizzer.domain.dto.question.QuestionDetails;
import com.evaitcs.content.quizzer.domain.dto.question.QuestionEdit;
import com.evaitcs.content.quizzer.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

  private final QuestionService questionService;

  public QuestionController(QuestionService questionService) {
      this.questionService = questionService;
  }


  @GetMapping("/page")
  @Operation(
          summary = "Get All Questions",
          description = "REST API to fetch questions")
  @ApiResponse(
          responseCode = "200",
          description = "HTTP Status OK")
  public ResponseEntity<Page<QuestionDetails>> getAllQuestions(
          @RequestParam(defaultValue = "0") int page,
          @RequestParam(defaultValue = "20") int size,
          @RequestParam(required = false) String topic
  ){
      PageRequest pageRequest = PageRequest.of(page, size);
      Page<QuestionDetails> questions = questionService.getAllQuestions(pageRequest);
      return ResponseEntity.status(HttpStatus.OK).body(questions);
  }

  @GetMapping("")
  @Operation(
          summary = "Get All Questions",
          description = "REST API to fetch questions")
  @ApiResponse(
          responseCode = "200",
          description = "HTTP Status OK")
  public ResponseEntity<List<QuestionDetails>> getAllQuestions() {
      List<QuestionDetails> questions = questionService.getAll();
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
          @Valid @RequestBody QuestionCreation questionCreation
  ){
      QuestionDetails question = questionService.create(questionCreation);
      return ResponseEntity.status(HttpStatus.CREATED).body(question);
  }

  @PostMapping("/batch")
  @Operation(
          summary = "Create batch Question",
          description = "REST API to create a question")
  @ApiResponse(
          responseCode = "201",
          description = "HTTP Status CREATED")
  public ResponseEntity<Map<String, Integer>> createQuestion(
          @RequestBody Map<String ,List<BatchQuestionCreation>> questionCreation
  ) {
      Map<String, Integer> question = questionService.createQuestionBatch(questionCreation);
      return ResponseEntity.status(HttpStatus.CREATED).body(question);
  }

  @PostMapping("/batch/{topic}")
  @Operation(
          summary = "Create batch Question",
          description = "REST API to create a question")
  @ApiResponse(
          responseCode = "201",
          description = "HTTP Status CREATED")
  public ResponseEntity<Map<String, Integer>> createQuestion(
          @PathVariable("topic") String topic,
          @Valid @RequestBody List<BatchQuestionCreation> questionCreationList
  ){
      Map<String ,List<BatchQuestionCreation>> batch = Map.of(topic, questionCreationList);
      Map<String, Integer> question = questionService.createQuestionBatch(batch);
      return ResponseEntity.status(HttpStatus.CREATED).body(question);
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
          @RequestBody QuestionEdit questionEdit
  ){
      QuestionDetails editedQuestion = questionService.edit(questionId, questionEdit);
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
          @PathVariable() Long questionId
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
}
