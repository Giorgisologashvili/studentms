package com.george.studentms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.george.studentms.service.CourseService;

@Controller
@RequestMapping("/students/{studentId}/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public String getStudentCourses(@PathVariable Long studentId, Model model) {
        model.addAttribute("courses", courseService.getCoursesByStudentId(studentId));
        model.addAttribute("studentId", studentId);
        return "student-courses";
    }
}