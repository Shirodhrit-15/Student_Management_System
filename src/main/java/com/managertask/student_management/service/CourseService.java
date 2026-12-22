package com.managertask.student_management.service;

import com.managertask.student_management.dto.CourseDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface CourseService {
    CourseDto createCourse(CourseDto courseDto);
    boolean existsByCourseCode(String code);
    boolean existsByCourseCodeAndIdNot(String code, Long id);
    Page<CourseDto> getCourses(int page, int size);
    CourseDto getCourseById(Long id);
    CourseDto updateCourse(Long id, CourseDto courseDto);
    List<CourseDto> getAllCourses();
}