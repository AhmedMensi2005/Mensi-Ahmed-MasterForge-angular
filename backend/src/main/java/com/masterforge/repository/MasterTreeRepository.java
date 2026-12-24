package com.masterforge.repository;

import com.masterforge.entity.MasterTree;
import jakarta.persistence.LockModeType;
import java.util.List;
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

    @Query("""
            select tree from MasterTree tree
            where tree.visibility = com.masterforge.enums.Visibility.PUBLIC
              and (tree.learningClass.visibility = com.masterforge.enums.Visibility.PUBLIC
                   or tree.learningClass.owner.id = :userId
                   or exists (select enrollment.id from ClassEnrollment enrollment
                        where enrollment.learningClass = tree.learningClass and enrollment.user.id = :userId))
              and (lower(tree.title) like :searchPattern
                   or lower(coalesce(tree.description, '')) like :searchPattern)
              and (select count(skill.id) from Skill skill where skill.masterTree.id = tree.id) >= :minSkills
              and (select count(skill.id) from Skill skill where skill.masterTree.id = tree.id) <= :maxSkills
            """)
    List<MasterTree> findPublicCatalogForUser(@Param("userId") Long userId,
            @Param("searchPattern") String searchPattern, @Param("minSkills") long minSkills,
            @Param("maxSkills") long maxSkills);
}
