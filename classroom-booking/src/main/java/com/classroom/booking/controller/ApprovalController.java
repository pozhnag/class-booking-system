package com.classroom.booking.controller;

import com.classroom.booking.dto.*;
import com.classroom.booking.service.ApprovalService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    private Long getUserId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    @GetMapping("/pending")
    public ApiResult<List<BookingResponse>> pending() {
        return ApiResult.ok(approvalService.getPending()
                .stream().map(BookingResponse::from).collect(Collectors.toList()));
    }

    @PutMapping("/{id}/approve")
    public ApiResult<?> approve(@PathVariable Long id,
                                @RequestBody(required = false) ApprovalRequest request,
                                HttpServletRequest httpRequest) {
        String remark = request != null ? request.getRemark() : null;
        approvalService.approve(getUserId(httpRequest), id, remark);
        return ApiResult.ok();
    }

    @PutMapping("/{id}/reject")
    public ApiResult<?> reject(@PathVariable Long id,
                               @RequestBody(required = false) ApprovalRequest request,
                               HttpServletRequest httpRequest) {
        String remark = request != null ? request.getRemark() : null;
        approvalService.reject(getUserId(httpRequest), id, remark);
        return ApiResult.ok();
    }
}
