package com.gym.management.modules.booking.domain;

import com.gym.management.modules.member.domain.MemberProfile;
import com.gym.management.modules.course.domain.CourseSchedule;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "course_booking")
public class CourseBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private CourseSchedule schedule;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private MemberProfile member;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.BOOKED;

    @Column(nullable = false, updatable = false)
    private LocalDateTime bookedAt = LocalDateTime.now();

    private LocalDateTime checkedInAt;

    protected CourseBooking() {
    }

    public CourseBooking(CourseSchedule schedule, MemberProfile member) {
        this.schedule = schedule;
        this.member = member;
    }

    public void cancel() {
        if (status != BookingStatus.BOOKED) {
            throw new IllegalStateException("当前预约状态不能取消");
        }
        status = BookingStatus.CANCELLED;
    }

    public void rebook() {
        if (status != BookingStatus.CANCELLED) {
            throw new IllegalStateException("当前预约状态不能重新预约");
        }
        status = BookingStatus.BOOKED;
        bookedAt = LocalDateTime.now();
        checkedInAt = null;
    }

    public void markAttendance(boolean attended) {
        if (status != BookingStatus.BOOKED) {
            throw new IllegalStateException("当前预约状态不能签到");
        }
        status = attended ? BookingStatus.ATTENDED : BookingStatus.ABSENT;
        checkedInAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public CourseSchedule getSchedule() { return schedule; }
    public MemberProfile getMember() { return member; }
    public BookingStatus getStatus() { return status; }
    public LocalDateTime getBookedAt() { return bookedAt; }
    public LocalDateTime getCheckedInAt() { return checkedInAt; }
}
