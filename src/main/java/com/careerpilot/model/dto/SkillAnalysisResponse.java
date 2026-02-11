package com.careerpilot.model.dto;

import java.util.List;

public class SkillAnalysisResponse {

    private Double readinessScore;
    private String readinessLevel;
    private List<MatchedSkillDTO> matchedSkills;
    private List<MissingSkillDTO> missingSkills;
    private List<String> strengths;
    private String recommendation;

    // Constructors
    public SkillAnalysisResponse() {
    }

    // Getters and Setters
    public Double getReadinessScore() {
        return readinessScore;
    }

    public void setReadinessScore(Double readinessScore) {
        this.readinessScore = readinessScore;
    }

    public String getReadinessLevel() {
        return readinessLevel;
    }

    public void setReadinessLevel(String readinessLevel) {
        this.readinessLevel = readinessLevel;
    }

    public List<MatchedSkillDTO> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<MatchedSkillDTO> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public List<MissingSkillDTO> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<MissingSkillDTO> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public List<String> getStrengths() {
        return strengths;
    }

    public void setStrengths(List<String> strengths) {
        this.strengths = strengths;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    // Inner classes
    public static class MatchedSkillDTO {
        private String skillName;
        private Integer userLevel;
        private Integer requiredLevel;
        private Double contributionScore;

        public MatchedSkillDTO() {
        }

        public MatchedSkillDTO(String skillName, Integer userLevel, Integer requiredLevel, Double contributionScore) {
            this.skillName = skillName;
            this.userLevel = userLevel;
            this.requiredLevel = requiredLevel;
            this.contributionScore = contributionScore;
        }

        // Getters and Setters
        public String getSkillName() {
            return skillName;
        }

        public void setSkillName(String skillName) {
            this.skillName = skillName;
        }

        public Integer getUserLevel() {
            return userLevel;
        }

        public void setUserLevel(Integer userLevel) {
            this.userLevel = userLevel;
        }

        public Integer getRequiredLevel() {
            return requiredLevel;
        }

        public void setRequiredLevel(Integer requiredLevel) {
            this.requiredLevel = requiredLevel;
        }

        public Double getContributionScore() {
            return contributionScore;
        }

        public void setContributionScore(Double contributionScore) {
            this.contributionScore = contributionScore;
        }
    }

    public static class MissingSkillDTO {
        private String skillName;
        private Integer requiredLevel;
        private Integer weight;
        private String priority;

        public MissingSkillDTO() {
        }

        public MissingSkillDTO(String skillName, Integer requiredLevel, Integer weight, String priority) {
            this.skillName = skillName;
            this.requiredLevel = requiredLevel;
            this.weight = weight;
            this.priority = priority;
        }

        // Getters and Setters
        public String getSkillName() {
            return skillName;
        }

        public void setSkillName(String skillName) {
            this.skillName = skillName;
        }

        public Integer getRequiredLevel() {
            return requiredLevel;
        }

        public void setRequiredLevel(Integer requiredLevel) {
            this.requiredLevel = requiredLevel;
        }

        public Integer getWeight() {
            return weight;
        }

        public void setWeight(Integer weight) {
            this.weight = weight;
        }

        public String getPriority() {
            return priority;
        }

        public void setPriority(String priority) {
            this.priority = priority;
        }
    }
}
