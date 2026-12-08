package com.gym.management.modules.dashboard.dto;

import java.util.List;

public record DashboardResponse(long totalMembers, long totalCoaches, long activeMemberCards,
                                long activeCourses, long upcomingSchedules, long todayBookings,
                                long todayAttendances, List<TrendPoint> memberTrend,
                                List<TrendPoint> bookingTrend) {

    public record TrendPoint(String date, long value) {
    }
}

