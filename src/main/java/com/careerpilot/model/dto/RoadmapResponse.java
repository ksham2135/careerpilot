package com.careerpilot.model.dto;

import java.util.List;

public class RoadmapResponse {

    private Long roadmapId;
    private String targetRole;
    private Double readinessScore;
    private Integer estimatedWeeks;
    private List<RoadmapStepDTO> steps;
    private String createdAt;

    // Constructors
    public RoadmapResponse() {
    }

    // Getters and Setters
    public Long getRoadmapId() {
        return roadmapId;
    }

    public void setRoadmapId(Long roadmapId) {
        this.roadmapId = roadmapId;
    }

    public String getTargetRole() {
        return targetRole;
    }

    public void setTargetRole(String targetRole) {
        this.targetRole = targetRole;
    }

    public Double getReadinessScore() {
        return readinessScore;
    }

    public void setReadinessScore(Double readinessScore) {
        this.readinessScore = readinessScore;
    }

    public Integer getEstimatedWeeks() {
        return estimatedWeeks;
    }

    public void setEstimatedWeeks(Integer estimatedWeeks) {
        this.estimatedWeeks = estimatedWeeks;
    }

    public List<RoadmapStepDTO> getSteps() {
        return steps;
    }

    public void setSteps(List<RoadmapStepDTO> steps) {
        this.steps = steps;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // Inner class
    public static class RoadmapStepDTO {
        private Integer stepOrder;
        private String skillName;
        private Integer estimatedHours;
        private String description;
        private List<String> resources;

        public RoadmapStepDTO() {
        }

        // Getters and Setters
        public Integer getStepOrder() {
            return stepOrder;
        }

        public void setStepOrder(Integer stepOrder) {
            this.stepOrder = stepOrder;
        }

        public String getSkillName() {
            return skillName;
        }

        public void setSkillName(String skillName) {
            this.skillName = skillName;
        }

        public Integer getEstimatedHours() {
            return estimatedHours;
        }

        public void setEstimatedHours(Integer estimatedHours) {
            this.estimatedHours = estimatedHours;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public List<String> getResources() {
            return resources;
        }

        public void setResources(List<String> resources) {
            this.resources = resources;
        }
    }
}
