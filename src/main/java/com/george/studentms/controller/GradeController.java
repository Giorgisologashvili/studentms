package com.george.studentms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.george.studentms.service.GradeService;

@Controller
@RequestMapping("/students/{studentId}/grades")
public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @GetMapping
    public String getStudentGrades(@PathVariable Long studentId, Model model) {
        model.addAttribute("grades", gradeService.getGradesByStudentId(studentId));
        model.addAttribute("averageGrade", gradeService.calculateAverageGrade(studentId));
        model.addAttribute("studentId", studentId);
        return "student-grades";
    }
}