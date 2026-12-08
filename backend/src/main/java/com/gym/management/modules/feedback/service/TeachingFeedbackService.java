package com.gym.management.modules.feedback.service;

import com.gym.management.common.exception.BusinessException;
import com.gym.management.modules.booking.domain.BookingStatus;
import com.gym.management.modules.booking.domain.CourseBooking;
import com.gym.management.modules.booking.repository.CourseBookingRepository;
import com.gym.management.modules.coach.domain.CoachProfile;
import com.gym.management.modules.coach.repository.CoachProfileRepository;
import com.gym.management.modules.feedback.domain.CourseFeedback;
import com.gym.management.modules.feedback.dto.FeedbackCreateRequest;
import com.gym.management.modules.feedback.dto.FeedbackReplyRequest;
import com.gym.management.modules.feedback.dto.TeachingFeedbackResponse;
import com.gym.management.modules.feedback.repository.CourseFeedbackRepository;
import com.gym.management.modules.member.domain.MemberProfile;
import com.gym.management.modules.member.repository.MemberProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeachingFeedbackService {

    private final CourseFeedbackRepository feedbackRepository;
    private final CourseBookingRepository bookingRepository;
    private final MemberProfileRepository memberRepository;
    private final CoachProfileRepository coachRepository;

    public TeachingFeedbackService(CourseFeedbackRepository feedbackRepository,
                                   CourseBookingRepository bookingRepository,
                                   MemberProfileRepository memberRepository,
                                   CoachProfileRepository coachRepository) {
        this.feedbackRepository = feedbackRepository;
        this.bookingRepository = bookingRepository;
        this.memberRepository = memberRepository;
        this.coachRepository = coachRepository;
    }

    @Transactional
    public TeachingFeedbackResponse create(String username, Long bookingId, FeedbackCreateRequest request) {
        MemberProfile member = memberRepository.findByUserUsername(username)
                .orElseThrow(() -> new BusinessException("会员档案不存在"));
        CourseBooking booking = bookingRepository.findById(bookingId)
                .filter(item -> item.getMember().getId().equals(member.getId()))
                .orElseThrow(() -> new BusinessException("预约记录不存在"));
        if (booking.getStatus() != BookingStatus.ATTENDED) {
            throw new BusinessException("完成签到后才能评价课程");
        }
        if (feedbackRepository.existsByBookingId(bookingId)) {
            throw new BusinessException("该课程已经评价过了");
        }
        CourseFeedback feedback = new CourseFeedback(booking, member, booking.getSchedule().getCoach(),
                request.rating(), request.content().trim());
        return toResponse(feedbackRepository.save(feedback));
    }

    @Transactional(readOnly = true)
    public List<TeachingFeedbackResponse> coachFeedback(String username, boolean admin) {
        List<CourseFeedback> feedback;
        if (admin) {
            feedback = feedbackRepository.findAllByOrderByCreatedAtDesc();
        } else {
            CoachProfile coach = coachRepository.findByUserUsername(username)
                    .orElseThrow(() -> new BusinessException("教练档案不存在"));
            feedback = feedbackRepository.findByCoachIdOrderByCreatedAtDesc(coach.getId());
        }
        return feedback.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TeachingFeedbackResponse> memberFeedback(String username) {
        MemberProfile member = memberRepository.findByUserUsername(username)
                .orElseThrow(() -> new BusinessException("会员档案不存在"));
        return feedbackRepository.findByMemberIdOrderByCreatedAtDesc(member.getId()).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public TeachingFeedbackResponse reply(String username, Long feedbackId, FeedbackReplyRequest request,
                                           boolean admin) {
        CourseFeedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new BusinessException("教学反馈不存在"));
        if (!admin && !feedback.getCoach().getUser().getUsername().equals(username)) {
            throw new BusinessException("无权回复该教学反馈");
        }
        feedback.reply(request.reply().trim());
        return toResponse(feedback);
    }

    private TeachingFeedbackResponse toResponse(CourseFeedback feedback) {
        CourseBooking booking = feedback.getBooking();
        return new TeachingFeedbackResponse(
                feedback.getId(), booking.getId(), booking.getSchedule().getId(),
                booking.getSchedule().getCourse().getName(), feedback.getMember().getUser().getUsername(),
                feedback.getMember().getRealName(), feedback.getCoach().getUser().getUsername(),
                feedback.getCoach().getRealName(), feedback.getRating(), feedback.getContent(),
                feedback.getCoachReply(), feedback.getCreatedAt(), feedback.getRepliedAt());
    }
}
