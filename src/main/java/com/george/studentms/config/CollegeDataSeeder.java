package com.george.studentms.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.george.studentms.Entity.Assignment;
import com.george.studentms.Entity.Course;
import com.george.studentms.Entity.Enrollment;
import com.george.studentms.Entity.Grade;
import com.george.studentms.Entity.Student;
import com.george.studentms.repository.AssignmentRepository;
import com.george.studentms.repository.CourseRepository;
import com.george.studentms.repository.EnrollmentRepository;
import com.george.studentms.repository.GradeRepository;
import com.george.studentms.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Profile("dev")
public class CollegeDataSeeder implements CommandLineRunner {

    private final ObjectMapper objectMapper;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AssignmentRepository assignmentRepository;
    private final GradeRepository gradeRepository;

    public CollegeDataSeeder(
            ObjectMapper objectMapper,
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            AssignmentRepository assignmentRepository,
            GradeRepository gradeRepository
    ) {
        this.objectMapper = objectMapper;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.assignmentRepository = assignmentRepository;
        this.gradeRepository = gradeRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (studentRepository.count() > 0) {
            return;
        }

        try (InputStream inputStream = new ClassPathResource("college-fake-data.json").getInputStream()) {
            SeedData seedData = objectMapper.readValue(inputStream, SeedData.class);

            Map<String, Student> studentsByEmail = new HashMap<>();
            for (StudentSeed studentSeed : seedData.students()) {
                Student student = Student.builder()
                        .firstName(studentSeed.firstName())
                        .lastName(studentSeed.lastName())
                        .email(studentSeed.email())
                        .faculty(studentSeed.faculty())
                        .year(studentSeed.year())
                        .build();
                studentsByEmail.put(studentSeed.email(), studentRepository.save(student));
            }

            Map<String, Course> coursesByCode = new HashMap<>();
            for (CourseSeed courseSeed : seedData.courses()) {
                Course course = Course.builder()
                        .code(courseSeed.code())
                        .name(courseSeed.name())
                        .lecturer(courseSeed.lecturer())
                        .credits(courseSeed.credits())
                        .build();
                coursesByCode.put(courseSeed.code(), courseRepository.save(course));
            }

            for (EnrollmentSeed enrollmentSeed : seedData.enrollments()) {
                Enrollment enrollment = Enrollment.builder()
                        .student(studentsByEmail.get(enrollmentSeed.studentEmail()))
                        .course(coursesByCode.get(enrollmentSeed.courseCode()))
                        .finalGrade(enrollmentSeed.finalGrade())
                        .build();
                enrollmentRepository.save(enrollment);
            }

            Map<String, Assignment> assignmentsByTitle = new HashMap<>();
            for (AssignmentSeed assignmentSeed : seedData.assignments()) {
                Assignment assignment = Assignment.builder()
                        .course(coursesByCode.get(assignmentSeed.courseCode()))
                        .title(assignmentSeed.title())
                        .description(assignmentSeed.description())
                        .dueDate(LocalDate.parse(assignmentSeed.dueDate()))
                        .maxScore(assignmentSeed.maxScore())
                        .build();
                assignmentsByTitle.put(assignmentSeed.title(), assignmentRepository.save(assignment));
            }

            for (GradeSeed gradeSeed : seedData.grades()) {
                Grade grade = Grade.builder()
                        .student(studentsByEmail.get(gradeSeed.studentEmail()))
                        .assignment(assignmentsByTitle.get(gradeSeed.assignmentTitle()))
                        .score(gradeSeed.score())
                        .feedback(gradeSeed.feedback())
                        .build();
                gradeRepository.save(grade);
            }
        }
    }

    public record SeedData(
            List<StudentSeed> students,
            List<CourseSeed> courses,
            List<EnrollmentSeed> enrollments,
            List<AssignmentSeed> assignments,
            List<GradeSeed> grades
    ) {
    }

    public record StudentSeed(String firstName, String lastName, String email, String faculty, Integer year) {
    }

    public record CourseSeed(String code, String name, String lecturer, Integer credits) {
    }

    public record EnrollmentSeed(String studentEmail, String courseCode, Double finalGrade) {
    }

    public record AssignmentSeed(String courseCode, String title, String description, String dueDate, Double maxScore) {
    }

    public record GradeSeed(String studentEmail, String assignmentTitle, Double score, String feedback) {
    }
}
