package com.travelmate.ai.repository;

import com.travelmate.ai.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    List<Recommendation> findByUserIdOrderByScoreDesc(Long userId);
    List<Recommendation> findByUserIdOrderByCreatedAtDesc(Long userId);
}