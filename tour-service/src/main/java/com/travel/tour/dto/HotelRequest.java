package com.travel.tour.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record HotelRequest(
        @NotBlank(message = "Tên khách sạn không được để trống")
        @Size(max = 200)
        String name,

        @NotBlank(message = "Địa chỉ không được để trống")
        @Size(max = 500)
        String address,

        @NotNull(message = "Hạng sao không được để trống")
        @Min(value = 2, message = "Hạng sao phải từ 2 đến 5")
        @Max(value = 5, message = "Hạng sao phải từ 2 đến 5")
        Integer starRating,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^[0-9+() .-]{7,30}$", message = "Số điện thoại không hợp lệ")
        String phoneNumber,

        @Size(max = 5000)
        String description,

        List<@NotBlank @Size(max = 1000) String> images,

        List<@NotBlank @Size(max = 150) String> amenities
) {
}
