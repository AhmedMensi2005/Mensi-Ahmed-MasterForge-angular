package com.masterforge.repository;

import com.masterforge.entity.Skill;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    long countByMasterTreeId(Long masterTreeId);
    @Query("select skill.masterTree.id from Skill skill where skill.id = :skillId")
    Optional<Long> findMasterTreeIdById(@Param("skillId") Long skillId);

    Page<Skill> findAllByMasterTreeIdOrderByPositionAsc(Long masterTreeId, Pageable pageable);
    boolean existsByMasterTreeId(Long masterTreeId);
    boolean existsByMasterTreeIdAndPosition(Long masterTreeId, int position);
    boolean existsByMasterTreeIdAndPositionAndIdNot(Long masterTreeId, int position, Long skillId);
    boolean existsByMasterTreeIdAndFinalMasterSkillTrue(Long masterTreeId);
    boolean existsByMasterTreeIdAndFinalMasterSkillTrueAndIdNot(Long masterTreeId, Long skillId);
    Optional<Skill> findFirstByMasterTreeIdAndFinalMasterSkillTrue(Long masterTreeId);
    boolean existsByMasterTreeIdAndPositionGreaterThan(Long masterTreeId, int position);
    boolean existsByMasterTreeIdAndPositionGreaterThanAndIdNot(Long masterTreeId, int position, Long skillId);
}
