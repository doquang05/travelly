package com.travel.tour.controller;

import com.travel.common.core.dto.ApiResponse;
import com.travel.tour.dto.HotelRequest;
import com.travel.tour.service.HotelService;
import com.travel.tour.viewmodel.HotelVm;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    @GetMapping
    public ApiResponse<List<HotelVm>> listPublic(@RequestParam(required = false) String keyword) {
        return ApiResponse.ok(hotelService.listPublic(keyword), "Lấy danh sách khách sạn thành công");
    }

    @GetMapping("/{id}")
    public ApiResponse<HotelVm> getPublic(@PathVariable UUID id) {
        return ApiResponse.ok(hotelService.getPublic(id), "Lấy thông tin khách sạn thành công");
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<HotelVm>> listAll(@RequestParam(required = false) String keyword) {
        return ApiResponse.ok(hotelService.listAll(keyword), "Lấy danh sách khách sạn thành công");
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<HotelVm> getById(@PathVariable UUID id) {
        return ApiResponse.ok(hotelService.getById(id), "Lấy thông tin khách sạn thành công");
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<HotelVm> create(@Valid @RequestBody HotelRequest request) {
        return ApiResponse.ok(hotelService.create(request), "Tạo khách sạn thành công");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<HotelVm> update(@PathVariable UUID id, @Valid @RequestBody HotelRequest request) {
        return ApiResponse.ok(hotelService.update(id, request), "Cập nhật khách sạn thành công");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<HotelVm> deactivate(@PathVariable UUID id) {
        return ApiResponse.ok(hotelService.deactivate(id), "Đã ngừng hoạt động khách sạn");
    }
}
