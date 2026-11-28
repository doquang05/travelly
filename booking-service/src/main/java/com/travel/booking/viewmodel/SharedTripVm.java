package com.travel.booking.viewmodel;

import com.travel.booking.dto.BookingTripSnapshot;

import java.time.OffsetDateTime;

public record SharedTripVm(
        String bookingCode,
        BookingTripSnapshot tripSnapshot,
        SharedLocationVm currentLocation,
        OffsetDateTime expiresAt
) {
    public record SharedLocationVm(
            Double latitude,
            Double longitude,
            Double accuracyMeters,
            OffsetDateTime updatedAt
    ) {
    }
}
