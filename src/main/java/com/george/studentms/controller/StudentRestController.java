package com.george.studentms.controller;

import com.george.studentms.Entity.Student;
import com.george.studentms.service.StudentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentRestController {

    private final StudentService studentService;

    public StudentRestController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public List<StudentSummaryResponse> getStudents() {
        return studentService.getAllStudents().stream()
                .map(StudentSummaryResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public StudentSummaryResponse getStudent(@PathVariable Long id) {
        return StudentSummaryResponse.from(studentService.getStudentById(id));
    }

    public record StudentSummaryResponse(
            Long id,
            String firstName,
            String lastName,
            String email,
            String faculty,
            Integer year,
            String photoFileName
    ) {
        public static StudentSummaryResponse from(Student student) {
            return new StudentSummaryResponse(
                    student.getId(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getEmail(),
                    student.getFaculty(),
                    student.getYear(),
                    student.getPhotoFileName()
            );
        }
    }
}
