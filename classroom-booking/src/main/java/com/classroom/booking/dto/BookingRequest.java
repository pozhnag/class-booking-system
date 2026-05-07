package com.classroom.booking.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Data
public class BookingRequest {
    @NotNull
    private Long roomId;
    private String title;
    @NotNull
    private LocalDate bookingDate;
    @NotNull
    private LocalTime startTime;
    @NotNull
    private LocalTime endTime;

    // ── 前端字段别名映射 ──

    /** 前端发送 date → 映射到 bookingDate */
    public void setDate(String date) {
        this.bookingDate = LocalDate.parse(date);
    }

    /** 前端发送 purpose → 映射到 title */
    public void setPurpose(String purpose) {
        this.title = purpose;
    }

    /**
     * 前端发送 timeSlot (如 "1-2", "3-4") → 转换为 startTime / endTime
     * 每节开始: 1=08:00 2=08:50 3=09:50 4=10:40 5=11:30 6=14:00 7=14:50 8=15:40 9=16:30 10=19:00 11=19:50
     * 每节结束: 1=08:45 2=09:35 3=10:35 4=11:25 5=12:15 6=14:45 7=15:35 8=16:25 9=17:15 10=19:45 11=20:35
     */
    private static final Map<Integer, String> START_TIMES = Map.ofEntries(
        Map.entry(1,"08:00"), Map.entry(2,"08:50"), Map.entry(3,"09:50"), Map.entry(4,"10:40"), Map.entry(5,"11:30"),
        Map.entry(6,"14:00"), Map.entry(7,"14:50"), Map.entry(8,"15:40"), Map.entry(9,"16:30"), Map.entry(10,"19:00"), Map.entry(11,"19:50")
    );
    private static final Map<Integer, String> END_TIMES = Map.ofEntries(
        Map.entry(1,"08:45"), Map.entry(2,"09:35"), Map.entry(3,"10:35"), Map.entry(4,"11:25"), Map.entry(5,"12:15"),
        Map.entry(6,"14:45"), Map.entry(7,"15:35"), Map.entry(8,"16:25"), Map.entry(9,"17:15"), Map.entry(10,"19:45"), Map.entry(11,"20:35")
    );
    private static final DateTimeFormatter TF = DateTimeFormatter.ofPattern("HH:mm");

    public void setTimeSlot(String timeSlot) {
        if (timeSlot == null || !timeSlot.contains("-")) return;
        String[] parts = timeSlot.split("-");
        int startPeriod = Integer.parseInt(parts[0].trim());
        int endPeriod = Integer.parseInt(parts[1].trim());
        this.startTime = LocalTime.parse(START_TIMES.get(startPeriod), TF);
        this.endTime = LocalTime.parse(END_TIMES.get(endPeriod), TF);
    }
}
