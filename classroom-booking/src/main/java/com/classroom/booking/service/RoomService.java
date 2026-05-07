package com.classroom.booking.service;

import com.classroom.booking.dto.RoomRequest;
import com.classroom.booking.entity.Room;
import com.classroom.booking.enums.RoomStatus;
import com.classroom.booking.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    public List<Room> searchAvailable(LocalDate date, LocalTime startTime, LocalTime endTime) {
        if (date == null || startTime == null || endTime == null) {
            return roomRepository.findByStatus(RoomStatus.AVAILABLE);
        }
        return roomRepository.findAvailableRooms(date, startTime, endTime);
    }

    public List<Room> getAll() {
        return roomRepository.findAll();
    }

    public Room add(RoomRequest req) {
        Room room = Room.builder()
                .name(req.getName())
                .building(req.getBuilding())
                .floor(req.getFloor())
                .capacity(req.getCapacity() != null ? req.getCapacity() : 0)
                .equipment(req.getEquipment())
                .status(req.getStatus() != null ? RoomStatus.valueOf(req.getStatus()) : RoomStatus.AVAILABLE)
                .build();
        return roomRepository.save(room);
    }

    public Room update(Long id, RoomRequest req) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("教室不存在"));
        if (req.getName() != null) room.setName(req.getName());
        if (req.getBuilding() != null) room.setBuilding(req.getBuilding());
        if (req.getFloor() != null) room.setFloor(req.getFloor());
        if (req.getCapacity() != null) room.setCapacity(req.getCapacity());
        if (req.getEquipment() != null) room.setEquipment(req.getEquipment());
        if (req.getStatus() != null) room.setStatus(RoomStatus.valueOf(req.getStatus()));
        return roomRepository.save(room);
    }

    public void delete(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new IllegalArgumentException("教室不存在");
        }
        roomRepository.deleteById(id);
    }
}
