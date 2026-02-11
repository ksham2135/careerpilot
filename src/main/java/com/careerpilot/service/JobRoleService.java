package com.careerpilot.service;

import com.careerpilot.exception.ResourceNotFoundException;
import com.careerpilot.model.entity.JobRole;
import com.careerpilot.model.entity.JobRoleSkill;
import com.careerpilot.model.entity.Skill;
import com.careerpilot.repository.JobRoleRepository;
import com.careerpilot.repository.JobRoleSkillRepository;
import com.careerpilot.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobRoleService {

    private final JobRoleRepository jobRoleRepository;
    private final JobRoleSkillRepository jobRoleSkillRepository;
    private final SkillRepository skillRepository;

    public JobRoleService(JobRoleRepository jobRoleRepository, JobRoleSkillRepository jobRoleSkillRepository,
            SkillRepository skillRepository) {
        this.jobRoleRepository = jobRoleRepository;
        this.jobRoleSkillRepository = jobRoleSkillRepository;
        this.skillRepository = skillRepository;
    }

    public List<JobRole> getAllJobRoles() {
        return jobRoleRepository.findAll();
    }

    public JobRole getJobRoleById(Long id) {
        return jobRoleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job role not found"));
    }

    public List<JobRoleSkill> getJobRoleSkills(Long jobRoleId) {
        return jobRoleSkillRepository.findByJobRoleId(jobRoleId);
    }

    @Transactional
    public JobRole createJobRole(String roleName, String description, Integer experienceRequired) {
        if (jobRoleRepository.findByRoleName(roleName).isPresent()) {
            throw new IllegalArgumentException("Job role with this name already exists");
        }

        JobRole jobRole = new JobRole(roleName, description, experienceRequired);
        return jobRoleRepository.save(jobRole);
    }

    @Transactional
    public JobRoleSkill addSkillToJobRole(Long jobRoleId, Long skillId, Integer weight, Integer requiredLevel) {
        JobRole jobRole = getJobRoleById(jobRoleId);
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        JobRoleSkill jobRoleSkill = new JobRoleSkill(jobRole, skill, weight, requiredLevel);
        return jobRoleSkillRepository.save(jobRoleSkill);
    }

    @Transactional
    public void deleteJobRole(Long jobRoleId) {
        JobRole jobRole = getJobRoleById(jobRoleId);
        jobRoleRepository.delete(jobRole);
    }
}
