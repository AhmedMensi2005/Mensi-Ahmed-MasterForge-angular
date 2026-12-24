package com.masterforge.repository;

import com.masterforge.entity.ClassEnrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassEnrollmentRepository extends JpaRepository<ClassEnrollment, Long> {

    boolean existsByUserIdAndLearningClassId(Long userId, Long learningClassId);

    long countByUserId(Long userId);

    boolean existsByLearningClassId(Long learningClassId);

    Page<ClassEnrollment> findAllByLearningClassId(Long learningClassId, Pageable pageable);

    long deleteByUserIdAndLearningClassId(Long userId, Long learningClassId);
}
