package com.masterforge.repository;

import com.masterforge.entity.QuizAttempt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    boolean existsByQuizId(Long quizId);

    Page<QuizAttempt> findAllByUserIdAndQuizIdOrderBySubmittedAtDescIdDesc(
            Long userId, Long quizId, Pageable pageable);
}
