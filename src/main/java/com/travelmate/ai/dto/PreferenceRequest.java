package com.travelmate.ai.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferenceRequest {
    private Long userId;

    @NotBlank(message = "Origin is required")
    private String origin;

    @NotNull(message = "Budget is required")
    @Min(value = 0, message = "Budget must be non-negative")
    private Integer budget;

    @NotNull(message = "Travel days is required")
    @Min(value = 1, message = "Travel days must be at least 1")
    @Max(value = 30, message = "Travel days cannot exceed 30")
    private Integer travelDays;

    @NotBlank(message = "Travel companion is required")
    private String travelCompanion;

    @NotBlank(message = "Destination type is required")
    private String destinationType;

    @NotBlank(message = "Weather preference is required")
    private String weather;

    @NotBlank(message = "Experience preference is required")
    private String experience;

    private String distance;
}