package com.travel.tour.viewmodel;

import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record TourScheduleTripSnapshotVm(
        UUID tourId,
        String code,
        String title,
        String description,
        String duration,
        String imageUrl,
        List<ItineraryVm> itineraries,
        HotelVm hotel
) {
}
