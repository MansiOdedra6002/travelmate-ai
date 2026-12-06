package com.travelmate.ai.repository;

import com.travelmate.ai.entity.SavedDestination;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SavedDestinationRepository extends JpaRepository<SavedDestination, Long> {
    List<SavedDestination> findByUserIdOrderBySavedAtDesc(Long userId);
    Optional<SavedDestination> findByUserIdAndDestinationId(Long userId, Long destinationId);
    void deleteByUserIdAndDestinationId(Long userId, Long destinationId);
}