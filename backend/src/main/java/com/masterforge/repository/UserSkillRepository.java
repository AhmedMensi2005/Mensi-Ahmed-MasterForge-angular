package com.masterforge.repository;

import com.masterforge.entity.UserSkill;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {

    boolean existsByUserIdAndSkillId(Long userId, Long skillId);

    long countByUserId(Long userId);

    @Query("""
            select coalesce(sum(userSkill.skill.xpReward), 0) from UserSkill userSkill
            where userSkill.user.id = :userId
            """)
    long sumEarnedXpByUserId(@Param("userId") Long userId);

    Optional<UserSkill> findByUserIdAndSkillId(Long userId, Long skillId);

    @Query("""
            select userSkill.skill.id from UserSkill userSkill
            where userSkill.user.id = :userId and userSkill.skill.masterTree.id = :masterTreeId
            """)
    Set<Long> findEarnedSkillIds(@Param("userId") Long userId, @Param("masterTreeId") Long masterTreeId);
}
