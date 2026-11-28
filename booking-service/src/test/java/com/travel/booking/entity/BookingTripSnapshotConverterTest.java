package com.travel.booking.entity;

import com.travel.booking.dto.BookingTripSnapshot;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BookingTripSnapshotConverterTest {

    private final BookingTripSnapshotConverter converter = new BookingTripSnapshotConverter();

    @Test
    void roundTripsSnapshotAndSupportsLegacyNullValues() {
        BookingTripSnapshot snapshot = new BookingTripSnapshot(
                UUID.randomUUID(),
                "TOUR-1",
                "Vịnh Hạ Long",
                "Mô tả",
                "3 ngày",
                "https://example.test/tour.jpg",
                List.of(new BookingTripSnapshot.ItinerarySnapshot(UUID.randomUUID(), 1, "Ngày 1", "Khởi hành")),
                new BookingTripSnapshot.HotelSnapshot(
                        UUID.randomUUID(), "Khách sạn", "Hạ Long", 4, "0123456789",
                        "Mô tả khách sạn", List.of("https://example.test/hotel.jpg"), List.of("Wi-Fi")),
                OffsetDateTime.parse("2026-09-10T08:00:00+07:00"),
                OffsetDateTime.parse("2026-09-12T18:00:00+07:00"),
                "Bến xe",
                "Địa chỉ đón",
                LocalTime.of(7, 30),
                "Khách sạn",
                "Địa chỉ trả",
                LocalTime.of(18, 0),
                "Ghi chú");

        BookingTripSnapshot restored = converter.convertToEntityAttribute(converter.convertToDatabaseColumn(snapshot));

        assertEquals(snapshot.tourTitle(), restored.tourTitle());
        assertEquals(snapshot.itineraries(), restored.itineraries());
        assertEquals(snapshot.hotel(), restored.hotel());
        assertEquals(snapshot.departureTime().toInstant(), restored.departureTime().toInstant());
        assertEquals(snapshot.arrivalTime().toInstant(), restored.arrivalTime().toInstant());
        assertEquals(snapshot.pickupTime(), restored.pickupTime());
        assertNull(converter.convertToDatabaseColumn(null));
        assertNull(converter.convertToEntityAttribute(null));
    }
}
