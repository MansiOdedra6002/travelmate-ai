package com.travelmate.ai.controller;

import com.travelmate.ai.dto.PreferenceRequest;
import com.travelmate.ai.dto.RecommendationResponse;
import com.travelmate.ai.service.RecommendationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin(origins = "*")
public class RecommendationController {

    private final RecommendationService service;

    public RecommendationController(RecommendationService service) { this.service = service; }

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@Valid @RequestBody PreferenceRequest req) {
        try {
            List<RecommendationResponse> results = service.generate(req);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> history(@RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(service.history(userId));
    }
}