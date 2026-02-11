package com.careerpilot.controller;

import com.careerpilot.model.dto.SkillAnalysisResponse;
import com.careerpilot.model.dto.UserSkillRequest;
import com.careerpilot.model.entity.Skill;
import com.careerpilot.model.entity.UserSkill;
import com.careerpilot.repository.SkillRepository;
import com.careerpilot.service.SkillAnalysisService;
import com.careerpilot.service.UserSkillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillRepository skillRepository;
    private final UserSkillService userSkillService;
    private final SkillAnalysisService analysisService;

    public SkillController(SkillRepository skillRepository, UserSkillService userSkillService,
            SkillAnalysisService analysisService) {
        this.skillRepository = skillRepository;
        this.userSkillService = userSkillService;
        this.analysisService = analysisService;
    }

    @GetMapping
    public ResponseEntity<List<Skill>> getAllSkills() {
        return ResponseEntity.ok(skillRepository.findAll());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Skill>> getSkillsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(skillRepository.findByCategory(category));
    }

    @PostMapping("/analyze")
    public ResponseEntity<SkillAnalysisResponse> analyzeSkills(@RequestParam Long userId,
            @RequestParam Long jobRoleId) {
        SkillAnalysisResponse response = analysisService.analyzeSkills(userId, jobRoleId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserSkill>> getUserSkills(@PathVariable Long userId) {
        return ResponseEntity.ok(userSkillService.getUserSkills(userId));
    }

    @PostMapping("/user")
    public ResponseEntity<UserSkill> addUserSkill(@Valid @RequestBody UserSkillRequest request) {
        UserSkill userSkill = userSkillService.addOrUpdateUserSkill(request);
        return new ResponseEntity<>(userSkill, HttpStatus.CREATED);
    }

    @PutMapping("/user")
    public ResponseEntity<UserSkill> updateUserSkill(@Valid @RequestBody UserSkillRequest request) {
        UserSkill userSkill = userSkillService.addOrUpdateUserSkill(request);
        return ResponseEntity.ok(userSkill);
    }

    @DeleteMapping("/user/{userId}/{skillId}")
    public ResponseEntity<Map<String, String>> deleteUserSkill(@PathVariable Long userId, @PathVariable Long skillId) {
        userSkillService.deleteUserSkill(userId, skillId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Skill removed successfully");
        return ResponseEntity.ok(response);
    }
}
