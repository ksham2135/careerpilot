package com.careerpilot.controller;

import com.careerpilot.model.dto.RoadmapResponse;
import com.careerpilot.service.RoadmapGeneratorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roadmap")
public class RoadmapController {

    private final RoadmapGeneratorService roadmapService;

    public RoadmapController(RoadmapGeneratorService roadmapService) {
        this.roadmapService = roadmapService;
    }

    @PostMapping("/generate")
    public ResponseEntity<RoadmapResponse> generateRoadmap(@RequestParam Long userId, @RequestParam Long jobRoleId) {
        RoadmapResponse response = roadmapService.generateRoadmap(userId, jobRoleId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<RoadmapResponse> getLatestRoadmap(@PathVariable Long userId) {
        RoadmapResponse response = roadmapService.getLatestRoadmap(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{roadmapId}")
    public ResponseEntity<RoadmapResponse> getRoadmap(@PathVariable Long roadmapId) {
        RoadmapResponse response = roadmapService.getRoadmapById(roadmapId);
        return ResponseEntity.ok(response);
    }
}
