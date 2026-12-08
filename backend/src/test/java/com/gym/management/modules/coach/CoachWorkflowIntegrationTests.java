package com.gym.management.modules.coach;

import com.gym.management.modules.booking.domain.CourseBooking;
import com.gym.management.modules.booking.repository.CourseBookingRepository;
import com.gym.management.modules.coach.domain.CoachProfile;
import com.gym.management.modules.coach.repository.CoachProfileRepository;
import com.gym.management.modules.course.domain.Course;
import com.gym.management.modules.course.domain.CourseSchedule;
import com.gym.management.modules.course.repository.CourseRepository;
import com.gym.management.modules.course.repository.CourseScheduleRepository;
import com.gym.management.modules.feedback.repository.CourseFeedbackRepository;
import com.gym.management.modules.member.domain.MemberProfile;
import com.gym.management.modules.member.repository.MemberProfileRepository;
import com.gym.management.modules.user.domain.SystemUser;
import com.gym.management.modules.user.domain.UserRole;
import com.gym.management.modules.user.repository.SystemUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CoachWorkflowIntegrationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private CourseFeedbackRepository feedbackRepository;
    @Autowired private CourseBookingRepository bookingRepository;
    @Autowired private CourseScheduleRepository scheduleRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private CoachProfileRepository coachRepository;
    @Autowired private MemberProfileRepository memberRepository;
    @Autowired private SystemUserRepository userRepository;

    private CourseSchedule upcoming;
    private CourseSchedule completed;
    private CourseBooking completedBooking;

    @BeforeEach
    void setUp() {
        feedbackRepository.deleteAll();
        bookingRepository.deleteAll();
        scheduleRepository.deleteAll();
        courseRepository.deleteAll();
        coachRepository.deleteAll();
        memberRepository.deleteAll();
        userRepository.deleteAll();

        SystemUser coachUser = userRepository.save(new SystemUser("coach01", "not-used", UserRole.COACH));
        SystemUser memberUser = userRepository.save(new SystemUser("member001", "not-used", UserRole.MEMBER));
        CoachProfile coach = coachRepository.save(new CoachProfile(coachUser, "李教练", "13900000001", "力量训练", "测试教练"));
        MemberProfile member = memberRepository.save(new MemberProfile(memberUser));
        Course course = courseRepository.save(new Course("基础力量", "力量", "入门课程", 60, 20));

        LocalDateTime now = LocalDateTime.now();
        upcoming = scheduleRepository.save(new CourseSchedule(course, coach, now.plusDays(1),
                now.plusDays(1).plusHours(1), "力量区", 20));
        completed = scheduleRepository.save(new CourseSchedule(course, coach, now.minusDays(2),
                now.minusDays(2).plusHours(1), "力量区", 20));

        bookingRepository.save(new CourseBooking(upcoming, member));
        completedBooking = new CourseBooking(completed, member);
        completedBooking.markAttendance(true);
        completedBooking = bookingRepository.save(completedBooking);
    }

    @Test
    void coachCanViewUpcomingCompletedCoursesAndStudentRoster() throws Exception {
        SystemUser cancelledUser = userRepository.save(new SystemUser("member002", "not-used", UserRole.MEMBER));
        MemberProfile cancelledMember = memberRepository.save(new MemberProfile(cancelledUser));
        CourseBooking cancelledBooking = new CourseBooking(upcoming, cancelledMember);
        cancelledBooking.cancel();
        bookingRepository.save(cancelledBooking);

        mockMvc.perform(get("/api/coach/courses").param("phase", "upcoming")
                        .with(user("coach01").roles("COACH")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].scheduleId").value(upcoming.getId()))
                .andExpect(jsonPath("$.data[0].phase").value("UPCOMING"))
                .andExpect(jsonPath("$.data[0].bookedCount").value(1));

        mockMvc.perform(get("/api/coach/courses/{id}/students", upcoming.getId())
                        .with(user("coach01").roles("COACH")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].status").value("BOOKED"));

        mockMvc.perform(get("/api/coach/courses").param("phase", "completed")
                        .with(user("coach01").roles("COACH")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].scheduleId").value(completed.getId()))
                .andExpect(jsonPath("$.data[0].phase").value("COMPLETED"))
                .andExpect(jsonPath("$.data[0].attendedCount").value(1));

        mockMvc.perform(get("/api/coach/courses/{id}/students", completed.getId())
                        .with(user("coach01").roles("COACH")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].memberUsername").value("member001"))
                .andExpect(jsonPath("$.data[0].status").value("ATTENDED"));
    }

    @Test
    void memberCanSubmitFeedbackAndCoachCanReply() throws Exception {
        mockMvc.perform(post("/api/member/bookings/{id}/feedback", completedBooking.getId())
                        .with(user("member001").roles("MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rating":5,"content":"课程讲解清楚，训练节奏合理。"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rating").value(5))
                .andExpect(jsonPath("$.data.courseName").value("基础力量"));

        Long feedbackId = feedbackRepository.findAll().getFirst().getId();
        mockMvc.perform(get("/api/coach/teaching-feedback")
                        .with(user("coach01").roles("COACH")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].memberUsername").value("member001"));

        mockMvc.perform(patch("/api/coach/teaching-feedback/{id}/reply", feedbackId)
                        .with(user("coach01").roles("COACH"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"reply":"感谢反馈，下节课会继续优化动作讲解。"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.coachReply").value("感谢反馈，下节课会继续优化动作讲解。"));
    }

    @Test
    void memberCannotReviewCourseWithoutAttendance() throws Exception {
        CourseBooking upcomingBooking = bookingRepository.findByScheduleIdAndMemberId(
                upcoming.getId(), completedBooking.getMember().getId()).orElseThrow();
        mockMvc.perform(post("/api/member/bookings/{id}/feedback", upcomingBooking.getId())
                        .with(user("member001").roles("MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rating":4,"content":"尚未签到的课程评价。"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("完成签到后才能评价课程"));
    }
}
