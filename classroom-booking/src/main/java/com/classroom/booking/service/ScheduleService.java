package com.classroom.booking.service;

import com.classroom.booking.entity.Schedule;
import com.classroom.booking.entity.User;
import com.classroom.booking.repository.ScheduleRepository;
import com.classroom.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final UserRepository userRepository;

    private static final DateTimeFormatter TF = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * 导入课表 CSV/文本文件
     * 格式: 教师姓名,课程名,教室,星期几(1-7),开始时间,结束时间,学期
     */
    public List<Schedule> importSchedule(MultipartFile file) {
        List<Schedule> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (isHeader) { isHeader = false; continue; }
                String[] parts = line.split(",");
                if (parts.length < 6) continue;

                Schedule schedule = Schedule.builder()
                        .teacherName(parts[0].trim())
                        .courseName(parts[1].trim())
                        .roomName(parts[2].trim())
                        .dayOfWeek(Integer.parseInt(parts[3].trim()))
                        .startTime(LocalTime.parse(parts[4].trim(), TF))
                        .endTime(LocalTime.parse(parts[5].trim(), TF))
                        .semester(parts.length > 6 ? parts[6].trim() : null)
                        .rawData(line)
                        .build();
                result.add(scheduleRepository.save(schedule));
            }
        } catch (IOException e) {
            throw new RuntimeException("文件读取失败: " + e.getMessage());
        }
        return result;
    }

    public List<Schedule> getTeacherSchedule(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        return scheduleRepository.findByTeacherNameOrderByDayOfWeekAscStartTimeAsc(
                user.getRealName() != null ? user.getRealName() : user.getUsername());
    }
}
