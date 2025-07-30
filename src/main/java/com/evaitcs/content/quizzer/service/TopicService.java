package com.evaitcs.content.quizzer.service;

import com.evaitcs.content.quizzer.dto.topic.TopicCreation;
import com.evaitcs.content.quizzer.dto.topic.TopicDetails;
import com.evaitcs.content.quizzer.dto.topic.TopicEdit;
import com.evaitcs.content.quizzer.entity.Topic;
import com.evaitcs.content.quizzer.mapper.TopicMapper;
import com.evaitcs.content.quizzer.repository.TopicRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import xyz.catuns.spring.base.dto.PageList;

import java.util.Collection;
import java.util.List;

@Service
public class TopicService {

  private static final TopicMapper mapper = TopicMapper.INSTANCE;
  private final TopicRepository repository;

  public TopicService(TopicRepository repository) {
    this.repository = repository;
  }

  public PageList<TopicDetails> getAllTopics() {
    List<TopicDetails> all = repository.findQuestionsCountPerTopic()
      .stream().filter(t -> t.questions() > 0L)
      .toList();
    return PageList.map(all);
  }

  public TopicDetails createTopic(@Valid TopicCreation topicCreation) {
    Topic topic = mapper.map(topicCreation);
    topic = repository.save(topic);
    return mapper.toDetails(topic);
  }

  public TopicDetails editTopic(String title, TopicEdit topicEdit) {
    Topic topic = repository.findByTitle(title)
      .orElseThrow(() -> new EntityNotFoundException("no topic " + title));
    mapper.update(topic, topicEdit);
    topic = repository.save(topic);
    return mapper.toDetails(topic);
  }

  public void disableTopic(String title) {
    repository.deleteByTitle(title);
  }
}
