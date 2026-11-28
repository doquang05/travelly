package com.travel.tour.viewmodel;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Builder
public record TourScheduleVm(
        UUID id,
        OffsetDateTime departureTime,
        OffsetDateTime arrivalTime,
        BigDecimal priceAdult,
        BigDecimal priceChild,
        Integer totalSeats,
        Integer availableSeats,
        String pickupName,
        String pickupAddress,
        LocalTime pickupTime,
        String dropoffName,
        String dropoffAddress,
        LocalTime dropoffTime,
        String customerNote,
        TourScheduleTripSnapshotVm tripSnapshot
) {
    public TourScheduleVm(
            UUID id,
            OffsetDateTime departureTime,
            OffsetDateTime arrivalTime,
            BigDecimal priceAdult,
            BigDecimal priceChild,
            Integer totalSeats,
            Integer availableSeats,
            String pickupName,
            String pickupAddress,
            LocalTime pickupTime,
            String dropoffName,
            String dropoffAddress,
            LocalTime dropoffTime,
            String customerNote
    ) {
        this(id, departureTime, arrivalTime, priceAdult, priceChild, totalSeats, availableSeats,
                pickupName, pickupAddress, pickupTime, dropoffName, dropoffAddress, dropoffTime,
                customerNote, null);
    }
}
