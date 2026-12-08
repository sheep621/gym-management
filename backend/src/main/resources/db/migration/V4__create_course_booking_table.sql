CREATE TABLE course_booking (
    id BIGINT NOT NULL AUTO_INCREMENT,
    schedule_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
    booked_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    checked_in_at DATETIME(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_booking_schedule_member (schedule_id, member_id),
    KEY idx_course_booking_member (member_id),
    CONSTRAINT fk_course_booking_schedule FOREIGN KEY (schedule_id) REFERENCES course_schedule (id),
    CONSTRAINT fk_course_booking_member FOREIGN KEY (member_id) REFERENCES member_profile (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

