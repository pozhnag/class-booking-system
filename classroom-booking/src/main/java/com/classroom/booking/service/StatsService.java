package com.classroom.booking.service;

import com.classroom.booking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public Map<String, Object> getOverview() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalRooms", roomRepository.count());
        stats.put("totalBookings", bookingRepository.count());

        // 各状态预约数
        Map<String, Long> statusCounts = new LinkedHashMap<>();
        for (Object[] row : bookingRepository.countByStatus()) {
            statusCounts.put(row[0].toString(), (Long) row[1]);
        }
        stats.put("bookingsByStatus", statusCounts);

        // 教室使用排行
        List<Map<String, Object>> roomRanking = new ArrayList<>();
        for (Object[] row : bookingRepository.countByRoom()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("roomName", row[0]);
            item.put("count", row[1]);
            roomRanking.add(item);
        }
        stats.put("roomRanking", roomRanking);

        return stats;
    }
}
