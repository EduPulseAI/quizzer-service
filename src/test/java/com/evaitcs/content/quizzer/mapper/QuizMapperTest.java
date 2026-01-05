package com.evaitcs.content.quizzer.mapper;

import com.evaitcs.content.quizzer.domain.dto.quiz.QuizDetails;
import com.evaitcs.content.quizzer.domain.dto.quiz.QuizQuestionDetails;
import com.evaitcs.content.quizzer.domain.entity.Question;
import com.evaitcs.content.quizzer.domain.entity.QuestionPosition;
import com.evaitcs.content.quizzer.domain.entity.Quiz;
import com.evaitcs.content.quizzer.domain.mapper.QuizMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class QuizMapperTest extends AbstractMapperTest<QuizMapper> {

  private static final Logger log = LoggerFactory.getLogger(QuizMapperTest.class);

  private Quiz quiz;

  @BeforeEach
  void setUp() {

  }

  @AfterEach
  void tearDown() {
  }

  @Test
  @DisplayName("should map to position")
  void toPositionQuestionList() {
      /* GIVEN - question list */
      List<Question> sampleQuestions = getSampleQuestions();

      /* WHEN - to position */
    List<QuestionPosition> position = mapper.toPosition(sampleQuestions);

    /* THEN -  */
      assertThat(position.size())
        .isEqualTo(sampleQuestions.size());

      log.info(position.toString());

  }

  @Test
  @DisplayName("should map to details")
  void toDetailsQuiz() {
    /* GIVEN - quiz */
    Quiz q = getSampleQuiz();
    q.setId(1L);
    q.setTopic("topic1");

    /* WHEN - to details */
    QuizDetails details = mapper.toDetails(q);

    /* THEN -  */
    assertThat(details).isNotNull();
    assertThat(details.topic()).isEqualTo("topic1");

    List<QuizQuestionDetails> questions = details.questions();

    assertThat(questions.size()).isEqualTo(10);

    log.info(details.toString());

  }

  private static Quiz getSampleQuiz() {
    List<Question> sampleQuestions = getSampleQuestions();
    List<QuestionPosition> p = new ArrayList<>(sampleQuestions.size());


    for (int i = 0; i < sampleQuestions.size(); i++) {
      p.add(new QuestionPosition(sampleQuestions.get(i), i));
    }

    return new Quiz(p);
  }

  private static List<Question> getSampleQuestions() {
    Question q1 = new Question();
    q1.setQuestion("What is the capital of France?");
//    q1.setOptions(List.of("Paris", "London", "Berlin"));
    q1.setAnswer("Paris");

    Question q2 = new Question();
    q2.setQuestion("Which planet is known as the Red Planet?");
//    q2.setOptions(List.of("Earth", "Mars", "Jupiter"));
    q2.setAnswer("Mars");

    Question q3 = new Question();
    q3.setQuestion("What is 2 + 2?");
//    q3.setOptions(List.of("3", "4", "5"));
    q3.setAnswer("4");

    Question q4 = new Question();
    q4.setQuestion("Which element has the chemical symbol 'O'?");
//    q4.setOptions(List.of("Gold", "Oxygen", "Iron"));
    q4.setAnswer("Oxygen");

    Question q5 = new Question();
    q5.setQuestion("What is the largest ocean on Earth?");
//    q5.setOptions(List.of("Atlantic", "Indian", "Pacific"));
    q5.setAnswer("Pacific");

    Question q6 = new Question();
    q6.setQuestion("Who wrote 'Hamlet'?");
//    q6.setOptions(List.of("Charles Dickens", "William Shakespeare", "Jane Austen"));
    q6.setAnswer("William Shakespeare");

    Question q7 = new Question();
    q7.setQuestion("Capital city of Germany?");
//    q7.setOptions(List.of("Berlin", "Munich", "Hamburg"));
    q7.setAnswer("Berlin");

    Question q8 = new Question();
    q8.setQuestion("Which planet has the most moons?");
//    q8.setOptions(List.of("Saturn", "Mars", "Jupiter"));
    q8.setAnswer("Saturn");

    Question q9 = new Question();
    q9.setQuestion("What is 3 x 3?");
//    q9.setOptions(List.of("6", "9", "12"));
    q9.setAnswer("9");

    Question q10 = new Question();
    q10.setQuestion("What chemical element does 'Au' stand for?");
//    q10.setOptions(List.of("Silver", "Gold", "Copper"));
    q10.setAnswer("Gold");

    // Optionally, assign topics if relevant — assuming a Topic class with constructor Topic(String)
    // Example:
    // Topic geography = new Topic("Geography");
    // q1.addTopic(geography);
    // q5.addTopic(geography);
    // q7.addTopic(geography);

    return List.of(q1, q2, q3, q4, q5, q6, q7, q8, q9, q10);
  }
}
