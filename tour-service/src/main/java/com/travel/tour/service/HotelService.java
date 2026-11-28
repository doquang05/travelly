package com.travel.tour.service;

import com.travel.tour.dto.HotelRequest;
import com.travel.tour.viewmodel.HotelVm;

import java.util.List;
import java.util.UUID;

public interface HotelService {

    List<HotelVm> listPublic(String keyword);

    List<HotelVm> listAll(String keyword);

    HotelVm getPublic(UUID id);

    HotelVm getById(UUID id);

    HotelVm create(HotelRequest request);

    HotelVm update(UUID id, HotelRequest request);

    HotelVm deactivate(UUID id);
}
