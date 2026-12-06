package com.travelmate.ai.service;

import com.travelmate.ai.entity.Destination;
import com.travelmate.ai.repository.DestinationRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class DestinationService {
    private final DestinationRepository repo;

    public DestinationService(DestinationRepository repo) {
        this.repo = repo;
    }

    public List<Destination> findAll() { return repo.findAll(); }

    public Optional<Destination> findById(Long id) { return repo.findById(id); }

    public List<Destination> search(String keyword, String category, String weather, Integer maxBudget) {
        return repo.search(
                (keyword == null || keyword.isBlank()) ? null : keyword,
                (category == null || category.isBlank() || category.equalsIgnoreCase("All")) ? null : category,
                (weather == null || weather.isBlank() || weather.equalsIgnoreCase("All")) ? null : weather,
                maxBudget);
    }

    public List<Destination> byCategory(String category) {
        if (category == null || category.isBlank() || category.equalsIgnoreCase("All")) return repo.findAll();
        return repo.findByCategoryIgnoreCase(category);
    }

    public List<Destination> popular() {
        return repo.findTop10ByOrderByBudgetMinAsc();
    }
}