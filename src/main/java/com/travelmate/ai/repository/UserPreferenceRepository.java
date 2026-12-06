package com.travelmate.ai.repository;

import com.travelmate.ai.entity.UserPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserPreferenceRepository extends JpaRepository<UserPreference, Long> {
    List<UserPreference> findByUserIdOrderByCreatedAtDesc(Long userId);
}