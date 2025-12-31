package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.dto.topic.TopicCreation;
import com.evaitcs.content.quizzer.dto.topic.TopicDetails;
import com.evaitcs.content.quizzer.dto.topic.TopicEdit;
import com.evaitcs.content.quizzer.entity.Topic;
import com.evaitcs.content.quizzer.exception.TopicNotFoundException;
import com.evaitcs.content.quizzer.mapper.TopicMapper;
import com.evaitcs.content.quizzer.repository.TopicRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TopicService {

  private final TopicMapper mapper;
  private final TopicRepository repository;

  public TopicService(TopicMapper mapper, TopicRepository repository) {
      this.mapper = mapper;
      this.repository = repository;
  }

  public Page<TopicDetails> getAllTopics() {
    List<TopicDetails> all = repository.findQuestionsCountPerTopic()
      .stream().filter(t -> t.questions() > 0L)
      .toList();
    return new PageImpl<>(all, Pageable.unpaged(), all.size());
  }

  public TopicDetails createTopic(@Valid TopicCreation topicCreation) {
    Topic topic = mapper.map(topicCreation);
    topic = repository.save(topic);
    return mapper.toDetails(topic);
  }

  public TopicDetails editTopic(String title, TopicEdit topicEdit) {
    Topic topic = repository.findByTitle(title).orElseThrow(
      () -> new TopicNotFoundException(title));
//    mapper.update(topic, topicEdit);
    topic = repository.save(topic);
    return mapper.toDetails(topic);
  }

  public void disableTopic(String title) {
    repository.deleteByTitle(title);
  }
}
