package com.travel.booking.service;

import com.travel.booking.dto.UpdateLocationRequest;
import com.travel.booking.constant.BookingStatus;
import com.travel.booking.entity.Booking;
import com.travel.booking.entity.BookingLocationShare;
import com.travel.booking.repository.BookingLocationShareRepository;
import com.travel.booking.repository.BookingRepository;
import com.travel.booking.viewmodel.LocationShareCreatedVm;
import com.travel.booking.viewmodel.LocationShareStatusVm;
import com.travel.booking.viewmodel.SharedTripVm;
import com.travel.common.core.exception.BusinessException;
import com.travel.common.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LocationShareService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int TOKEN_BYTES = 32;
    private static final int SHARE_HOURS = 24;
    private static final int UPDATE_INTERVAL_SECONDS = 10;

    private final BookingRepository bookingRepository;
    private final BookingLocationShareRepository shareRepository;

    @Transactional
    public LocationShareCreatedVm createShare(UUID userId, UUID bookingId) {
        Booking booking = getOwnedBooking(userId, bookingId);
        ensureShareable(booking);

        BookingLocationShare share = shareRepository.findByBooking_Id(bookingId)
                .orElseGet(() -> BookingLocationShare.builder().booking(booking).build());

        String token = generateToken();
        OffsetDateTime now = now();
        share.setTokenHash(hashToken(token));
        share.setExpiresAt(now.plusHours(SHARE_HOURS));
        share.setRevokedAt(null);
        clearLocation(share);
        shareRepository.save(share);

        return new LocationShareCreatedVm(token, share.getExpiresAt());
    }

    public LocationShareStatusVm getShareStatus(UUID userId, UUID bookingId) {
        Booking booking = getOwnedBooking(userId, bookingId);
        return shareRepository.findByBooking_Id(bookingId)
                .map(share -> new LocationShareStatusVm(
                        isActive(share) && booking.getStatus() == BookingStatus.CONFIRMED,
                        share.getExpiresAt(),
                        share.getLocationUpdatedAt()))
                .orElseGet(() -> new LocationShareStatusVm(false, null, null));
    }

    @Transactional
    public void revokeShare(UUID userId, UUID bookingId) {
        getOwnedBooking(userId, bookingId);
        shareRepository.findByBooking_Id(bookingId).ifPresent(share -> {
            share.setRevokedAt(now());
            clearLocation(share);
            shareRepository.save(share);
        });
    }

    @Transactional
    public void updateLocation(UUID userId, UUID bookingId, UpdateLocationRequest request) {
        validateCoordinates(request);
        Booking booking = getOwnedBooking(userId, bookingId);
        ensureConfirmedTrip(booking);

        BookingLocationShare share = shareRepository.findByBooking_Id(bookingId)
                .filter(this::isActive)
                .orElseThrow(() -> BusinessException.of(ErrorCode.NOT_FOUND, "Liên kết chia sẻ vị trí không còn hoạt động"));

        OffsetDateTime now = now();
        if (share.getLocationUpdatedAt() != null
                && share.getLocationUpdatedAt().plusSeconds(UPDATE_INTERVAL_SECONDS).isAfter(now)) {
            throw BusinessException.of(ErrorCode.CONFLICT, "Vị trí chỉ có thể cập nhật tối đa một lần mỗi 10 giây");
        }

        share.setLatitude(request.latitude());
        share.setLongitude(request.longitude());
        share.setAccuracyMeters(request.accuracyMeters());
        share.setLocationUpdatedAt(now);
        shareRepository.save(share);
    }

    public SharedTripVm getSharedTrip(String token) {
        if (token == null || token.isBlank()) {
            throw invalidShare();
        }
        BookingLocationShare share = shareRepository.findByTokenHash(hashToken(token))
                .filter(this::isActive)
                .orElseThrow(LocationShareService::invalidShare);
        Booking booking = share.getBooking();
        if (booking.getStatus() != BookingStatus.CONFIRMED
                || booking.getTripSnapshot() == null) {
            throw invalidShare();
        }

        SharedTripVm.SharedLocationVm location = share.getLocationUpdatedAt() == null
                ? null
                : new SharedTripVm.SharedLocationVm(
                        share.getLatitude(),
                        share.getLongitude(),
                        share.getAccuracyMeters(),
                        share.getLocationUpdatedAt());

        return new SharedTripVm(booking.getBookingCode(), booking.getTripSnapshot(), location, share.getExpiresAt());
    }

    private Booking getOwnedBooking(UUID userId, UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> BusinessException.of(ErrorCode.BOOKING_NOT_FOUND, "Không tìm thấy đơn đặt tour"));
        if (!booking.getUserId().equals(userId)) {
            throw BusinessException.of(ErrorCode.FORBIDDEN, "Bạn không có quyền truy cập đơn đặt tour này");
        }
        return booking;
    }

    private void ensureShareable(Booking booking) {
        ensureConfirmedTrip(booking);
        if (booking.getTripSnapshot().departureTime() == null
                || !booking.getTripSnapshot().departureTime().isAfter(now())) {
            throw BusinessException.of(ErrorCode.BAD_REQUEST, "Thông tin lịch khởi hành hiện không đủ để chia sẻ vị trí");
        }
    }

    private void ensureConfirmedTrip(Booking booking) {
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw BusinessException.of(ErrorCode.BAD_REQUEST, "Chỉ có thể chia sẻ vị trí cho đơn đặt tour đã xác nhận");
        }
        if (booking.getTripSnapshot() == null) {
            throw BusinessException.of(ErrorCode.BAD_REQUEST, "Thông tin lịch trình của đơn đặt tour hiện không đầy đủ");
        }
    }

    private void validateCoordinates(UpdateLocationRequest request) {
        if (request.latitude() == null || !Double.isFinite(request.latitude())
                || request.latitude() < -90 || request.latitude() > 90
                || request.longitude() == null || !Double.isFinite(request.longitude())
                || request.longitude() < -180 || request.longitude() > 180) {
            throw BusinessException.of(ErrorCode.BAD_REQUEST, "Tọa độ vị trí không hợp lệ");
        }
        if (request.accuracyMeters() != null
                && (!Double.isFinite(request.accuracyMeters())
                || request.accuracyMeters() < 0 || request.accuracyMeters() > 5000)) {
            throw BusinessException.of(ErrorCode.BAD_REQUEST, "Độ chính xác vị trí phải nằm trong khoảng 0–5000 mét");
        }
    }

    private boolean isActive(BookingLocationShare share) {
        return share.getRevokedAt() == null && share.getExpiresAt() != null && share.getExpiresAt().isAfter(now());
    }

    private static void clearLocation(BookingLocationShare share) {
        share.setLatitude(null);
        share.setLongitude(null);
        share.setAccuracyMeters(null);
        share.setLocationUpdatedAt(null);
    }

    private static String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }

    private static BusinessException invalidShare() {
        return BusinessException.of(ErrorCode.NOT_FOUND, "Liên kết chia sẻ không hợp lệ, đã hết hạn hoặc đã bị thu hồi");
    }

    private static OffsetDateTime now() {
        return OffsetDateTime.now(ZoneOffset.UTC);
    }
}
