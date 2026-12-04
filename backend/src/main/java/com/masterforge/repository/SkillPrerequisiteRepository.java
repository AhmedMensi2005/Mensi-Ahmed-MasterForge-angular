package com.masterforge.repository;

import com.masterforge.entity.SkillPrerequisite;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillPrerequisiteRepository extends JpaRepository<SkillPrerequisite, Long> {
    @Modifying
    @Query("delete from SkillPrerequisite link where link.skill.id = :skillId or link.prerequisiteSkill.id = :skillId")
    int deleteAllForSkill(@Param("skillId") Long skillId);

    boolean existsBySkillIdAndPrerequisiteSkillId(Long skillId, Long prerequisiteSkillId);
    boolean existsByPrerequisiteSkillId(Long prerequisiteSkillId);
    Optional<SkillPrerequisite> findBySkillIdAndPrerequisiteSkillId(Long skillId, Long prerequisiteSkillId);
    Page<SkillPrerequisite> findAllBySkillIdOrderByPrerequisiteSkillPositionAsc(Long skillId, Pageable pageable);
    Page<SkillPrerequisite> findAllByPrerequisiteSkillIdOrderBySkillPositionAsc(Long prerequisiteSkillId, Pageable pageable);
    List<SkillPrerequisite> findAllByMasterTreeId(Long masterTreeId);
}
