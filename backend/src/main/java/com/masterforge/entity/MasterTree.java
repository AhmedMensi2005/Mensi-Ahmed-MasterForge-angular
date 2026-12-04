package com.masterforge.entity;

import com.masterforge.enums.Visibility;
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
@Table(name = "master_trees")
public class MasterTree {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "class_id", nullable = false)
    private LearningClass learningClass;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "icon_url", length = 2048)
    private String iconUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Visibility visibility;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected MasterTree() { }

    public MasterTree(LearningClass learningClass, User creator, String title, String description,
            String iconUrl, Visibility visibility) {
        this.learningClass = learningClass;
        this.creator = creator;
        updateDetails(title, description, iconUrl, visibility);
    }

    public void updateDetails(String title, String description, String iconUrl, Visibility visibility) {
        this.title = title;
        this.description = description;
        this.iconUrl = iconUrl;
        this.visibility = visibility;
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
    public LearningClass getLearningClass() { return learningClass; }
    public User getCreator() { return creator; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getIconUrl() { return iconUrl; }
    public Visibility getVisibility() { return visibility; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
