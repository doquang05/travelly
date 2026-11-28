package com.travel.booking.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record UpdateLocationRequest(
        @NotNull
        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        Double latitude,
        @NotNull
        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        Double longitude,
        @DecimalMin("0.0")
        @DecimalMax("5000.0")
        Double accuracyMeters
) {
}
