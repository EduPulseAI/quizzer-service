package com.evaitcs.content.quizzer.domain.specification;

import com.evaitcs.content.quizzer.domain.entity.Question;
import com.evaitcs.content.quizzer.domain.entity.Topic;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

public class QuestionSpecification {

  public static Specification<Question> hasTopicTitle(String title) {
    return (Root<Question> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
      Join<Question, Topic> topics = root.join("topics");
      return cb.equal(cb.lower(topics.get("title")), title.toLowerCase());
    };
  }
}
