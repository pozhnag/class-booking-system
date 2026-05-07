package com.classroom.booking.controller;

import com.classroom.booking.dto.ApiResult;
import com.classroom.booking.entity.Schedule;
import com.classroom.booking.service.ScheduleService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @PostMapping("/import")
    public ApiResult<Map<String, Object>> importSchedule(@RequestParam("file") MultipartFile file) {
        List<Schedule> result = scheduleService.importSchedule(file);
        Map<String, Object> body = new HashMap<>();
        body.put("count", result.size());
        body.put("data", result);
        return ApiResult.ok(body);
    }

    @GetMapping("/my")
    public ApiResult<List<Schedule>> mySchedule(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ApiResult.ok(scheduleService.getTeacherSchedule(userId));
    }
}
