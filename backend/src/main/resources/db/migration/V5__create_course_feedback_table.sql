CREATE TABLE course_feedback (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    coach_id BIGINT NOT NULL,
    rating INT NOT NULL,
    content VARCHAR(500) NOT NULL,
    coach_reply VARCHAR(500),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    replied_at DATETIME(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_feedback_booking (booking_id),
    KEY idx_course_feedback_coach_created (coach_id, created_at),
    KEY idx_course_feedback_member_created (member_id, created_at),
    CONSTRAINT fk_course_feedback_booking FOREIGN KEY (booking_id) REFERENCES course_booking (id),
    CONSTRAINT fk_course_feedback_member FOREIGN KEY (member_id) REFERENCES member_profile (id),
    CONSTRAINT fk_course_feedback_coach FOREIGN KEY (coach_id) REFERENCES coach_profile (id),
    CONSTRAINT chk_course_feedback_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
