package com.gym.management.modules.course.service;

import com.gym.management.common.exception.BusinessException;
import com.gym.management.modules.course.domain.Course;
import com.gym.management.modules.course.dto.CourseResponse;
import com.gym.management.modules.course.dto.CreateCourseRequest;
import com.gym.management.modules.course.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseAdminService {

    private final CourseRepository courseRepository;

    public CourseAdminService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional
    public CourseResponse create(CreateCourseRequest request) {
        if (courseRepository.existsByName(request.name())) {
            throw new BusinessException("课程名称已存在");
        }
        return toResponse(courseRepository.save(new Course(request.name(), request.category(), request.description(),
                request.durationMinutes(), request.capacity())));
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> list() {
        return courseRepository.findByActiveTrueOrderByIdDesc().stream().map(this::toResponse).toList();
    }

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(course.getId(), course.getName(), course.getCategory(), course.getDescription(),
                course.getDurationMinutes(), course.getCapacity(), course.isActive());
    }
}

