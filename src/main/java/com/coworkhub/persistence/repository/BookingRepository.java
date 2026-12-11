package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.*;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByRoomId(Long roomId);
    boolean existsByIdAndMemberId(Long id, Long memberId);

    @Query("select distinct b.room.id from Booking b where b.room.location.id = :locationId and b.status in :statuses and b.startTime < :end and b.endTime > :start")
    Set<Long> findOccupiedRoomIds(@Param("locationId") Long locationId, @Param("statuses") Collection<BookingStatus> statuses,
                                 @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    boolean existsByMemberId(Long memberId);

    boolean existsByRoomIdAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
            Long roomId, Collection<BookingStatus> statuses, LocalDateTime end, LocalDateTime start);

    long countByMemberIdAndStatusInAndStartTimeGreaterThan(
            Long memberId, Collection<BookingStatus> statuses, LocalDateTime now);

    @EntityGraph(attributePaths = {"room", "member", "items", "items.additionalService"})
    List<Booking> findByMemberIdAndStartTimeGreaterThanEqualAndStartTimeLessThan(
            Long memberId, LocalDateTime start, LocalDateTime end);

    @EntityGraph(attributePaths = {"room", "member", "items", "items.additionalService"})
    List<Booking> findByMemberId(Long memberId);

    @EntityGraph(attributePaths = {"room", "member", "items", "items.additionalService"})
    List<Booking> findByRoomIdAndStartTimeGreaterThanEqualAndStartTimeLessThan(
            Long roomId, LocalDateTime start, LocalDateTime end);

    @EntityGraph(attributePaths = {"room", "member", "items", "items.additionalService"})
    List<Booking> findByStatus(BookingStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> lockById(@Param("id") Long id);
}


