package com.careerpilot.controller;

import com.careerpilot.model.entity.JobRole;
import com.careerpilot.service.JobRoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobRoleController {

    private final JobRoleService jobRoleService;

    public JobRoleController(JobRoleService jobRoleService) {
        this.jobRoleService = jobRoleService;
    }

    @GetMapping
    public ResponseEntity<List<JobRole>> getAllJobRoles() {
        return ResponseEntity.ok(jobRoleService.getAllJobRoles());
    }

    @GetMapping("/{roleId}")
    public ResponseEntity<JobRole> getJobRole(@PathVariable Long roleId) {
        return ResponseEntity.ok(jobRoleService.getJobRoleById(roleId));
    }
}
