package com.ousl.student_service;

import com.ousl.student_service.entity.Student;
import com.ousl.student_service.repository.StudentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentServiceApplicationTests {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private StudentRepository repository;

        @BeforeEach
        void setUp() {
                repository.deleteAll();
        }

        // Test application context
        @Test
        void contextLoads() {
                assertNotNull(repository);
        }

        // Test GET all students
        @Test
        void getAllStudents() throws Exception {

                repository.save(new Student(
                                "Jumana",
                                "jumana@example.com",
                                "Software Engineering"));

                mockMvc.perform(get("/api/students"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].name").value("Jumana"))
                                .andExpect(jsonPath("$[0].email")
                                                .value("jumana@example.com"));
        }

        // Test POST - Add student
        @Test
        void addStudent() throws Exception {

                String studentJson = """
                                {
                                    "name": "Jumana",
                                    "email": "jumana@example.com",
                                    "course": "Software Engineering"
                                }
                                """;

                mockMvc.perform(post("/api/students")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(studentJson))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.name").value("Jumana"))
                                .andExpect(jsonPath("$.email")
                                                .value("jumana@example.com"));

                assertEquals(1, repository.count());
        }

        // Test GET student by ID
        @Test
        void getStudentById() throws Exception {

                Student student = repository.save(new Student(
                                "Jumana",
                                "jumana@example.com",
                                "Software Engineering"));

                mockMvc.perform(get("/api/students/" + student.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.name").value("Jumana"));
        }

        // Test GET student when ID does not exist
        @Test
        void getStudentByIdNotFound() throws Exception {

                mockMvc.perform(get("/api/students/999"))
                                .andExpect(status().isNotFound());
        }

        // Test PUT - Update student
        @Test
        void updateStudent() throws Exception {

                Student student = repository.save(new Student(
                                "Jumana",
                                "jumana@example.com",
                                "Software Engineering"));

                String updatedJson = """
                                {
                                    "name": "Jumana Updated",
                                    "email": "updated@example.com",
                                    "course": "Computer Science"
                                }
                                """;

                mockMvc.perform(put("/api/students/" + student.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updatedJson))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.name").value("Jumana Updated"))
                                .andExpect(jsonPath("$.email")
                                                .value("updated@example.com"));

                Student updatedStudent = repository.findById(student.getId())
                                .orElseThrow();

                assertEquals("Computer Science", updatedStudent.getCourse());
        }

        // Test PUT when student does not exist
        @Test
        void updateStudentNotFound() throws Exception {

                String updatedJson = """
                                {
                                    "name": "Jumana",
                                    "email": "jumana@example.com",
                                    "course": "Software Engineering"
                                }
                                """;

                mockMvc.perform(put("/api/students/999")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updatedJson))
                                .andExpect(status().isNotFound());
        }

        // Test DELETE student
        @Test
        void deleteStudent() throws Exception {

                Student student = repository.save(new Student(
                                "Jumana",
                                "jumana@example.com",
                                "Software Engineering"));

                mockMvc.perform(delete("/api/students/" + student.getId()))
                                .andExpect(status().isNoContent());

                assertFalse(repository.existsById(student.getId()));
        }

        // Test DELETE when student does not exist
        @Test
        void deleteStudentNotFound() throws Exception {

                mockMvc.perform(delete("/api/students/999"))
                                .andExpect(status().isNotFound());
        }
}
