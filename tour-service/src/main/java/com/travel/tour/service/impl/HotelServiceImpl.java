package com.travel.tour.service.impl;

import com.travel.common.core.exception.BusinessException;
import com.travel.common.core.exception.ErrorCode;
import com.travel.tour.dto.HotelRequest;
import com.travel.tour.entity.HotelEntity;
import com.travel.tour.repository.HotelRepository;
import com.travel.tour.service.HotelService;
import com.travel.tour.viewmodel.HotelVm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;

    @Override
    @Transactional(readOnly = true)
    public List<HotelVm> listPublic(String keyword) {
        List<HotelEntity> hotels = keyword == null || keyword.isBlank()
                ? hotelRepository.findByActiveTrueOrderByNameAsc()
                : hotelRepository.findByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc(keyword.trim());
        return hotels.stream().map(this::toVm).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelVm> listAll(String keyword) {
        List<HotelEntity> hotels = keyword == null || keyword.isBlank()
                ? hotelRepository.findByNameContainingIgnoreCaseOrderByNameAsc("")
                : hotelRepository.findByNameContainingIgnoreCaseOrderByNameAsc(keyword.trim());
        return hotels.stream().map(this::toVm).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HotelVm getPublic(UUID id) {
        HotelEntity hotel = findById(id);
        if (!Boolean.TRUE.equals(hotel.getActive())) {
            throw BusinessException.of(ErrorCode.NOT_FOUND, "Không tìm thấy khách sạn đang hoạt động");
        }
        return toVm(hotel);
    }

    @Override
    @Transactional(readOnly = true)
    public HotelVm getById(UUID id) {
        return toVm(findById(id));
    }

    @Override
    @Transactional
    public HotelVm create(HotelRequest request) {
        HotelEntity hotel = new HotelEntity();
        apply(hotel, request);
        hotel.setActive(true);
        return toVm(hotelRepository.save(hotel));
    }

    @Override
    @Transactional
    public HotelVm update(UUID id, HotelRequest request) {
        HotelEntity hotel = findById(id);
        apply(hotel, request);
        return toVm(hotelRepository.save(hotel));
    }

    @Override
    @Transactional
    public HotelVm deactivate(UUID id) {
        HotelEntity hotel = findById(id);
        hotel.setActive(false);
        return toVm(hotelRepository.save(hotel));
    }

    private HotelEntity findById(UUID id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(ErrorCode.NOT_FOUND, "Không tìm thấy khách sạn: " + id));
    }

    private void apply(HotelEntity hotel, HotelRequest request) {
        hotel.setName(request.name().trim());
        hotel.setAddress(request.address().trim());
        hotel.setStarRating(request.starRating());
        hotel.setPhoneNumber(request.phoneNumber().trim());
        hotel.setDescription(request.description());
        hotel.setImages(request.images() == null ? List.of() : request.images().stream().map(String::trim).toList());
        hotel.setAmenities(request.amenities() == null ? List.of() : request.amenities().stream().map(String::trim).toList());
    }

    private HotelVm toVm(HotelEntity hotel) {
        return HotelVm.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .address(hotel.getAddress())
                .starRating(hotel.getStarRating())
                .phoneNumber(hotel.getPhoneNumber())
                .description(hotel.getDescription())
                .images(List.copyOf(hotel.getImages()))
                .amenities(List.copyOf(hotel.getAmenities()))
                .active(hotel.getActive())
                .createdAt(hotel.getCreatedAt())
                .updatedAt(hotel.getUpdatedAt())
                .build();
    }
}
