package com.travel.booking.viewmodel;

import java.time.OffsetDateTime;

public record LocationShareStatusVm(
        boolean active,
        OffsetDateTime expiresAt,
        OffsetDateTime locationUpdatedAt
) {
}
