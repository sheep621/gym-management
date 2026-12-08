package com.gym.management.modules.booking.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.booking.dto.BookingResponse;
import com.gym.management.modules.booking.service.BookingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/bookings")
public class AdminBookingController {

    private final BookingService bookingService;

    public AdminBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ApiResponse<List<BookingResponse>> list() {
        return ApiResponse.success(bookingService.adminBookings());
    }
}
