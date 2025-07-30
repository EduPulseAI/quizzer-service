package com.evaitcs.content.quizzer.repository;

import com.evaitcs.content.quizzer.dto.topic.TopicDetails;
import com.evaitcs.content.quizzer.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TopicRepository extends JpaRepository<Topic, Long> {
  Optional<Topic> findByTitle(String title);

  void deleteByTitle(String title);

  @Query("SELECT t FROM Topic t JOIN FETCH t.questions")
  List<Topic> findAllJoinQuestions();

  @Query("SELECT new com.evaitcs.content.quizzer.dto.topic.TopicDetails(t.title, COUNT(q)) " +
    "FROM Topic t LEFT JOIN t.questions q GROUP BY t.title")
  List<TopicDetails> findQuestionsCountPerTopic();

  @Query("SELECT q.id FROM Topic t JOIN t.questions q " +
    "WHERE t.title = :title")
  List<Long> findQuestionIdsByTitle(@Param("title") String topicTitle);
}
