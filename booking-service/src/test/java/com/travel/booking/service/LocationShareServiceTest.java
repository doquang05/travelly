package com.travel.booking.service;

import com.travel.booking.constant.BookingStatus;
import com.travel.booking.dto.BookingTripSnapshot;
import com.travel.booking.dto.UpdateLocationRequest;
import com.travel.booking.entity.Booking;
import com.travel.booking.entity.BookingLocationShare;
import com.travel.booking.repository.BookingLocationShareRepository;
import com.travel.booking.repository.BookingRepository;
import com.travel.booking.viewmodel.LocationShareCreatedVm;
import com.travel.common.core.exception.BusinessException;
import com.travel.common.core.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationShareServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private BookingLocationShareRepository shareRepository;

    @InjectMocks
    private LocationShareService locationShareService;

    private UUID userId;
    private UUID bookingId;
    private Booking booking;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        bookingId = UUID.randomUUID();
        booking = Booking.builder()
                .id(bookingId)
                .userId(userId)
                .bookingCode("BK-TRIP-1")
                .status(BookingStatus.CONFIRMED)
                .tripSnapshot(new BookingTripSnapshot(
                        UUID.randomUUID(), "TOUR-1", "Hành trình", null, "2 ngày", null,
                        null, null, OffsetDateTime.now(ZoneOffset.UTC).plusDays(1),
                        OffsetDateTime.now(ZoneOffset.UTC).plusDays(2), "Điểm đón", "Địa chỉ đón",
                        null, "Điểm trả", "Địa chỉ trả", null, null))
                .build();
    }

    @Test
    void createSharePersistsOnlyTokenHashAndSetsExpiry() {
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(shareRepository.findByBooking_Id(bookingId)).thenReturn(Optional.empty());
        when(shareRepository.save(any(BookingLocationShare.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LocationShareCreatedVm created = locationShareService.createShare(userId, bookingId);

        ArgumentCaptor<BookingLocationShare> captor = ArgumentCaptor.forClass(BookingLocationShare.class);
        verify(shareRepository).save(captor.capture());
        BookingLocationShare persisted = captor.getValue();
        assertEquals(43, created.token().length());
        assertNotEquals(created.token(), persisted.getTokenHash());
        assertEquals(64, persisted.getTokenHash().length());
        assertTrue(created.expiresAt().isAfter(OffsetDateTime.now(ZoneOffset.UTC).plusHours(23)));
        assertNull(persisted.getLatitude());
        assertNull(persisted.getLongitude());
    }

    @Test
    void createShareRejectsBookingsOwnedByAnotherUser() {
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        assertEquals(ErrorCode.FORBIDDEN, assertThrows(BusinessException.class,
                () -> locationShareService.createShare(UUID.randomUUID(), bookingId)).getErrorCode());
        verifyNoInteractions(shareRepository);
    }

    @Test
    void updateRejectsCoordinatesOutsideValidRange() {
        assertEquals(ErrorCode.BAD_REQUEST, assertThrows(BusinessException.class,
                () -> locationShareService.updateLocation(userId, bookingId, new UpdateLocationRequest(91.0, 0.0, 5.0)))
                .getErrorCode());
        verify(shareRepository, never()).save(any());
    }

    @Test
    void updateThrottlesLocationWrites() {
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        BookingLocationShare activeShare = BookingLocationShare.builder()
                .booking(booking)
                .tokenHash("0".repeat(64))
                .expiresAt(OffsetDateTime.now(ZoneOffset.UTC).plusHours(1))
                .locationUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC).minusSeconds(2))
                .build();
        when(shareRepository.findByBooking_Id(bookingId)).thenReturn(Optional.of(activeShare));

        assertEquals(ErrorCode.CONFLICT, assertThrows(BusinessException.class,
                () -> locationShareService.updateLocation(userId, bookingId,
                        new UpdateLocationRequest(10.0, 106.0, 8.0))).getErrorCode());
        verify(shareRepository, never()).save(any());
    }

    @Test
    void publicShareLookupUsesHashedTokenAndExposesOnlyTripData() {
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(shareRepository.findByBooking_Id(bookingId)).thenReturn(Optional.empty());
        when(shareRepository.save(any(BookingLocationShare.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        LocationShareCreatedVm created = locationShareService.createShare(userId, bookingId);
        ArgumentCaptor<BookingLocationShare> captor = ArgumentCaptor.forClass(BookingLocationShare.class);
        verify(shareRepository).save(captor.capture());
        BookingLocationShare savedShare = captor.getValue();
        when(shareRepository.findByTokenHash(anyString())).thenReturn(Optional.of(savedShare));

        var sharedTrip = locationShareService.getSharedTrip(created.token());

        verify(shareRepository).findByTokenHash(savedShare.getTokenHash());
        assertEquals(booking.getBookingCode(), sharedTrip.bookingCode());
        assertEquals(booking.getTripSnapshot(), sharedTrip.tripSnapshot());
        assertNull(sharedTrip.currentLocation());
    }

    @Test
    void revokeClearsLocationAndMakesTokenUnusable() {
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        BookingLocationShare activeShare = BookingLocationShare.builder()
                .booking(booking)
                .tokenHash("0".repeat(64))
                .expiresAt(OffsetDateTime.now(ZoneOffset.UTC).plusHours(1))
                .latitude(10.0)
                .longitude(106.0)
                .accuracyMeters(12.0)
                .locationUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
        when(shareRepository.findByBooking_Id(bookingId)).thenReturn(Optional.of(activeShare));
        when(shareRepository.save(activeShare)).thenReturn(activeShare);

        locationShareService.revokeShare(userId, bookingId);

        assertNotNull(activeShare.getRevokedAt());
        assertNull(activeShare.getLatitude());
        assertNull(activeShare.getLongitude());
        assertNull(activeShare.getLocationUpdatedAt());
        when(shareRepository.findByTokenHash(anyString())).thenReturn(Optional.of(activeShare));
        assertEquals(ErrorCode.NOT_FOUND, assertThrows(BusinessException.class,
                () -> locationShareService.getSharedTrip("revoked-token")).getErrorCode());
    }

    @Test
    void publicShareRejectsExpiredToken() {
        BookingLocationShare expiredShare = BookingLocationShare.builder()
                .booking(booking)
                .tokenHash("0".repeat(64))
                .expiresAt(OffsetDateTime.now(ZoneOffset.UTC).minusSeconds(1))
                .build();
        when(shareRepository.findByTokenHash(anyString())).thenReturn(Optional.of(expiredShare));

        assertEquals(ErrorCode.NOT_FOUND, assertThrows(BusinessException.class,
                () -> locationShareService.getSharedTrip("expired-token")).getErrorCode());
    }
}
