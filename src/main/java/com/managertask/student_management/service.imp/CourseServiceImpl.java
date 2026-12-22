package com.managertask.student_management.service.imp;

import com.managertask.student_management.dto.CourseDto;
import com.managertask.student_management.model.Courses;
import com.managertask.student_management.repository.CourseRepository;
import com.managertask.student_management.service.CourseService;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private static final Logger log = LoggerFactory.getLogger(CourseServiceImpl.class);

    private final CourseRepository courseRepository;
    private final ModelMapper mapper;

    public CourseServiceImpl(CourseRepository courseRepository, ModelMapper mapper) {
        this.courseRepository = courseRepository;
        this.mapper = mapper;
    }

    @Override
    public CourseDto createCourse(CourseDto courseDto) {
        log.info("Creating course with code: {}", courseDto.getCourseCode());
        Courses course = mapper.map(courseDto, Courses.class);
        Courses savedCourse = courseRepository.save(course);
        return mapper.map(savedCourse, CourseDto.class);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCourseCode(String code) {
        return courseRepository.existsByCourseCodeIgnoreCase(code);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCourseCodeAndIdNot(String code, Long id) {
        return courseRepository.existsByCourseCodeIgnoreCaseAndIdNot(code, id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseDto> getCourses(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        return courseRepository.findByActiveTrue(pageable)
                .map(course -> mapper.map(course, CourseDto.class));
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDto getCourseById(Long id) {
        log.info("Fetching course with id: {}", id);
        Courses course = courseRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + id));
        return mapper.map(course, CourseDto.class);
    }

    @Override
    public CourseDto updateCourse(Long id, CourseDto courseDto) {
        log.info("Updating course with id: {}", id);
        Courses existingCourse = courseRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + id));

        courseDto.setId(id);
        mapper.map(courseDto, existingCourse);

        Courses updatedCourse = courseRepository.save(existingCourse);
        return mapper.map(updatedCourse, CourseDto.class);
    }

    @Override
    public List<CourseDto> getAllCourses() {
        return courseRepository.findByActiveTrue(Sort.by("courseName")).stream()
                .map(course->mapper.map(course, CourseDto.class))
                .collect(Collectors.toList());
    }
}