package com.gym.management.modules.course.domain;

import com.gym.management.modules.coach.domain.CoachProfile;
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
@Table(name = "course_schedule")
public class CourseSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "coach_id", nullable = false)
    private CoachProfile coach;

    @Column(nullable = false)
    private LocalDateTime startAt;

    @Column(nullable = false)
    private LocalDateTime endAt;

    @Column(nullable = false, length = 80)
    private String location;

    @Column(nullable = false)
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ScheduleStatus status = ScheduleStatus.PUBLISHED;

    protected CourseSchedule() {
    }

    public CourseSchedule(Course course, CoachProfile coach, LocalDateTime startAt, LocalDateTime endAt,
                          String location, Integer capacity) {
        this.course = course;
        this.coach = coach;
        this.startAt = startAt;
        this.endAt = endAt;
        this.location = location;
        this.capacity = capacity;
    }

    public Long getId() { return id; }
    public Course getCourse() { return course; }
    public CoachProfile getCoach() { return coach; }
    public LocalDateTime getStartAt() { return startAt; }
    public LocalDateTime getEndAt() { return endAt; }
    public String getLocation() { return location; }
    public Integer getCapacity() { return capacity; }
    public ScheduleStatus getStatus() { return status; }
}

