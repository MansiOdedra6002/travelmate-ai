package com.travelmate.ai.controller;

import com.travelmate.ai.entity.Destination;
import com.travelmate.ai.service.DestinationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/destinations")
@CrossOrigin(origins = "*")
public class DestinationController {

    private final DestinationService service;

    public DestinationController(DestinationService service) { this.service = service; }

    @GetMapping
    public ResponseEntity<List<Destination>> all() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> byId(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Destination>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String weather,
            @RequestParam(required = false) Integer maxBudget) {
        return ResponseEntity.ok(service.search(keyword, category, weather, maxBudget));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Destination>> byCategory(@PathVariable String category) {
        return ResponseEntity.ok(service.byCategory(category));
    }

    @GetMapping("/popular")
    public ResponseEntity<List<Destination>> popular() {
        return ResponseEntity.ok(service.popular());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> categories() {
        return ResponseEntity.ok(List.of("Beaches", "Mountains", "Historical", "Adventure", "Nature", "Spiritual", "City"));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        List<Destination> all = service.findAll();
        Map<String, Long> byCat = new java.util.LinkedHashMap<>();
        for (Destination d : all) {
            byCat.merge(d.getCategory(), 1L, Long::sum);
        }
        return ResponseEntity.ok(Map.of("total", all.size(), "byCategory", byCat));
    }
}