package com.travel.booking.client.dto;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record TourScheduleResponse(
        UUID id,
        BigDecimal priceAdult,
        BigDecimal priceChild,
        Integer availableSeats,
        OffsetDateTime departureTime,
        OffsetDateTime arrivalTime,
        String pickupName,
        String pickupAddress,
        LocalTime pickupTime,
        String dropoffName,
        String dropoffAddress,
        LocalTime dropoffTime,
        String customerNote,
        TourTripSnapshotResponse tripSnapshot
) {
    public TourScheduleResponse(
            UUID id,
            BigDecimal priceAdult,
            BigDecimal priceChild,
            Integer availableSeats
    ) {
        this(id, priceAdult, priceChild, availableSeats, null, null, null, null, null,
                null, null, null, null, null);
    }

    public record TourTripSnapshotResponse(
            UUID tourId,
            String code,
            String title,
            String description,
            String duration,
            String imageUrl,
            List<ItinerarySnapshotResponse> itineraries,
            HotelSnapshotResponse hotel
    ) {
    }

    public record ItinerarySnapshotResponse(UUID id, Integer dayNumber, String title, String content) {
    }

    public record HotelSnapshotResponse(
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
