package com.evaitcs.content.quizzer.controller;

import com.evaitcs.content.quizzer.dto.topic.TopicCreation;
import com.evaitcs.content.quizzer.dto.topic.TopicDetails;
import com.evaitcs.content.quizzer.dto.topic.TopicEdit;
import com.evaitcs.content.quizzer.service.TopicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import xyz.catuns.spring.base.dto.PageList;

@RestController
@RequestMapping("/api/topics")
public class TopicController {

  private final TopicService topicService;

  public TopicController(TopicService topicService) {
      this.topicService = topicService;
  }
  @GetMapping("")
  @Operation(
          summary = "Get All Topics",
          description = "REST API to fetch topics")
  @ApiResponse(
          responseCode = "200",
          description = "HTTP Status OK")
  public ResponseEntity<PageList<TopicDetails>> getAllTopics(
          @RequestParam(defaultValue = "0") int page,
          @RequestParam(defaultValue = "20") int size
  ){
      PageRequest pageRequest = PageRequest.of(page, size);
      PageList<TopicDetails> topics = topicService.getAllTopics(pageRequest);
      return ResponseEntity.status(HttpStatus.OK).body(topics);
  }

  @PostMapping("")
  @Operation(
          summary = "Create Topic",
          description = "REST API to create a topic")
  @ApiResponse(
          responseCode = "201",
          description = "HTTP Status CREATED")
  public ResponseEntity<TopicDetails> createTopic(
          @Valid @RequestBody TopicCreation topicCreation
  ){
      TopicDetails topic = topicService.createTopic(topicCreation);
      return ResponseEntity.status(HttpStatus.CREATED).body(topic);
  }

  @PutMapping("/{topic}")
  @Operation(
          summary = "Edit Topic",
          description = "REST API to edit existing topic")
  @ApiResponse(
          responseCode = "200",
          description = "HTTP Status OK")
  public ResponseEntity<TopicDetails> editTopic(
          @PathVariable("topic") String title,
          @RequestBody TopicEdit topicEdit
  ) {
      TopicDetails editedTopic = topicService.editTopic(title, topicEdit);
      return ResponseEntity.status(HttpStatus.OK).body(editedTopic);
  }

  @DeleteMapping("/{topic}")
  @Operation(
          summary = "Disable Topic",
          description = "REST API to disable a topic")
  @ApiResponse(
          responseCode = "204",
          description = "HTTP Status NO CONTENT")
  public ResponseEntity<Void> disableTopic(
          @PathVariable("topic") String title
  ){
      topicService.disableTopic(title);
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }
}
