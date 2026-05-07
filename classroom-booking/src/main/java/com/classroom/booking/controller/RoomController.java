package com.classroom.booking.controller;

import com.classroom.booking.dto.*;
import com.classroom.booking.entity.Room;
import com.classroom.booking.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    private static final Map<Integer, String> START = Map.ofEntries(
        Map.entry(1,"08:00"), Map.entry(2,"08:50"), Map.entry(3,"09:50"), Map.entry(4,"10:40"), Map.entry(5,"11:30"),
        Map.entry(6,"14:00"), Map.entry(7,"14:50"), Map.entry(8,"15:40"), Map.entry(9,"16:30"), Map.entry(10,"19:00"), Map.entry(11,"19:50"));
    private static final Map<Integer, String> END = Map.ofEntries(
        Map.entry(1,"08:45"), Map.entry(2,"09:35"), Map.entry(3,"10:35"), Map.entry(4,"11:25"), Map.entry(5,"12:15"),
        Map.entry(6,"14:45"), Map.entry(7,"15:35"), Map.entry(8,"16:25"), Map.entry(9,"17:15"), Map.entry(10,"19:45"), Map.entry(11,"20:35"));
    private static final DateTimeFormatter TF = DateTimeFormatter.ofPattern("HH:mm");

    @GetMapping("/available")
    public ApiResult<List<Room>> searchAvailable(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endTime,
            @RequestParam(required = false) String timeSlot,
            @RequestParam(required = false) String building,
            @RequestParam(required = false) Integer minCapacity) {

        // 前端发送 timeSlot 时转换为 startTime/endTime
        if (startTime == null && timeSlot != null && timeSlot.contains("-")) {
            String[] parts = timeSlot.split("-");
            int s = Integer.parseInt(parts[0].trim());
            int e = Integer.parseInt(parts[1].trim());
            startTime = LocalTime.parse(START.get(s), TF);
            endTime = LocalTime.parse(END.get(e), TF);
        }
        return ApiResult.ok(roomService.searchAvailable(date, startTime, endTime));
    }

    @GetMapping
    public ApiResult<List<Room>> list() {
        return ApiResult.ok(roomService.getAll());
    }

    @PostMapping
    public ApiResult<Room> add(@Valid @RequestBody RoomRequest request) {
        return ApiResult.ok(roomService.add(request));
    }

    @PutMapping("/{id}")
    public ApiResult<Room> update(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return ApiResult.ok(roomService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResult<?> delete(@PathVariable Long id) {
        roomService.delete(id);
        return ApiResult.ok();
    }
}
