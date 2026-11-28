package com.travel.tour.mapper;

import com.travel.tour.entity.TourEntity;
import com.travel.tour.viewmodel.TourScheduleTripSnapshotVm;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = {ItineraryMapper.class, HotelMapper.class})
public interface TourScheduleTripSnapshotMapper {

    @Mapping(target = "tourId", source = "id")
    @Mapping(target = "imageUrl", expression = "java(resolveImageUrl(tour))")
    @Mapping(target = "hotel", source = "hotel", qualifiedByName = "toActiveVm")
    TourScheduleTripSnapshotVm toVm(TourEntity tour);

    @Named("resolveImageUrl")
    default String resolveImageUrl(TourEntity tour) {
        if (tour == null) {
            return null;
        }
        if (tour.getImageUrl() != null && !tour.getImageUrl().isBlank()) {
            return tour.getImageUrl();
        }
        if (tour.getImages() != null) {
            for (var image : tour.getImages()) {
                if (image != null && Boolean.TRUE.equals(image.getIsPrimary())
                        && image.getImageUrl() != null && !image.getImageUrl().isBlank()) {
                    return image.getImageUrl();
                }
            }
            for (var image : tour.getImages()) {
                if (image != null && image.getImageUrl() != null && !image.getImageUrl().isBlank()) {
                    return image.getImageUrl();
                }
            }
        }
        if (tour.getDestinations() != null) {
            for (var destination : tour.getDestinations()) {
                if (destination != null && destination.getImageUrl() != null
                        && !destination.getImageUrl().isBlank()) {
                    return destination.getImageUrl();
                }
            }
        }
        return null;
    }
}
