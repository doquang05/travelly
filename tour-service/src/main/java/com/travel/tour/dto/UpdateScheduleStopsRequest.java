package com.travel.tour.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record UpdateScheduleStopsRequest(
        @NotBlank(message = "Tên điểm đón không được để trống")
        @Size(max = 200)
        String pickupName,

        @NotBlank(message = "Địa chỉ điểm đón không được để trống")
        @Size(max = 500)
        String pickupAddress,

        @NotNull(message = "Giờ đón không được để trống")
        LocalTime pickupTime,

        @NotBlank(message = "Tên điểm trả không được để trống")
        @Size(max = 200)
        String dropoffName,

        @NotBlank(message = "Địa chỉ điểm trả không được để trống")
        @Size(max = 500)
        String dropoffAddress,

        @NotNull(message = "Giờ trả dự kiến không được để trống")
        LocalTime dropoffTime,

        @Size(max = 1000)
        String customerNote
) {
}
