package com.evaitcs.content.quizzer.repository;

import com.evaitcs.content.quizzer.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TopicRepository extends JpaRepository<Topic, Long> {
  Optional<Topic> findByTitle(String title);

  void deleteByTitle(String title);
}
