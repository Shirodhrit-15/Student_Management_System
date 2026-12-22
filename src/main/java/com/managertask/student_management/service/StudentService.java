package com.managertask.student_management.service;

import com.managertask.student_management.dto.StudentDto;
import com.managertask.student_management.model.Students;
import org.springframework.data.domain.Page;

import java.util.List;

public interface StudentService {

    Page<StudentDto> getStudents(int page, int size);

    StudentDto createStudent(StudentDto studentDto);

    StudentDto getStudentById(Long id);

    StudentDto updateStudent(Long id, StudentDto studentDto);

    void deleteStudent(Long id);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);
     List<Students> getAllStudents();
}