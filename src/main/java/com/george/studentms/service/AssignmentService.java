package com.george.studentms.service;

import com.george.studentms.Entity.Assignment;
import com.george.studentms.Entity.Course;
import org.springframework.stereotype.Service;
import com.george.studentms.repository.EnrollmentRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class AssignmentService {

    private final CourseService courseService;

    public AssignmentService(CourseService courseService, EnrollmentRepository enrollmentRepository) {
        this.courseService = courseService;
    }

    public List<Assignment> getAssignmentsByStudentId(Long studentId) {
        List<Course> courses = courseService.getCoursesByStudentId(studentId);
        List<Assignment> assignments = new ArrayList<>();

        for (Course course : courses) {
            assignments.addAll(course.getAssignments());
        }

        return assignments;
    }
}
