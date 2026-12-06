package com.travelmate.ai.repository;

import com.travelmate.ai.entity.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DestinationRepository extends JpaRepository<Destination, Long> {

    List<Destination> findByCategoryIgnoreCase(String category);

    List<Destination> findByWeatherIgnoreCase(String weather);

    @Query("SELECT d FROM Destination d WHERE " +
            "(:keyword IS NULL OR LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(d.state) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(d.country) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(d.category) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:category IS NULL OR LOWER(d.category) = LOWER(:category)) " +
            "AND (:weather IS NULL OR LOWER(d.weather) = LOWER(:weather)) " +
            "AND (:maxBudget IS NULL OR d.budgetMin <= :maxBudget)")
    List<Destination> search(@Param("keyword") String keyword,
                             @Param("category") String category,
                             @Param("weather") String weather,
                             @Param("maxBudget") Integer maxBudget);

    List<Destination> findTop10ByOrderByBudgetMinAsc();
}