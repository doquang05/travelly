package com.travel.tour.viewmodel;

import lombok.Builder;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Builder
public record HotelVm(
        UUID id,
        String name,
        String address,
        Integer starRating,
        String phoneNumber,
        String description,
        List<String> images,
        List<String> amenities,
        Boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
