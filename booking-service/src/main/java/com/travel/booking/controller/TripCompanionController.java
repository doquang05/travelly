package com.travel.booking.controller;

import com.travel.booking.dto.UpdateLocationRequest;
import com.travel.booking.service.LocationShareService;
import com.travel.booking.viewmodel.LocationShareCreatedVm;
import com.travel.booking.viewmodel.LocationShareStatusVm;
import com.travel.booking.viewmodel.SharedTripVm;
import com.travel.common.core.dto.ApiResponse;
import com.travel.common.core.exception.BusinessException;
import com.travel.common.core.exception.ErrorCode;
import com.travel.common.security.context.UserContext;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class TripCompanionController {

    private final LocationShareService locationShareService;

    @PostMapping("/{bookingId}/location-share")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('TOURIST', 'GUIDE', 'ADMIN')")
    public ApiResponse<LocationShareCreatedVm> createShare(@PathVariable UUID bookingId) {
        return ApiResponse.ok(
                locationShareService.createShare(getCurrentUserId(), bookingId),
                "Đã tạo liên kết chia sẻ vị trí");
    }

    @GetMapping("/{bookingId}/location-share")
    @PreAuthorize("hasAnyRole('TOURIST', 'GUIDE', 'ADMIN')")
    public ApiResponse<LocationShareStatusVm> getShareStatus(@PathVariable UUID bookingId) {
        return ApiResponse.ok(
                locationShareService.getShareStatus(getCurrentUserId(), bookingId),
                "Lấy trạng thái chia sẻ vị trí thành công");
    }

    @DeleteMapping("/{bookingId}/location-share")
    @PreAuthorize("hasAnyRole('TOURIST', 'GUIDE', 'ADMIN')")
    public ApiResponse<Void> revokeShare(@PathVariable UUID bookingId) {
        locationShareService.revokeShare(getCurrentUserId(), bookingId);
        return ApiResponse.ok(null, "Đã thu hồi liên kết chia sẻ vị trí");
    }

    @PutMapping("/{bookingId}/location")
    @PreAuthorize("hasAnyRole('TOURIST', 'GUIDE', 'ADMIN')")
    public ApiResponse<Void> updateLocation(
            @PathVariable UUID bookingId,
            @Valid @RequestBody UpdateLocationRequest request
    ) {
        locationShareService.updateLocation(getCurrentUserId(), bookingId, request);
        return ApiResponse.ok(null, "Đã cập nhật vị trí");
    }

    @GetMapping("/location-share")
    public ApiResponse<SharedTripVm> getSharedTrip(
            @RequestHeader("X-Trip-Share-Token") @NotBlank String token
    ) {
        return ApiResponse.ok(locationShareService.getSharedTrip(token), "Lấy thông tin chia sẻ hành trình thành công");
    }

    private UUID getCurrentUserId() {
        String userId = UserContext.getUserId();
        if (userId == null || userId.isBlank()) {
            throw BusinessException.of(ErrorCode.UNAUTHORIZED, "Thiếu thông tin người dùng xác thực");
        }
        try {
            return UUID.fromString(userId);
        } catch (IllegalArgumentException e) {
            throw BusinessException.of(ErrorCode.BAD_REQUEST, "Định dạng người dùng xác thực không hợp lệ");
        }
    }
}
