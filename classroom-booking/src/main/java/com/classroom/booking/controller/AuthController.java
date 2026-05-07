package com.classroom.booking.controller;

import com.classroom.booking.dto.*;
import com.classroom.booking.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResult<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResult.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public ApiResult<?> logout() {
        // 无状态 JWT，前端清除 token 即可
        return ApiResult.ok();
    }
}
