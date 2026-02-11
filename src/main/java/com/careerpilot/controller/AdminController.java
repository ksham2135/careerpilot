package com.careerpilot.controller;

import com.careerpilot.model.entity.JobRole;
import com.careerpilot.model.entity.JobRoleSkill;
import com.careerpilot.service.JobRoleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final JobRoleService jobRoleService;

    public AdminController(JobRoleService jobRoleService) {
        this.jobRoleService = jobRoleService;
    }

    @GetMapping("/roles")
    public ResponseEntity<List<JobRole>> getAllJobRoles() {
        return ResponseEntity.ok(jobRoleService.getAllJobRoles());
    }

    @GetMapping("/roles/{roleId}")
    public ResponseEntity<JobRole> getJobRole(@PathVariable Long roleId) {
        return ResponseEntity.ok(jobRoleService.getJobRoleById(roleId));
    }

    @GetMapping("/roles/{roleId}/skills")
    public ResponseEntity<List<JobRoleSkill>> getJobRoleSkills(@PathVariable Long roleId) {
        return ResponseEntity.ok(jobRoleService.getJobRoleSkills(roleId));
    }

    @PostMapping("/roles")
    public ResponseEntity<JobRole> createJobRole(@RequestParam String roleName,
            @RequestParam String description,
            @RequestParam(defaultValue = "0") Integer experienceRequired) {
        JobRole jobRole = jobRoleService.createJobRole(roleName, description, experienceRequired);
        return new ResponseEntity<>(jobRole, HttpStatus.CREATED);
    }

    @PostMapping("/roles/{roleId}/skills")
    public ResponseEntity<JobRoleSkill> addSkillToJobRole(@PathVariable Long roleId,
            @RequestParam Long skillId,
            @RequestParam Integer weight,
            @RequestParam(defaultValue = "3") Integer requiredLevel) {
        JobRoleSkill jobRoleSkill = jobRoleService.addSkillToJobRole(roleId, skillId, weight, requiredLevel);
        return new ResponseEntity<>(jobRoleSkill, HttpStatus.CREATED);
    }

    @DeleteMapping("/roles/{roleId}")
    public ResponseEntity<Map<String, String>> deleteJobRole(@PathVariable Long roleId) {
        jobRoleService.deleteJobRole(roleId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Job role deleted successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalJobRoles", jobRoleService.getAllJobRoles().size());
        stats.put("message", "Admin statistics");
        return ResponseEntity.ok(stats);
    }
}
