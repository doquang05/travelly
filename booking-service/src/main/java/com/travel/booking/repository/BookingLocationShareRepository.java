package com.travel.booking.repository;

import com.travel.booking.entity.BookingLocationShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookingLocationShareRepository extends JpaRepository<BookingLocationShare, UUID> {

    Optional<BookingLocationShare> findByBooking_Id(UUID bookingId);

    Optional<BookingLocationShare> findByTokenHash(String tokenHash);

    @Modifying
    @Query("""
            DELETE FROM BookingLocationShare share
            WHERE share.expiresAt <= :now
               OR (share.revokedAt IS NOT NULL AND share.revokedAt <= :now)
            """)
    int deleteExpiredOrRevoked(@Param("now") OffsetDateTime now);
}
