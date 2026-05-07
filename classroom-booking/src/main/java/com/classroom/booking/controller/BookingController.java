package com.classroom.booking.controller;

import com.classroom.booking.dto.*;
import com.classroom.booking.service.BookingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    private Long getUserId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    @PostMapping
    public ApiResult<BookingResponse> create(@Valid @RequestBody BookingRequest request,
                                             HttpServletRequest httpRequest) {
        return ApiResult.ok(BookingResponse.from(bookingService.create(getUserId(httpRequest), request)));
    }

    @GetMapping("/my")
    public ApiResult<List<BookingResponse>> myBookings(HttpServletRequest httpRequest) {
        return ApiResult.ok(bookingService.getMyBookings(getUserId(httpRequest))
                .stream().map(BookingResponse::from).collect(Collectors.toList()));
    }

    @PutMapping("/{id}/cancel")
    public ApiResult<?> cancel(@PathVariable Long id, HttpServletRequest httpRequest) {
        bookingService.cancel(getUserId(httpRequest), id);
        return ApiResult.ok();
    }

    @PostMapping("/{id}/checkin")
    public ApiResult<?> checkin(@PathVariable Long id,
                                @RequestParam(value = "photo", required = false) MultipartFile photo,
                                HttpServletRequest httpRequest) throws IOException {
        String photoPath = null;
        if (photo != null && !photo.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + photo.getOriginalFilename();
            Path dir = Paths.get(uploadDir);
            if (!Files.exists(dir)) Files.createDirectories(dir);
            Path filePath = dir.resolve(fileName);
            photo.transferTo(filePath.toFile());
            photoPath = filePath.toString();
        }
        bookingService.checkin(getUserId(httpRequest), id, photoPath);
        return ApiResult.ok();
    }

    @PostMapping("/{id}/checkout")
    public ApiResult<?> checkout(@PathVariable Long id,
                                 @RequestBody CheckoutRequest request,
                                 HttpServletRequest httpRequest) {
        bookingService.checkout(getUserId(httpRequest), id, request.getDeviceFeedback());
        return ApiResult.ok();
    }
}
