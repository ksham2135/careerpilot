package com.careerpilot.service;

import com.careerpilot.exception.ResourceNotFoundException;
import com.careerpilot.model.dto.SkillAnalysisResponse;
import com.careerpilot.model.entity.*;
import com.careerpilot.repository.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SkillAnalysisService {

    private final UserRepository userRepository;
    private final JobRoleRepository jobRoleRepository;
    private final JobRoleSkillRepository jobRoleSkillRepository;
    private final UserSkillRepository userSkillRepository;

    public SkillAnalysisService(UserRepository userRepository, JobRoleRepository jobRoleRepository,
            JobRoleSkillRepository jobRoleSkillRepository,
            UserSkillRepository userSkillRepository) {
        this.userRepository = userRepository;
        this.jobRoleRepository = jobRoleRepository;
        this.jobRoleSkillRepository = jobRoleSkillRepository;
        this.userSkillRepository = userSkillRepository;
    }

    public SkillAnalysisResponse analyzeSkills(Long userId, Long jobRoleId) {
        // Validate user and job role
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        JobRole jobRole = jobRoleRepository.findById(jobRoleId)
                .orElseThrow(() -> new ResourceNotFoundException("Job role not found"));

        // Get user's current skills
        List<UserSkill> userSkills = userSkillRepository.findByUserId(userId);
        Map<Long, Integer> userSkillMap = userSkills.stream()
                .collect(Collectors.toMap(
                        us -> us.getSkill().getId(),
                        UserSkill::getProficiencyLevel));

        // Get required skills for the job role
        List<JobRoleSkill> requiredSkills = jobRoleSkillRepository.findByJobRoleId(jobRoleId);

        if (requiredSkills.isEmpty()) {
            throw new IllegalArgumentException("No skills defined for this job role");
        }

        // Calculate total weight
        int totalWeight = requiredSkills.stream()
                .mapToInt(JobRoleSkill::getWeight)
                .sum();

        // Analyze skills
        List<SkillAnalysisResponse.MatchedSkillDTO> matchedSkills = new ArrayList<>();
        List<SkillAnalysisResponse.MissingSkillDTO> missingSkills = new ArrayList<>();
        double totalScore = 0.0;
        double maxPossibleScore = 100.0;

        for (JobRoleSkill requiredSkill : requiredSkills) {
            Long skillId = requiredSkill.getSkill().getId();
            String skillName = requiredSkill.getSkill().getName();
            Integer requiredLevel = requiredSkill.getRequiredLevel();
            Integer weight = requiredSkill.getWeight();

            // Normalize weight to percentage
            double weightPercentage = (weight * 100.0) / totalWeight;

            if (userSkillMap.containsKey(skillId)) {
                // User has this skill
                Integer userLevel = userSkillMap.get(skillId);

                // Calculate contribution score: (userLevel / 5) * weightPercentage
                double contributionScore = (userLevel / 5.0) * weightPercentage;
                totalScore += contributionScore;

                matchedSkills.add(new SkillAnalysisResponse.MatchedSkillDTO(
                        skillName, userLevel, requiredLevel, contributionScore));
            } else {
                // User doesn't have this skill
                String priority = weight >= 8 ? "HIGH" : weight >= 5 ? "MEDIUM" : "LOW";
                missingSkills.add(new SkillAnalysisResponse.MissingSkillDTO(
                        skillName, requiredLevel, weight, priority));
            }
        }

        // Sort missing skills by weight (descending)
        missingSkills.sort((a, b) -> b.getWeight().compareTo(a.getWeight()));

        // Determine readiness level
        String readinessLevel;
        if (totalScore >= 80) {
            readinessLevel = "Excellent - Ready to apply!";
        } else if (totalScore >= 60) {
            readinessLevel = "Good - A few skills to improve";
        } else if (totalScore >= 40) {
            readinessLevel = "Fair - Moderate preparation needed";
        } else {
            readinessLevel = "Needs Improvement - Significant preparation required";
        }

        // Identify strengths
        List<String> strengths = matchedSkills.stream()
                .filter(s -> s.getUserLevel() >= 4)
                .map(SkillAnalysisResponse.MatchedSkillDTO::getSkillName)
                .collect(Collectors.toList());

        // Generate recommendation
        String recommendation;
        if (totalScore >= 70) {
            recommendation = "You're on the right track! Focus on the high-priority missing skills to become job-ready.";
        } else if (totalScore >= 40) {
            recommendation = "Build a strong foundation by focusing on the most important skills first. Follow the roadmap for best results.";
        } else {
            recommendation = "Start with the fundamentals. Dedicate time to learn the core skills required for this role.";
        }

        // Build response
        SkillAnalysisResponse response = new SkillAnalysisResponse();
        response.setReadinessScore(Math.round(totalScore * 100.0) / 100.0);
        response.setReadinessLevel(readinessLevel);
        response.setMatchedSkills(matchedSkills);
        response.setMissingSkills(missingSkills);
        response.setStrengths(strengths);
        response.setRecommendation(recommendation);

        return response;
    }
}
