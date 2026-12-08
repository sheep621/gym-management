package com.gym.management.modules.feedback.repository;

import com.gym.management.modules.feedback.domain.CourseFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseFeedbackRepository extends JpaRepository<CourseFeedback, Long> {
    boolean existsByBookingId(Long bookingId);
    List<CourseFeedback> findByCoachIdOrderByCreatedAtDesc(Long coachId);
    List<CourseFeedback> findByMemberIdOrderByCreatedAtDesc(Long memberId);
    List<CourseFeedback> findAllByOrderByCreatedAtDesc();
}
