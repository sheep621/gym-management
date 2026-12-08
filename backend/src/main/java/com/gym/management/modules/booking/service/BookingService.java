package com.gym.management.modules.booking.service;

import com.gym.management.common.exception.BusinessException;
import com.gym.management.modules.booking.domain.BookingStatus;
import com.gym.management.modules.booking.domain.CourseBooking;
import com.gym.management.modules.booking.dto.BookingResponse;
import com.gym.management.modules.booking.repository.CourseBookingRepository;
import com.gym.management.modules.course.domain.CourseSchedule;
import com.gym.management.modules.course.domain.ScheduleStatus;
import com.gym.management.modules.course.repository.CourseScheduleRepository;
import com.gym.management.modules.member.domain.MemberProfile;
import com.gym.management.modules.member.repository.MemberProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    private final MemberProfileRepository memberRepository;
    private final CourseScheduleRepository scheduleRepository;
    private final CourseBookingRepository bookingRepository;

    public BookingService(MemberProfileRepository memberRepository, CourseScheduleRepository scheduleRepository,
                          CourseBookingRepository bookingRepository) {
        this.memberRepository = memberRepository;
        this.scheduleRepository = scheduleRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public BookingResponse book(String username, Long scheduleId) {
        MemberProfile member = findMember(username);
        CourseSchedule schedule = findBookableSchedule(scheduleId);
        Optional<CourseBooking> existing = bookingRepository.findByScheduleIdAndMemberId(scheduleId, member.getId());
        if (existing.isPresent() && existing.get().getStatus() != BookingStatus.CANCELLED) {
            throw new BusinessException("不能重复预约同一节课程");
        }
        long booked = bookingRepository.countByScheduleIdAndStatusIn(scheduleId, List.of(BookingStatus.BOOKED));
        if (booked >= schedule.getCapacity()) {
            throw new BusinessException("课程预约人数已满");
        }
        CourseBooking booking;
        if (existing.isPresent()) {
            booking = existing.get();
            booking.rebook();
            booking = bookingRepository.save(booking);
        } else {
            booking = bookingRepository.save(new CourseBooking(schedule, member));
        }
        return toResponse(booking);
    }

    @Transactional
    public BookingResponse cancel(String username, Long bookingId) {
        MemberProfile member = findMember(username);
        CourseBooking booking = bookingRepository.findById(bookingId)
                .filter(item -> item.getMember().getId().equals(member.getId()))
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        if (booking.getSchedule().getStartAt().isBefore(LocalDateTime.now().plusMinutes(30))) {
            throw new BusinessException("开课前30分钟内不能取消预约");
        }
        booking.cancel();
        return toResponse(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> myBookings(String username) {
        MemberProfile member = findMember(username);
        return bookingRepository.findByMemberIdOrderByBookedAtDesc(member.getId()).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> adminBookings() {
        return bookingRepository.findAllByOrderByBookedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> scheduleBookings(String username, Long scheduleId, boolean admin) {
        CourseSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new BusinessException("排课不存在"));
        if (!admin && !schedule.getCoach().getUser().getUsername().equals(username)) {
            throw new BusinessException("无权查看该课程预约名单");
        }
        return bookingRepository.findByScheduleIdAndStatusInOrderByBookedAtAsc(scheduleId,
                        List.of(BookingStatus.BOOKED, BookingStatus.ATTENDED, BookingStatus.ABSENT)).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public BookingResponse attendance(String username, Long bookingId, boolean attended, boolean admin) {
        CourseBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        if (!admin && !booking.getSchedule().getCoach().getUser().getUsername().equals(username)) {
            throw new BusinessException("无权操作该预约记录");
        }
        booking.markAttendance(attended);
        return toResponse(booking);
    }

    private MemberProfile findMember(String username) {
        return memberRepository.findByUserUsername(username)
                .orElseThrow(() -> new BusinessException("会员档案不存在"));
    }

    private CourseSchedule findBookableSchedule(Long scheduleId) {
        CourseSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new BusinessException("排课不存在"));
        if (schedule.getStatus() != ScheduleStatus.PUBLISHED || !schedule.getStartAt().isAfter(LocalDateTime.now())) {
            throw new BusinessException("该课程当前不可预约");
        }
        return schedule;
    }

    private BookingResponse toResponse(CourseBooking booking) {
        return new BookingResponse(booking.getId(), booking.getSchedule().getId(),
                booking.getSchedule().getCourse().getName(), booking.getMember().getUser().getUsername(),
                booking.getMember().getRealName(), booking.getMember().getPhone(),
                booking.getSchedule().getCoach().getUser().getUsername(),
                booking.getSchedule().getCoach().getRealName(), booking.getSchedule().getStartAt(),
                booking.getSchedule().getEndAt(), booking.getSchedule().getLocation(), booking.getStatus(),
                booking.getBookedAt(), booking.getCheckedInAt());
    }
}
