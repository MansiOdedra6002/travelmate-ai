package com.travelmate.ai.repository;

import com.travelmate.ai.entity.Itinerary;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItineraryRepository extends JpaRepository<Itinerary, Long> {
    List<Itinerary> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Itinerary> findByDestinationId(Long destinationId);
}