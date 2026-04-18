package com.george.studentms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.george.studentms.service.AssignmentService;

@Controller
@RequestMapping("/students/{studentId}/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public String getStudentAssignments(@PathVariable Long studentId, Model model) {
        model.addAttribute("assignments", assignmentService.getAssignmentsByStudentId(studentId));
        model.addAttribute("studentId", studentId);
        return "student-assignments";
    }
}