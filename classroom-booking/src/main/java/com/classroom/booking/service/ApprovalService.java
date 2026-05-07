package com.classroom.booking.service;

import com.classroom.booking.entity.Booking;
import com.classroom.booking.enums.BookingStatus;
import com.classroom.booking.repository.BookingRepository;
import com.classroom.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public List<Booking> getPending() {
        return bookingRepository.findByStatusOrderByCreatedAtDesc(BookingStatus.PENDING);
    }

    @Transactional
    public void approve(Long approverId, Long bookingId, String remark) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("该预约不在待审批状态");
        }
        booking.setStatus(BookingStatus.APPROVED);
        booking.setApprover(userRepository.findById(approverId).orElse(null));
        booking.setApproveRemark(remark);
        bookingRepository.save(booking);
    }

    @Transactional
    public void reject(Long approverId, Long bookingId, String remark) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("该预约不在待审批状态");
        }
        booking.setStatus(BookingStatus.REJECTED);
        booking.setApprover(userRepository.findById(approverId).orElse(null));
        booking.setApproveRemark(remark);
        bookingRepository.save(booking);
    }
}
