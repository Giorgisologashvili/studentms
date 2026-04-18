package com.george.studentms.controller;

import com.george.studentms.Entity.Assignment;
import com.george.studentms.Entity.Course;
import com.george.studentms.Entity.Grade;
import com.george.studentms.Entity.Student;
import com.george.studentms.config.StudentHubProperties;
import com.george.studentms.dto.StudentForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.george.studentms.service.AssignmentService;
import com.george.studentms.service.CourseService;
import com.george.studentms.service.GradeService;
import com.george.studentms.service.StudentService;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final CourseService courseService;
    private final AssignmentService assignmentService;
    private final GradeService gradeService;
    private final StudentHubProperties studentHubProperties;

    public StudentController(StudentService studentService,
                             CourseService courseService,
                             AssignmentService assignmentService,
                             GradeService gradeService,
                             StudentHubProperties studentHubProperties) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.assignmentService = assignmentService;
        this.gradeService = gradeService;
        this.studentHubProperties = studentHubProperties;
    }

    @GetMapping("/{id}")
    public String studentDashboard(@PathVariable Long id, Model model) {
        Student student = studentService.getStudentById(id);
        List<Course> courses = courseService.getCoursesByStudentId(id);
        List<Assignment> assignments = assignmentService.getAssignmentsByStudentId(id);
        List<Grade> grades = gradeService.getGradesByStudentId(id);
        double averageGrade = gradeService.calculateAverageGrade(id);
        int totalCredits = courses.stream()
                .map(Course::getCredits)
                .filter(credits -> credits != null)
                .mapToInt(Integer::intValue)
                .sum();
        long completedAssignments = grades.stream()
                .filter(grade -> grade.getScore() != null)
                .count();

        model.addAttribute("student", student);
        model.addAttribute("courses", courses);
        model.addAttribute("assignments", assignments);
        model.addAttribute("grades", grades);
        model.addAttribute("averageGrade", averageGrade);
        model.addAttribute("totalCredits", totalCredits);
        model.addAttribute("completedAssignments", completedAssignments);

        return "student-dashboard";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("studentForm", new StudentForm());
        model.addAttribute("universityName", studentHubProperties.getUniversityName());
        return "student-form";
    }

    @PostMapping
    public String createStudent(@Valid @ModelAttribute("studentForm") StudentForm studentForm,
                                BindingResult bindingResult,
                                Model model) throws IOException {
        if (studentForm.getPhoto() == null || studentForm.getPhoto().isEmpty()) {
            bindingResult.rejectValue("photo", "photo.empty", "Please upload a student photo");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("universityName", studentHubProperties.getUniversityName());
            return "student-form";
        }

        String photoFileName = savePhoto(studentForm.getPhoto());
        studentService.createStudent(studentForm, photoFileName);
        return "redirect:/";
    }

    private String savePhoto(MultipartFile photo) throws IOException {
        String originalName = photo.getOriginalFilename() == null ? "photo" : photo.getOriginalFilename();
        String safeFileName = UUID.randomUUID() + "-" + originalName.replaceAll("[^a-zA-Z0-9.-]", "_");
        Path uploadPath = Path.of(studentHubProperties.getUploadDir());
        Files.createDirectories(uploadPath);
        Files.copy(photo.getInputStream(), uploadPath.resolve(safeFileName), StandardCopyOption.REPLACE_EXISTING);
        return safeFileName;
    }
}
