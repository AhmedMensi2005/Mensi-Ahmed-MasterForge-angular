package com.masterforge.repository;

import com.masterforge.entity.LearningClass;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LearningClassRepository extends JpaRepository<LearningClass, Long> {

    boolean existsByOwnerId(Long ownerId);

    Optional<LearningClass> findByOwnerId(Long ownerId);

    Optional<LearningClass> findByJoinCodeIgnoreCase(String joinCode);

    @Query("""
            select learningClass from LearningClass learningClass
            where learningClass.visibility = com.masterforge.enums.Visibility.PUBLIC
               or learningClass.owner.id = :userId
               or exists (
                    select enrollment.id from ClassEnrollment enrollment
                    where enrollment.learningClass = learningClass and enrollment.user.id = :userId
               )
            """)
    Page<LearningClass> findAccessibleToUser(@Param("userId") Long userId, Pageable pageable);

    @Query("""
            select enrollment.learningClass from ClassEnrollment enrollment
            where enrollment.user.id = :userId
            """)
    Page<LearningClass> findJoinedByUser(@Param("userId") Long userId, Pageable pageable);
}
