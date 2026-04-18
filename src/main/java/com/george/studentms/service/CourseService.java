package com.george.studentms.service;

import com.george.studentms.Entity.Course;
import com.george.studentms.Entity.Enrollment;
import org.springframework.stereotype.Service;
import com.george.studentms.repository.EnrollmentRepository;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService {
    private final EnrollmentRepository enrollmentRepository;

    public CourseService(EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<Course> getCoursesByStudentId(Long studentId) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        return enrollments.stream()
                .map(Enrollment::getCourse)
                .collect(Collectors.toList());
    }

}
