package com.travelmate.ai.controller;

import com.travelmate.ai.entity.Destination;
import com.travelmate.ai.entity.SavedDestination;
import com.travelmate.ai.entity.User;
import com.travelmate.ai.repository.SavedDestinationRepository;
import com.travelmate.ai.service.DestinationService;
import com.travelmate.ai.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/saved")
@CrossOrigin(origins = "*")
public class SavedController {

    private final SavedDestinationRepository savedRepo;
    private final DestinationService destService;
    private final UserService userService;

    public SavedController(SavedDestinationRepository savedRepo, DestinationService destService, UserService userService) {
        this.savedRepo = savedRepo;
        this.destService = destService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<Destination>> list(@RequestParam(required = false) Long userId) {
        User user = (userId != null) ? userService.findById(userId).orElse(userService.getOrCreateGuest())
                : userService.getOrCreateGuest();
        List<SavedDestination> saved = savedRepo.findByUserIdOrderBySavedAtDesc(user.getId());
        List<Destination> dests = saved.stream()
                .map(SavedDestination::getDestination)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dests);
    }

    @PostMapping("/{destinationId}")
    public ResponseEntity<?> save(@PathVariable Long destinationId, @RequestParam(required = false) Long userId) {
        User user = (userId != null) ? userService.findById(userId).orElse(userService.getOrCreateGuest())
                : userService.getOrCreateGuest();
        Destination d = destService.findById(destinationId).orElse(null);
        if (d == null) return ResponseEntity.notFound().build();
        if (savedRepo.findByUserIdAndDestinationId(user.getId(), destinationId).isPresent()) {
            return ResponseEntity.ok(Map.of("message", "Already saved"));
        }
        SavedDestination sd = SavedDestination.builder().user(user).destination(d).build();
        savedRepo.save(sd);
        return ResponseEntity.ok(Map.of("message", "Saved"));
    }

    @DeleteMapping("/{destinationId}")
    public ResponseEntity<?> remove(@PathVariable Long destinationId, @RequestParam(required = false) Long userId) {
        User user = (userId != null) ? userService.findById(userId).orElse(userService.getOrCreateGuest())
                : userService.getOrCreateGuest();
        savedRepo.deleteByUserIdAndDestinationId(user.getId(), destinationId);
        return ResponseEntity.ok(Map.of("message", "Removed"));
    }

    @GetMapping("/check/{destinationId}")
    public ResponseEntity<Map<String, Boolean>> check(@PathVariable Long destinationId, @RequestParam(required = false) Long userId) {
        User user = (userId != null) ? userService.findById(userId).orElse(userService.getOrCreateGuest())
                : userService.getOrCreateGuest();
        boolean saved = savedRepo.findByUserIdAndDestinationId(user.getId(), destinationId).isPresent();
        return ResponseEntity.ok(Map.of("saved", saved));
    }
}