package com.travel.booking.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travel.booking.dto.BookingTripSnapshot;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class BookingTripSnapshotConverter implements AttributeConverter<BookingTripSnapshot, String> {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().findAndRegisterModules();

    @Override
    public String convertToDatabaseColumn(BookingTripSnapshot snapshot) {
        if (snapshot == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(snapshot);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to serialize booking trip snapshot", e);
        }
    }

    @Override
    public BookingTripSnapshot convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(value, BookingTripSnapshot.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to deserialize booking trip snapshot", e);
        }
    }
}
