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
@Table(name = "user_skills", uniqueConstraints = {
    @UniqueConstraint(name = "uk_user_skills_user_skill", columnNames = {"user_id", "skill_id"}),
    @UniqueConstraint(name = "uk_user_skills_successful_attempt", columnNames = "successful_attempt_id")
})
public class UserSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(name = "earned_at", nullable = false, updatable = false)
    private Instant earnedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "successful_attempt_id", nullable = false)
    private QuizAttempt successfulAttempt;

    protected UserSkill() { }

    public UserSkill(User user, Skill skill, QuizAttempt successfulAttempt) {
        this.user = user;
        this.skill = skill;
        this.successfulAttempt = successfulAttempt;
    }

    @PrePersist
    protected void setEarnedAt() {
        if (earnedAt == null) {
            earnedAt = Instant.now();
        }
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Skill getSkill() { return skill; }
    public Instant getEarnedAt() { return earnedAt; }
    public QuizAttempt getSuccessfulAttempt() { return successfulAttempt; }
}
