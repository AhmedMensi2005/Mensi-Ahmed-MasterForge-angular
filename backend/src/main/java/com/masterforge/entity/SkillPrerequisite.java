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
@Table(name = "skill_prerequisites", uniqueConstraints = @UniqueConstraint(
        name = "uk_skill_prerequisites_link", columnNames = {"skill_id", "prerequisite_skill_id"}))
public class SkillPrerequisite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prerequisite_skill_id", nullable = false)
    private Skill prerequisiteSkill;

    @Column(name = "master_tree_id", nullable = false, updatable = false)
    private Long masterTreeId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected SkillPrerequisite() { }

    public SkillPrerequisite(Skill skill, Skill prerequisiteSkill) {
        this.skill = skill;
        this.prerequisiteSkill = prerequisiteSkill;
        this.masterTreeId = skill.getMasterTree().getId();
    }

    @PrePersist
    protected void setCreationTimestamp() { createdAt = Instant.now(); }

    public Long getId() { return id; }
    public Skill getSkill() { return skill; }
    public Skill getPrerequisiteSkill() { return prerequisiteSkill; }
    public Long getMasterTreeId() { return masterTreeId; }
    public Instant getCreatedAt() { return createdAt; }
}
