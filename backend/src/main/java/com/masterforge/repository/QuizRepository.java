package com.masterforge.repository;

import com.masterforge.entity.Quiz;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    Optional<Quiz> findBySkillId(Long skillId);
    List<Quiz> findAllBySkillId(Long skillId);
}
