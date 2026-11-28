package com.travel.tour.service.impl;

import com.travel.tour.entity.HotelEntity;
import com.travel.tour.repository.HotelRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HotelServiceImplTest {

    @Mock
    private HotelRepository hotelRepository;

    @InjectMocks
    private HotelServiceImpl hotelService;

    @Test
    void deactivate_marksHotelInactiveWithoutDeletingIt() {
        UUID id = UUID.randomUUID();
        HotelEntity hotel = HotelEntity.builder().id(id).name("Khách sạn").active(true).build();
        when(hotelRepository.findById(id)).thenReturn(Optional.of(hotel));
        when(hotelRepository.save(hotel)).thenReturn(hotel);

        var result = hotelService.deactivate(id);

        assertThat(result.active()).isFalse();
        verify(hotelRepository).save(hotel);
    }
}
