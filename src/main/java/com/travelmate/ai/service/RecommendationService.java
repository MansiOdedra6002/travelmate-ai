package com.travelmate.ai.service;

import com.travelmate.ai.dto.PreferenceRequest;
import com.travelmate.ai.dto.RecommendationResponse;
import com.travelmate.ai.engine.RecommendationEngine;
import com.travelmate.ai.entity.Destination;
import com.travelmate.ai.entity.Recommendation;
import com.travelmate.ai.entity.User;
import com.travelmate.ai.entity.UserPreference;
import com.travelmate.ai.repository.DestinationRepository;
import com.travelmate.ai.repository.RecommendationRepository;
import com.travelmate.ai.repository.UserPreferenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class RecommendationService {
    private final DestinationRepository destinationRepo;
    private final UserPreferenceRepository prefRepo;
    private final RecommendationRepository recRepo;
    private final RecommendationEngine engine;
    private final UserService userService;

    public RecommendationService(DestinationRepository destinationRepo,
                                 UserPreferenceRepository prefRepo,
                                 RecommendationRepository recRepo,
                                 RecommendationEngine engine,
                                 UserService userService) {
        this.destinationRepo = destinationRepo;
        this.prefRepo = prefRepo;
        this.recRepo = recRepo;
        this.engine = engine;
        this.userService = userService;
    }

    @Transactional
    public List<RecommendationResponse> generate(PreferenceRequest pref) {
        // resolve user
        User user = null;
        if (pref.getUserId() != null) {
            user = userService.findById(pref.getUserId()).orElse(null);
        }
        if (user == null) user = userService.getOrCreateGuest();

        // save preference
        UserPreference up = UserPreference.builder()
                .user(user)
                .origin(pref.getOrigin())
                .budget(pref.getBudget())
                .travelDays(pref.getTravelDays())
                .travelCompanion(pref.getTravelCompanion())
                .destinationType(pref.getDestinationType())
                .weather(pref.getWeather())
                .experience(pref.getExperience())
                .distance(pref.getDistance())
                .build();
        prefRepo.save(up);

        // run engine
        List<Destination> all = destinationRepo.findAll();
        List<RecommendationResponse> results = engine.recommend(all, pref);

        // persist recommendations
        for (RecommendationResponse r : results) {
            Destination d = destinationRepo.findById(r.getDestinationId()).orElse(null);
            if (d == null) continue;
            Recommendation rec = Recommendation.builder()
                    .user(user)
                    .destination(d)
                    .score(r.getScore())
                    .explanation(r.getExplanation())
                    .build();
            recRepo.save(rec);
        }
        return results;
    }

    public List<Recommendation> history(Long userId) {
        if (userId == null) userId = userService.getOrCreateGuest().getId();
        return recRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }
}