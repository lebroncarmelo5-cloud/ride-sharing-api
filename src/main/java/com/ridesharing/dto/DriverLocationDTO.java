// DriverLocationDTO.java — driver sends their location
package com.ridesharing.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DriverLocationDTO {
    @NotNull private Double lat;
    @NotNull private Double lng;
}