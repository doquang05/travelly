package com.travel.booking.viewmodel;

import com.travel.booking.constant.BookingStatus;
import com.travel.booking.dto.BookingTripSnapshot;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Builder
public record BookingDetailVm(
        UUID bookingId,
        String bookingCode,
        UUID userId,
        UUID tourScheduleId,
        BigDecimal totalAmount,
        BookingStatus status,
        List<BookingPassengerVm> passengers,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        BookingTripSnapshot tripSnapshot
) {
    public BookingDetailVm(
            UUID bookingId,
            String bookingCode,
            UUID userId,
            UUID tourScheduleId,
            BigDecimal totalAmount,
            BookingStatus status,
            List<BookingPassengerVm> passengers,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
        this(bookingId, bookingCode, userId, tourScheduleId, totalAmount, status,
                passengers, createdAt, updatedAt, null);
    }
}
