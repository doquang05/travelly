package com.travel.booking.viewmodel;

import java.time.OffsetDateTime;

public record LocationShareCreatedVm(String token, OffsetDateTime expiresAt) {
}
