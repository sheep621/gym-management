package com.gym.management.modules.feedback.domain;

import com.gym.management.modules.booking.domain.CourseBooking;
import com.gym.management.modules.coach.domain.CoachProfile;
import com.gym.management.modules.member.domain.MemberProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "course_feedback")
public class CourseFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private CourseBooking booking;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private MemberProfile member;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "coach_id", nullable = false)
    private CoachProfile coach;

    @Column(nullable = false)
    private Integer rating;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(length = 500)
    private String coachReply;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime repliedAt;

    protected CourseFeedback() {
    }

    public CourseFeedback(CourseBooking booking, MemberProfile member, CoachProfile coach,
                          Integer rating, String content) {
        this.booking = booking;
        this.member = member;
        this.coach = coach;
        this.rating = rating;
        this.content = content;
    }

    public void reply(String reply) {
        this.coachReply = reply;
        this.repliedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public CourseBooking getBooking() { return booking; }
    public MemberProfile getMember() { return member; }
    public CoachProfile getCoach() { return coach; }
    public Integer getRating() { return rating; }
    public String getContent() { return content; }
    public String getCoachReply() { return coachReply; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getRepliedAt() { return repliedAt; }
}
