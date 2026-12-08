package com.gym.management.modules.course.repository;

import com.gym.management.modules.course.domain.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByName(String name);
    List<Course> findByActiveTrueOrderByIdDesc();
    long countByActiveTrue();
}
