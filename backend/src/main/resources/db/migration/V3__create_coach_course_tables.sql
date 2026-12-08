CREATE TABLE coach_profile (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    specialty VARCHAR(100),
    bio VARCHAR(500),
    PRIMARY KEY (id),
    UNIQUE KEY uk_coach_profile_user (user_id),
    CONSTRAINT fk_coach_profile_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE course (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    duration_minutes INT NOT NULL,
    capacity INT NOT NULL,
    active BIT NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE course_schedule (
    id BIGINT NOT NULL AUTO_INCREMENT,
    course_id BIGINT NOT NULL,
    coach_id BIGINT NOT NULL,
    start_at DATETIME(6) NOT NULL,
    end_at DATETIME(6) NOT NULL,
    location VARCHAR(80) NOT NULL,
    capacity INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED',
    PRIMARY KEY (id),
    KEY idx_course_schedule_start (start_at),
    CONSTRAINT fk_course_schedule_course FOREIGN KEY (course_id) REFERENCES course (id),
    CONSTRAINT fk_course_schedule_coach FOREIGN KEY (coach_id) REFERENCES coach_profile (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

