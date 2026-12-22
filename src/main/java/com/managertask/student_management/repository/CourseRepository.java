package com.managertask.student_management.repository;

import com.managertask.student_management.model.Courses;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Courses, Long> {

    long countByActiveTrue();

    boolean existsByCourseCodeIgnoreCase(String courseCode);

    boolean existsByCourseCodeIgnoreCaseAndIdNot(String courseCode, Long id);

    Page<Courses> findByActiveTrue(Pageable pageable);

    Optional<Courses> findByIdAndActiveTrue(Long id);

    List<Courses> findByActiveTrue(Sort sort);

}