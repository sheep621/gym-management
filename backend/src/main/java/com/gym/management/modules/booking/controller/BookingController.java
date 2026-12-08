package com.gym.management.modules.booking.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.booking.dto.BookingResponse;
import com.gym.management.modules.booking.service.BookingService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/member/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/schedules/{scheduleId}")
    public ApiResponse<BookingResponse> book(Authentication authentication, @PathVariable Long scheduleId) {
        return ApiResponse.success("预约成功", bookingService.book(authentication.getName(), scheduleId));
    }

    @DeleteMapping("/{bookingId}")
    public ApiResponse<BookingResponse> cancel(Authentication authentication, @PathVariable Long bookingId) {
        return ApiResponse.success("预约已取消", bookingService.cancel(authentication.getName(), bookingId));
    }

    @GetMapping
    public ApiResponse<List<BookingResponse>> myBookings(Authentication authentication) {
        return ApiResponse.success(bookingService.myBookings(authentication.getName()));
    }
}

