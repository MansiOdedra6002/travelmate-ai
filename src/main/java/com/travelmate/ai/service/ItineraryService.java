package com.travelmate.ai.service;

import com.travelmate.ai.dto.ItineraryRequest;
import com.travelmate.ai.entity.Destination;
import com.travelmate.ai.entity.Itinerary;
import com.travelmate.ai.entity.User;
import com.travelmate.ai.repository.DestinationRepository;
import com.travelmate.ai.repository.ItineraryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class ItineraryService {
    private final DestinationRepository destRepo;
    private final ItineraryRepository itinRepo;
    private final UserService userService;

    public ItineraryService(DestinationRepository destRepo, ItineraryRepository itinRepo, UserService userService) {
        this.destRepo = destRepo;
        this.itinRepo = itinRepo;
        this.userService = userService;
    }

    @Transactional
    public Itinerary generate(ItineraryRequest req) {
        Destination d = destRepo.findById(req.getDestinationId())
                .orElseThrow(() -> new IllegalArgumentException("Destination not found"));
        User user = (req.getUserId() != null) ? userService.findById(req.getUserId()).orElse(userService.getOrCreateGuest())
                : userService.getOrCreateGuest();
        int days = req.getTravelDays();
        String plan = buildPlan(d, days);
        int dailyCost = (d.getAccommodationCost() != null ? d.getAccommodationCost() : 0)
                + (d.getFoodCost() != null ? d.getFoodCost() : 0)
                + (d.getTransportCost() != null ? d.getTransportCost() : 0);
        int total = dailyCost * days;

        Itinerary it = Itinerary.builder()
                .user(user)
                .destination(d)
                .travelDays(days)
                .totalCost(total)
                .plan(plan)
                .build();
        return itinRepo.save(it);
    }

    public List<Itinerary> forUser(Long userId) {
        if (userId == null) userId = userService.getOrCreateGuest().getId();
        return itinRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Itinerary> forDestination(Long destId) {
        return itinRepo.findByDestinationId(destId);
    }

    private String buildPlan(Destination d, int days) {
        String[] activities = {
            "Arrival, check-in and local sightseeing around " + d.getName() + ".",
            "Visit famous attractions: " + (d.getAttractions() == null ? "top spots" : d.getAttractions().split(",")[0].trim()) + ".",
            "Explore local culture, try " + (d.getLocalFood() == null ? "local cuisine" : d.getLocalFood().split(",")[0].trim()) + ".",
            "Adventure day: " + (d.getThingsToDo() == null ? "outdoor activities" : d.getThingsToDo().split(",")[0].trim()) + ".",
            "Shopping and leisure, visit local markets.",
            "Nature and wildlife exploration.",
            "Relaxation and spa, enjoy scenic views.",
            "Day trip to nearby attractions.",
            "Photography and cultural immersion.",
            "Departure and farewell."
        };
        StringBuilder sb = new StringBuilder();
        sb.append("{ \"destination\": \"").append(escape(d.getName())).append("\", \"days\": [");
        for (int i = 1; i <= days; i++) {
            String act = activities[(i - 1) % activities.length];
            int cost = (d.getAccommodationCost() != null ? d.getAccommodationCost() : 0)
                    + (d.getFoodCost() != null ? d.getFoodCost() : 0)
                    + (d.getTransportCost() != null ? d.getTransportCost() : 0);
            if (i > 1) sb.append(",");
            sb.append("{\"day\":").append(i)
              .append(",\"title\":\"Day ").append(i).append("\"")
              .append(",\"activity\":\"").append(escape(act)).append("\"")
              .append(",\"estimatedCost\":").append(cost)
              .append("}");
        }
        sb.append("]}");
        return sb.toString();
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}