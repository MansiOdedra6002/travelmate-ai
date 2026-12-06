package com.travelmate.ai.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationResponse {
    private Long destinationId;
    private String name;
    private String country;
    private String state;
    private String category;
    private String description;
    private String imageUrl;
    private String weather;
    private String bestTime;
    private Integer recommendedDays;
    private Integer budgetMin;
    private Integer budgetMax;
    private Integer accommodationCost;
    private Integer foodCost;
    private Integer transportCost;
    private Double latitude;
    private Double longitude;
    private Integer score;
    private String explanation;
}