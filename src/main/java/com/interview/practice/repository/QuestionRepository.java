package com.interview.practice.repository;

import com.interview.practice.domain.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByTopicAndDifficultyLevel(String topic, int difficultyLevel);
    List<Question> findByParentQuestionId(Long parentQuestionId);
    List<Question> findByParentQuestionIdIsNull();
    List<Question> findAllByOrderByTopicAscDifficultyLevelAscIdAsc();
    Optional<Question> findByTopicAndContent(String topic, String content);
    List<Question> findByBestAnswerIsNull();
}
