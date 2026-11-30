package com.student.studentapi.service;

import com.student.studentapi.dto.CreateStudentRequest;
import com.student.studentapi.dto.StudentResponse;
import com.student.studentapi.execption.DuplicateEmail;
import com.student.studentapi.execption.StudentNotFound;
import com.student.studentapi.model.Student;
import com.student.studentapi.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student sampleStudent;
    private CreateStudentRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleStudent = new Student();
        sampleStudent.setId(1);
        sampleStudent.setFirstName("Ade");
        sampleStudent.setLastName("Bello");
        sampleStudent.setEmail("ade.bello@example.com");
        sampleStudent.setLevel("300LVL");
        sampleStudent.setDepartmentId(101);

        sampleRequest = new CreateStudentRequest();
        sampleRequest.setFirstName("Ade");
        sampleRequest.setLastName("Bello");
        sampleRequest.setEmail("ade.bello@example.com");
        sampleRequest.setLevel("300LVL");
        sampleRequest.setDepartmentId(101);
    }

    @Test
    void createStudent_savesAndReturnsResponse_whenEmailIsUnique() {
        when(studentRepository.existsByEmail(sampleRequest.getEmail())).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(sampleStudent);

        StudentResponse response = studentService.createStudent(sampleRequest);

        assertNotNull(response);
        assertEquals(1, response.getId());
        assertEquals("Ade", response.getFirstName());
        assertEquals("ade.bello@example.com", response.getEmail());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void createStudent_throwsDuplicateEmail_whenEmailAlreadyExists() {
        when(studentRepository.existsByEmail(sampleRequest.getEmail())).thenReturn(true);

        assertThrows(DuplicateEmail.class, () -> studentService.createStudent(sampleRequest));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void getStudentById_returnsStudent_whenFound() {
        when(studentRepository.findById(1)).thenReturn(Optional.of(sampleStudent));

        StudentResponse response = studentService.getStudentById(1);

        assertEquals(1, response.getId());
        assertEquals("Bello", response.getLastName());
    }

    @Test
    void getStudentById_throwsStudentNotFound_whenMissing() {
        when(studentRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(StudentNotFound.class, () -> studentService.getStudentById(99));
    }

    @Test
    void getAllStudents_returnsMappedList() {
        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent));

        List<StudentResponse> students = studentService.getAllStudents();

        assertEquals(1, students.size());
        assertEquals("Ade", students.get(0).getFirstName());
    }

    @Test
    void countByLevel_countsMatchingLevelCaseInsensitive() {
        Student second = new Student();
        second.setId(2);
        second.setLevel("300lvl");

        Student third = new Student();
        third.setId(3);
        third.setLevel("200LVL");

        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent, second, third));

        assertEquals(2, studentService.countByLevel("300LVL"));
        assertEquals(1, studentService.countByLevel("200LVL"));
    }

    @Test
    void updateStudent_updatesAndReturnsResponse_whenValid() {
        CreateStudentRequest updatedRequest = new CreateStudentRequest();
        updatedRequest.setFirstName("Tunde");
        updatedRequest.setLastName("Bello");
        updatedRequest.setEmail("tunde.bello@example.com");
        updatedRequest.setLevel("400LVL");
        updatedRequest.setDepartmentId(102);

        Student updatedEntity = new Student();
        updatedEntity.setId(1);
        updatedEntity.setFirstName("Tunde");
        updatedEntity.setLastName("Bello");
        updatedEntity.setEmail("tunde.bello@example.com");
        updatedEntity.setLevel("400LVL");
        updatedEntity.setDepartmentId(102);

        when(studentRepository.findById(1)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.existsByEmailAndIdNot("tunde.bello@example.com", 1)).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(updatedEntity);

        StudentResponse response = studentService.updateStudent(1, updatedRequest);

        assertEquals("Tunde", response.getFirstName());
        assertEquals("400LVL", response.getLevel());
        assertEquals(102, response.getDepartmentId());
    }

    @Test
    void updateStudent_throwsDuplicateEmail_whenEmailBelongsToAnotherStudent() {
        when(studentRepository.findById(1)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.existsByEmailAndIdNot(sampleRequest.getEmail(), 1)).thenReturn(true);

        assertThrows(DuplicateEmail.class, () -> studentService.updateStudent(1, sampleRequest));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void deleteStudent_deletesRecord_whenStudentExists() {
        when(studentRepository.existsById(1)).thenReturn(true);

        studentService.deleteStudent(1);

        verify(studentRepository).deleteById(1);
    }

    @Test
    void deleteStudent_throwsStudentNotFound_whenMissing() {
        when(studentRepository.existsById(99)).thenReturn(false);

        assertThrows(StudentNotFound.class, () -> studentService.deleteStudent(99));
        verify(studentRepository, never()).deleteById(any());
    }
}