package com.classroom.booking.repository;

import com.classroom.booking.entity.Booking;
import com.classroom.booking.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findByStatusOrderByCreatedAtDesc(BookingStatus status);

    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.room.id = :roomId
        AND b.bookingDate = :date
        AND b.status IN ('PENDING', 'APPROVED', 'CHECKED_IN')
        AND b.startTime < :endTime
        AND b.endTime > :startTime
    """)
    boolean existsConflict(@Param("roomId") Long roomId,
                           @Param("date") LocalDate date,
                           @Param("startTime") LocalTime startTime,
                           @Param("endTime") LocalTime endTime);

    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.room.id = :roomId
        AND b.bookingDate = :date
        AND b.status IN ('PENDING', 'APPROVED', 'CHECKED_IN')
        AND b.startTime < :endTime
        AND b.endTime > :startTime
        AND b.id <> :excludeId
    """)
    boolean existsConflictExclude(@Param("roomId") Long roomId,
                                  @Param("date") LocalDate date,
                                  @Param("startTime") LocalTime startTime,
                                  @Param("endTime") LocalTime endTime,
                                  @Param("excludeId") Long excludeId);

    @Query("SELECT b.status, COUNT(b) FROM Booking b GROUP BY b.status")
    List<Object[]> countByStatus();

    @Query("""
        SELECT b.room.name, COUNT(b) FROM Booking b
        WHERE b.status IN ('APPROVED', 'CHECKED_IN', 'COMPLETED')
        GROUP BY b.room.name ORDER BY COUNT(b) DESC
    """)
    List<Object[]> countByRoom();
}
