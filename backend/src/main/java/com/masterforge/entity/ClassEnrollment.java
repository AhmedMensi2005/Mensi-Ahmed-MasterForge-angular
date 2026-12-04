package com.masterforge.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(
        name = "class_enrollments",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_class_enrollments_user_class",
                columnNames = {"user_id", "class_id"}))
public class ClassEnrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "class_id", nullable = false)
    private LearningClass learningClass;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    protected ClassEnrollment() {
        // Required by JPA.
    }

    public ClassEnrollment(User user, LearningClass learningClass) {
        this.user = user;
        this.learningClass = learningClass;
    }

    @PrePersist
    protected void setJoinedAt() {
        if (joinedAt == null) {
            joinedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public LearningClass getLearningClass() {
        return learningClass;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }
}
