package com.travelmate.ai.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    @Column(length = 100)
    private String origin;

    private Integer budget;

    @Column(name = "travel_days")
    private Integer travelDays;

    @Column(name = "travel_companion", length = 50)
    private String travelCompanion; // Solo, Friends, Family, Couple

    @Column(name = "destination_type", length = 50)
    private String destinationType; // Beaches, Mountains, Historical, Adventure, Nature, Spiritual, City

    @Column(length = 50)
    private String weather; // Cold, Moderate, Warm

    @Column(length = 50)
    private String experience; // Relaxation, Adventure, Culture, Food, Shopping

    @Column(length = 50)
    private String distance; // Short, Medium, Long

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}