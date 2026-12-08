package com.gym.management.modules.booking.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.booking.dto.AttendanceRequest;
import com.gym.management.modules.booking.dto.BookingResponse;
import com.gym.management.modules.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/coach")
public class AttendanceController {

    private final BookingService bookingService;

    public AttendanceController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/schedules/{scheduleId}/bookings")
    public ApiResponse<List<BookingResponse>> list(Authentication authentication,
                                                    @PathVariable Long scheduleId) {
        return ApiResponse.success(bookingService.scheduleBookings(authentication.getName(), scheduleId,
                isAdmin(authentication)));
    }

    @PatchMapping("/bookings/{bookingId}/attendance")
    public ApiResponse<BookingResponse> attendance(Authentication authentication, @PathVariable Long bookingId,
                                                   @Valid @RequestBody AttendanceRequest request) {
        return ApiResponse.success("签到状态已更新", bookingService.attendance(authentication.getName(), bookingId,
                request.attended(), isAdmin(authentication)));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }
}

