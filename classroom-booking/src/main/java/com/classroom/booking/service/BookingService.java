package com.classroom.booking.service;

import com.classroom.booking.dto.BookingRequest;
import com.classroom.booking.entity.*;
import com.classroom.booking.enums.BookingStatus;
import com.classroom.booking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    @Transactional
    public Booking create(Long userId, BookingRequest req) {
        if (!req.getStartTime().isBefore(req.getEndTime())) {
            throw new IllegalArgumentException("开始时间必须早于结束时间");
        }

        // 时间冲突检测
        if (bookingRepository.existsConflict(req.getRoomId(), req.getBookingDate(),
                req.getStartTime(), req.getEndTime())) {
            throw new IllegalStateException("该教室在所选时间段已被预约，请选择其他时间或教室");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        Room room = roomRepository.findById(req.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("教室不存在"));

        Booking booking = Booking.builder()
                .user(user)
                .room(room)
                .title(req.getTitle())
                .bookingDate(req.getBookingDate())
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .status(BookingStatus.PENDING)
                .build();
        return bookingRepository.save(booking);
    }

    public List<Booking> getMyBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void cancel(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("无权取消该预约");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED
                || booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("当前状态不允许取消");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    @Transactional
    public void checkin(Long userId, Long bookingId, String photoPath) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("无权操作该预约");
        }
        if (booking.getStatus() != BookingStatus.APPROVED) {
            throw new IllegalStateException("只有已审批的预约才能签到");
        }
        booking.setStatus(BookingStatus.CHECKED_IN);
        booking.setCheckinPhoto(photoPath);
        booking.setCheckinTime(LocalDateTime.now());
        bookingRepository.save(booking);
    }

    @Transactional
    public void checkout(Long userId, Long bookingId, String deviceFeedback) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("无权操作该预约");
        }
        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new IllegalStateException("只有已签到的预约才能签退");
        }
        booking.setStatus(BookingStatus.COMPLETED);
        booking.setCheckoutTime(LocalDateTime.now());
        booking.setDeviceFeedback(deviceFeedback);
        bookingRepository.save(booking);
    }
}
