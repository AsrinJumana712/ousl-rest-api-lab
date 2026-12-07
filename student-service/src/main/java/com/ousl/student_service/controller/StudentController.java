
package com.ousl.student_service.controller;

import com.ousl.student_service.entity.Student;
import com.ousl.student_service.repository.StudentRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    // DTO class
    public static class StudentDTO {

        private String name;
        private String email;
        private String course;

        public StudentDTO() {
        }

        public StudentDTO(String name, String email, String course) {
            this.name = name;
            this.email = email;
            this.course = course;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getCourse() {
            return course;
        }

        public void setCourse(String course) {
            this.course = course;
        }
    }

    // Convert entity to DTO
    private StudentDTO convertToDTO(Student student) {
        return new StudentDTO(
                student.getName(),
                student.getEmail(),
                student.getCourse()
        );
    }

    // Update entity fields using DTO
    private void updateStudentFromDTO(Student student, StudentDTO dto) {
        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
        student.setCourse(dto.getCourse());
    }

    // Get all students
    @GetMapping
    public List<StudentDTO> getAllStudents() {
        return repository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Add a new student
    @PostMapping
    public StudentDTO addStudent(@RequestBody StudentDTO dto) {

        Student student = new Student();

        updateStudentFromDTO(student, dto);

        Student savedStudent = repository.save(student);

        return convertToDTO(savedStudent);
    }

    // Get student by ID
    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getStudentById(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(student -> ResponseEntity.ok(convertToDTO(student)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Update student
    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentDTO dto) {

        return repository.findById(id)
                .map(student -> {

                    updateStudentFromDTO(student, dto);

                    Student updatedStudent = repository.save(student);

                    return ResponseEntity.ok(
                            convertToDTO(updatedStudent)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete student
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
