package com.classroom.booking.repository;

import com.classroom.booking.entity.Room;
import com.classroom.booking.enums.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByStatus(RoomStatus status);

    @Query("""
        SELECT r FROM Room r WHERE r.status = 'AVAILABLE'
        AND r.id NOT IN (
            SELECT b.room.id FROM Booking b
            WHERE b.bookingDate = :date
            AND b.status IN ('APPROVED', 'CHECKED_IN')
            AND b.startTime < :endTime
            AND b.endTime > :startTime
        )
    """)
    List<Room> findAvailableRooms(@Param("date") LocalDate date,
                                   @Param("startTime") LocalTime startTime,
                                   @Param("endTime") LocalTime endTime);
}
