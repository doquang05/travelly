package com.travel.booking.dto;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record BookingTripSnapshot(
        UUID tourId,
        String tourCode,
        String tourTitle,
        String tourDescription,
        String duration,
        String imageUrl,
        List<ItinerarySnapshot> itineraries,
        HotelSnapshot hotel,
        OffsetDateTime departureTime,
        OffsetDateTime arrivalTime,
        String pickupName,
        String pickupAddress,
        LocalTime pickupTime,
        String dropoffName,
        String dropoffAddress,
        LocalTime dropoffTime,
        String customerNote
) {
    public record ItinerarySnapshot(UUID id, Integer dayNumber, String title, String content) {
    }

    public record HotelSnapshot(
            UUID id,
            String name,
            String address,
            Integer starRating,
            String phoneNumber,
            String description,
            List<String> images,
            List<String> amenities
    ) {
    }
}
