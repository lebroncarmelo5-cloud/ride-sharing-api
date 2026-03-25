package com.ridesharing.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data  // Lombok: @Getter + @Setter + @ToString + @EqualsAndHashCode
public class RideRequestDTO {

    @NotNull(message = "Rider ID is required")
    private Long riderId;

    @NotNull
    private Double pickupLat;

    @NotNull
    private Double pickupLng;

    @NotNull
    private Double dropoffLat;

    @NotNull
    private Double dropoffLng;
}


