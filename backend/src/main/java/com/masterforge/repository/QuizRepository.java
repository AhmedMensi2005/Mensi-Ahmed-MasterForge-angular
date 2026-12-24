package com.masterforge.repository;

import com.masterforge.entity.Quiz;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    Optional<Quiz> findBySkillId(Long skillId);
    List<Quiz> findAllBySkillId(Long skillId);

    @Query("select quiz.skill.id from Quiz quiz where quiz.skill.masterTree.id = :masterTreeId")
    Set<Long> findSkillIdsByMasterTreeId(@Param("masterTreeId") Long masterTreeId);
}
