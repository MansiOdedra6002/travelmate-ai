package com.travelmate.ai.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "destinations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Destination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 100)
    private String country;

    @Column(length = 100)
    private String state;

    @Column(length = 50)
    private String category; // Beaches, Mountains, Historical, Adventure, Nature, Spiritual, City

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String highlights;

    @Column(columnDefinition = "TEXT")
    private String attractions;

    @Column(columnDefinition = "TEXT")
    private String thingsToDo;

    @Column(columnDefinition = "TEXT")
    private String localFood;

    @Column(length = 100)
    private String bestTime;

    @Column(length = 50)
    private String weather; // Cold, Moderate, Warm

    @Column(name = "recommended_days")
    private Integer recommendedDays;

    @Column(name = "budget_min")
    private Integer budgetMin;

    @Column(name = "budget_max")
    private Integer budgetMax;

    @Column(name = "accommodation_cost")
    private Integer accommodationCost;

    @Column(name = "food_cost")
    private Integer foodCost;

    @Column(name = "transport_cost")
    private Integer transportCost;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    private Double latitude;
    private Double longitude;

    @Column(columnDefinition = "TEXT")
    private String tips;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}