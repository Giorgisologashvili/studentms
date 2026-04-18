package com.george.studentms.service;

import com.george.studentms.Entity.Student;
import com.george.studentms.dto.StudentForm;
import com.george.studentms.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }
    public Student getStudentById(long id ){
        return studentRepository.findById(id).orElseThrow(() -> new RuntimeException("Student with id " + id + " not found"));
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student createStudent(StudentForm form, String photoFileName) {
        Student student = Student.builder()
                .firstName(form.getFirstName())
                .lastName(form.getLastName())
                .email(form.getEmail())
                .faculty(form.getFaculty())
                .year(form.getYear())
                .photoFileName(photoFileName)
                .build();
        return studentRepository.save(student);
    }
}
