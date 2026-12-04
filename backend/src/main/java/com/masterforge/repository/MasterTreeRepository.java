package com.masterforge.repository;

import com.masterforge.entity.MasterTree;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MasterTreeRepository extends JpaRepository<MasterTree, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select tree from MasterTree tree where tree.id = :treeId")
    Optional<MasterTree> findByIdForUpdate(@Param("treeId") Long treeId);

    boolean existsByLearningClassId(Long classId);

    Page<MasterTree> findAllByLearningClassId(Long classId, Pageable pageable);

    @Query("""
            select tree from MasterTree tree where tree.learningClass.visibility = com.masterforge.enums.Visibility.PUBLIC
               or tree.learningClass.owner.id = :userId
               or exists (select enrollment.id from ClassEnrollment enrollment
                    where enrollment.learningClass = tree.learningClass and enrollment.user.id = :userId)
            """)
    Page<MasterTree> findAccessibleToUser(@Param("userId") Long userId, Pageable pageable);

    @Query("""
            select tree from MasterTree tree where tree.id = :treeId and (
               tree.learningClass.visibility = com.masterforge.enums.Visibility.PUBLIC
               or tree.learningClass.owner.id = :userId
               or exists (select enrollment.id from ClassEnrollment enrollment
                    where enrollment.learningClass = tree.learningClass and enrollment.user.id = :userId))
            """)
    Optional<MasterTree> findAccessibleById(@Param("treeId") Long treeId, @Param("userId") Long userId);
}
