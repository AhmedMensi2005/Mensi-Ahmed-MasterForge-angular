package com.masterforge.repository;

import com.masterforge.entity.UserBadge;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserBadgeRepository extends JpaRepository<UserBadge, Long> {
    boolean existsByUserIdAndBadgeId(Long userId, Long badgeId);
    Optional<UserBadge> findByUserIdAndBadgeId(Long userId, Long badgeId);
    List<UserBadge> findAllByUserIdOrderByEarnedAtDescIdDesc(Long userId);
}
