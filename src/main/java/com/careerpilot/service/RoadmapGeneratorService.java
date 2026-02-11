package com.careerpilot.service;

import com.careerpilot.exception.ResourceNotFoundException;
import com.careerpilot.model.dto.RoadmapResponse;
import com.careerpilot.model.entity.*;
import com.careerpilot.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoadmapGeneratorService {

    private final UserRepository userRepository;
    private final JobRoleRepository jobRoleRepository;
    private final JobRoleSkillRepository jobRoleSkillRepository;
    private final UserSkillRepository userSkillRepository;
    private final CareerRoadmapRepository roadmapRepository;
    private final SkillAnalysisService analysisService;

    public RoadmapGeneratorService(UserRepository userRepository, JobRoleRepository jobRoleRepository,
            JobRoleSkillRepository jobRoleSkillRepository,
            UserSkillRepository userSkillRepository,
            CareerRoadmapRepository roadmapRepository,
            SkillAnalysisService analysisService) {
        this.userRepository = userRepository;
        this.jobRoleRepository = jobRoleRepository;
        this.jobRoleSkillRepository = jobRoleSkillRepository;
        this.userSkillRepository = userSkillRepository;
        this.roadmapRepository = roadmapRepository;
        this.analysisService = analysisService;
    }

    @Transactional
    public RoadmapResponse generateRoadmap(Long userId, Long jobRoleId) {
        // Validate
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        JobRole jobRole = jobRoleRepository.findById(jobRoleId)
                .orElseThrow(() -> new ResourceNotFoundException("Job role not found"));

        // Analyze current skills
        var analysis = analysisService.analyzeSkills(userId, jobRoleId);

        // Get user's current skills
        List<UserSkill> userSkills = userSkillRepository.findByUserId(userId);
        Map<Long, Integer> userSkillMap = userSkills.stream()
                .collect(Collectors.toMap(
                        us -> us.getSkill().getId(),
                        UserSkill::getProficiencyLevel));

        // Get required skills
        List<JobRoleSkill> requiredSkills = jobRoleSkillRepository.findByJobRoleId(jobRoleId);

        // Sort by weight (most important first)
        requiredSkills.sort((a, b) -> b.getWeight().compareTo(a.getWeight()));

        // Create roadmap
        CareerRoadmap roadmap = new CareerRoadmap();
        roadmap.setUser(user);
        roadmap.setJobRole(jobRole);
        roadmap.setReadinessScore(analysis.getReadinessScore());

        int stepOrder = 1;
        int totalHours = 0;

        // Add steps for missing and weak skills
        for (JobRoleSkill requiredSkill : requiredSkills) {
            Long skillId = requiredSkill.getSkill().getId();
            Skill skill = requiredSkill.getSkill();
            Integer requiredLevel = requiredSkill.getRequiredLevel();
            Integer userLevel = userSkillMap.getOrDefault(skillId, 0);

            // Only create step if user needs to improve
            if (userLevel < requiredLevel) {
                int levelGap = requiredLevel - userLevel;
                int estimatedHours = levelGap * 20; // 20 hours per level
                totalHours += estimatedHours;

                String description = generateStepDescription(skill.getName(), userLevel, requiredLevel);
                String resources = generateResources(skill.getName());

                RoadmapStep step = new RoadmapStep(skill, stepOrder++, estimatedHours, resources, description);
                roadmap.addStep(step);
            }
        }

        // Estimate weeks (assuming 10 hours per week)
        int estimatedWeeks = (int) Math.ceil(totalHours / 10.0);
        roadmap.setEstimatedWeeks(estimatedWeeks);

        // Save
        roadmap = roadmapRepository.save(roadmap);

        // Convert to response
        return convertToResponse(roadmap);
    }

    public RoadmapResponse getLatestRoadmap(Long userId) {
        List<CareerRoadmap> roadmaps = roadmapRepository.findByUserIdOrderByCreatedAtDesc(userId);

        if (roadmaps.isEmpty()) {
            throw new ResourceNotFoundException("No roadmap found for this user");
        }

        return convertToResponse(roadmaps.get(0));
    }

    public RoadmapResponse getRoadmapById(Long roadmapId) {
        CareerRoadmap roadmap = roadmapRepository.findById(roadmapId)
                .orElseThrow(() -> new ResourceNotFoundException("Roadmap not found"));

        return convertToResponse(roadmap);
    }

    private String generateStepDescription(String skillName, Integer currentLevel, Integer targetLevel) {
        if (currentLevel == 0) {
            return "Learn " + skillName + " from scratch to reach level " + targetLevel + ". " +
                    "Focus on fundamentals, best practices, and hands-on projects.";
        } else {
            return "Improve your " + skillName + " skills from level " + currentLevel + " to " + targetLevel + ". " +
                    "Work on advanced concepts and real-world applications.";
        }
    }

    private String generateResources(String skillName) {
        // These would ideally be dynamic based on skill
        List<String> resources = new ArrayList<>();

        switch (skillName.toLowerCase()) {
            case "java":
                resources.add("Oracle Java Tutorials");
                resources.add("Effective Java by Joshua Bloch");
                resources.add("LeetCode Java Practice");
                break;
            case "spring boot":
                resources.add("Spring.io Official Documentation");
                resources.add("Spring Boot in Action");
                resources.add("Baeldung Spring Tutorials");
                break;
            case "mysql":
            case "sql":
                resources.add("MySQL Documentation");
                resources.add("SQLZoo Interactive Tutorials");
                resources.add("HackerRank SQL Practice");
                break;
            case "react":
            case "reactjs":
                resources.add("Official React Documentation");
                resources.add("React Tutorial by Scrimba");
                resources.add("FreeCodeCamp React Course");
                break;
            default:
                resources.add("Official " + skillName + " Documentation");
                resources.add("YouTube Tutorials");
                resources.add("Udemy/Coursera Courses");
        }

        return String.join(", ", resources);
    }

    private RoadmapResponse convertToResponse(CareerRoadmap roadmap) {
        RoadmapResponse response = new RoadmapResponse();
        response.setRoadmapId(roadmap.getId());
        response.setTargetRole(roadmap.getJobRole().getRoleName());
        response.setReadinessScore(roadmap.getReadinessScore());
        response.setEstimatedWeeks(roadmap.getEstimatedWeeks());
        response.setCreatedAt(roadmap.getCreatedAt().toString());

        List<RoadmapResponse.RoadmapStepDTO> stepDTOs = roadmap.getSteps().stream()
                .map(step -> {
                    RoadmapResponse.RoadmapStepDTO dto = new RoadmapResponse.RoadmapStepDTO();
                    dto.setStepOrder(step.getStepOrder());
                    dto.setSkillName(step.getSkill().getName());
                    dto.setEstimatedHours(step.getEstimatedHours());
                    dto.setDescription(step.getDescription());
                    dto.setResources(Arrays.asList(step.getResources().split(", ")));
                    return dto;
                })
                .collect(Collectors.toList());

        response.setSteps(stepDTOs);
        return response;
    }
}
