package com.evaitcs.content.quizzer.repository;

import com.evaitcs.content.quizzer.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import javax.swing.text.html.Option;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

}
