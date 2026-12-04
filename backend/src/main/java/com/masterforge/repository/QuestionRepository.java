package com.masterforge.repository;

import com.masterforge.entity.Question;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findAllByQuizIdOrderByPositionAsc(Long quizId);
}
