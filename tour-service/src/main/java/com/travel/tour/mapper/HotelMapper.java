package com.travel.tour.mapper;

import com.travel.tour.entity.HotelEntity;
import com.travel.tour.viewmodel.HotelVm;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface HotelMapper {

    HotelVm toVm(HotelEntity entity);

    @Named("toActiveVm")
    default HotelVm toActiveVm(HotelEntity entity) {
        return entity == null || !Boolean.TRUE.equals(entity.getActive()) ? null : toVm(entity);
    }
}
