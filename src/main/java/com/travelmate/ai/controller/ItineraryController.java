package com.travelmate.ai.controller;

import com.travelmate.ai.dto.ItineraryRequest;
import com.travelmate.ai.entity.Itinerary;
import com.travelmate.ai.service.ItineraryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/itineraries")
@CrossOrigin(origins = "*")
public class ItineraryController {

    private final ItineraryService service;

    public ItineraryController(ItineraryService service) { this.service = service; }

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@Valid @RequestBody ItineraryRequest req) {
        try {
            Itinerary it = service.generate(req);
            return ResponseEntity.ok(it);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Itinerary>> list(@RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(service.forUser(userId));
    }

    @GetMapping("/destination/{id}")
    public ResponseEntity<List<Itinerary>> byDestination(@PathVariable Long id) {
        return ResponseEntity.ok(service.forDestination(id));
    }
}