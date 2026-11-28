package com.travel.booking.service;

import com.travel.booking.repository.BookingLocationShareRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Slf4j
@Component
@RequiredArgsConstructor
public class LocationShareCleanupScheduler {

    private final BookingLocationShareRepository shareRepository;

    @Scheduled(fixedDelay = 600000)
    @Transactional
    public void deleteExpiredShares() {
        int deleted = shareRepository.deleteExpiredOrRevoked(OffsetDateTime.now(ZoneOffset.UTC));
        if (deleted > 0) {
            log.info("Đã xóa {} bản ghi chia sẻ vị trí hết hạn hoặc đã thu hồi", deleted);
        }
    }
}
