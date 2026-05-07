package com.classroom.booking.dto;

import com.classroom.booking.entity.Booking;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
    private Long id;
    private String roomName;
    private String building;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    /** 节次显示，如 "1-2节" */
    private String timeSlot;

    private String purpose;
    private String status;
    private String applicantName;
    private String applicantRole;
    private Integer headcount;
    private String remark;
    private String approvalComment;
    private Boolean isUrgent;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    /** 从 Booking 实体转换 */
    public static BookingResponse from(Booking b) {
        String slot = buildTimeSlot(b.getStartTime(), b.getEndTime());
        return BookingResponse.builder()
                .id(b.getId())
                .roomName(b.getRoom() != null ? b.getRoom().getName() : null)
                .building(b.getRoom() != null ? b.getRoom().getBuilding() : null)
                .date(b.getBookingDate())
                .startTime(b.getStartTime())
                .endTime(b.getEndTime())
                .timeSlot(slot)
                .purpose(b.getTitle())
                .status(b.getStatus().name())
                .applicantName(b.getUser() != null ? b.getUser().getRealName() : null)
                .applicantRole(b.getUser() != null ? b.getUser().getRole().name() : null)
                .approvalComment(b.getApproveRemark())
                .isUrgent(false)
                .createdAt(b.getCreatedAt())
                .build();
    }

    /** 根据 startTime/endTime 推算节次字符串 */
    private static String buildTimeSlot(LocalTime start, LocalTime end) {
        if (start == null || end == null) return null;
        int startPeriod = periodOf(start, true);
        int endPeriod = periodOf(end, false);
        if (startPeriod > 0 && endPeriod > 0) return startPeriod + "-" + endPeriod + "节";
        return start.toString() + "-" + end.toString();
    }

    private static int periodOf(LocalTime time, boolean isStart) {
        int h = time.getHour(), m = time.getMinute();
        if (isStart) {
            if (h == 8 && m == 0) return 1;
            if (h == 8 && m == 50) return 2;
            if (h == 9 && m == 50) return 3;
            if (h == 10 && m == 40) return 4;
            if (h == 11 && m == 30) return 5;
            if (h == 14 && m == 0) return 6;
            if (h == 14 && m == 50) return 7;
            if (h == 15 && m == 40) return 8;
            if (h == 16 && m == 30) return 9;
            if (h == 19 && m == 0) return 10;
            if (h == 19 && m == 50) return 11;
        } else {
            if (h == 8 && m == 45) return 1;
            if (h == 9 && m == 35) return 2;
            if (h == 10 && m == 35) return 3;
            if (h == 11 && m == 25) return 4;
            if (h == 12 && m == 15) return 5;
            if (h == 14 && m == 45) return 6;
            if (h == 15 && m == 35) return 7;
            if (h == 16 && m == 25) return 8;
            if (h == 17 && m == 15) return 9;
            if (h == 19 && m == 45) return 10;
            if (h == 20 && m == 35) return 11;
        }
        return 0;
    }
}
