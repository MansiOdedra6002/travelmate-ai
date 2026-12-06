package com.travelmate.ai.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItineraryRequest {
    private Long userId;
    @NotNull
    private Long destinationId;
    @NotNull
    @Min(1) @Max(30)
    private Integer travelDays;
}