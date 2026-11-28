package com.travel.tour.mapper;

import com.travel.tour.dto.CreateScheduleRequest;
import com.travel.tour.entity.TourScheduleEntity;
import com.travel.tour.viewmodel.TourScheduleVm;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = TourScheduleTripSnapshotMapper.class)
public interface TourScheduleMapper {

    @Mapping(target = "tripSnapshot", source = "tour")
    TourScheduleVm toVm(TourScheduleEntity entity);

    List<TourScheduleVm> toVmList(List<TourScheduleEntity> entities);

    @Named("toPublicVm")
    @Mapping(target = "tripSnapshot", ignore = true)
    TourScheduleVm toPublicVm(TourScheduleEntity entity);

    @Named("toPublicVmList")
    @IterableMapping(qualifiedByName = "toPublicVm")
    List<TourScheduleVm> toPublicVmList(List<TourScheduleEntity> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tour", ignore = true)
    @Mapping(target = "availableSeats", source = "totalSeats")
    @Mapping(target = "version", ignore = true)
    TourScheduleEntity toEntity(CreateScheduleRequest request);
}
