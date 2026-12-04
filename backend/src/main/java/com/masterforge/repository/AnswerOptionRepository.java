package com.masterforge.repository;

import com.masterforge.entity.AnswerOption;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {
    List<AnswerOption> findAllByQuestionIdOrderByPositionAsc(Long questionId);
}
