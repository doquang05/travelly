package com.travel.tour.repository;

import com.travel.tour.entity.HotelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HotelRepository extends JpaRepository<HotelEntity, UUID> {

    List<HotelEntity> findByActiveTrueOrderByNameAsc();

    List<HotelEntity> findByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc(String name);

    List<HotelEntity> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
}
