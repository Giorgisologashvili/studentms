package com.george.studentms.controller;

import com.george.studentms.config.StudentHubProperties;
import com.george.studentms.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final StudentService studentService;
    private final StudentHubProperties studentHubProperties;

    public HomeController(StudentService studentService, StudentHubProperties studentHubProperties) {
        this.studentService = studentService;
        this.studentHubProperties = studentHubProperties;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("universityName", studentHubProperties.getUniversityName());
        return "index";
    }
}
