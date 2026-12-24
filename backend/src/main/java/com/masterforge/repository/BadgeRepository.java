package com.masterforge.repository;

import com.masterforge.entity.Badge;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BadgeRepository extends JpaRepository<Badge, Long> {
    Optional<Badge> findByMasterSkillId(Long masterSkillId);
}
