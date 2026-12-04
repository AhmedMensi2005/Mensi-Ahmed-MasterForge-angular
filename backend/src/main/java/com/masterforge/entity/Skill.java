package com.masterforge.entity;

import com.masterforge.enums.Difficulty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "skills")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "master_tree_id", nullable = false)
    private MasterTree masterTree;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Difficulty difficulty;

    @Column(name = "xp_reward", nullable = false)
    private int xpReward;

    @Column(name = "position", nullable = false)
    private int position;

    @Column(name = "is_final_master_skill", nullable = false)
    private boolean finalMasterSkill;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Skill() { }

    public Skill(MasterTree masterTree, String title, String description, Difficulty difficulty,
            int xpReward, int position, boolean finalMasterSkill) {
        this.masterTree = masterTree;
        updateDetails(title, description, difficulty, xpReward, position, finalMasterSkill);
    }

    public void updateDetails(String title, String description, Difficulty difficulty,
            int xpReward, int position, boolean finalMasterSkill) {
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.xpReward = xpReward;
        this.position = position;
        this.finalMasterSkill = finalMasterSkill;
    }

    @PrePersist
    protected void setCreationTimestamps() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void setUpdatedTimestamp() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public MasterTree getMasterTree() { return masterTree; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Difficulty getDifficulty() { return difficulty; }
    public int getXpReward() { return xpReward; }
    public int getPosition() { return position; }
    public boolean isFinalMasterSkill() { return finalMasterSkill; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
