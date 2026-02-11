package com.careerpilot.model.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "job_role_skills", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "job_role_id", "skill_id" })
})
public class JobRoleSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_role_id", nullable = false)
    private JobRole jobRole;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(nullable = false)
    private Integer weight; // Importance weight (1-10)

    @Column(nullable = false)
    private Integer requiredLevel = 3; // Required proficiency level (1-5)

    // Constructors
    public JobRoleSkill() {
    }

    public JobRoleSkill(JobRole jobRole, Skill skill, Integer weight, Integer requiredLevel) {
        this.jobRole = jobRole;
        this.skill = skill;
        this.weight = weight;
        this.requiredLevel = requiredLevel;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public JobRole getJobRole() {
        return jobRole;
    }

    public void setJobRole(JobRole jobRole) {
        this.jobRole = jobRole;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public Integer getRequiredLevel() {
        return requiredLevel;
    }

    public void setRequiredLevel(Integer requiredLevel) {
        this.requiredLevel = requiredLevel;
    }
}
