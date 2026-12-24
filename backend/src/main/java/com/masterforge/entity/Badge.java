package com.masterforge.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "badges", uniqueConstraints = @UniqueConstraint(
        name = "uk_badges_master_skill", columnNames = "master_skill_id"))
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "master_skill_id", nullable = false)
    private Skill masterSkill;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    protected Badge() { }

    public Badge(Skill masterSkill, String name, String description) {
        this.masterSkill = masterSkill;
        this.name = name;
        this.description = description;
    }

    public Long getId() { return id; }
    public Skill getMasterSkill() { return masterSkill; }
    public String getName() { return name; }
    public String getDescription() { return description; }
}
