package com.managertask.student_management.repository;

import com.managertask.student_management.model.Enrollment;
import com.managertask.student_management.model.Students;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentIdAndCourseIdAndActiveTrue(Long studentId, Long courseId);

    List<Enrollment> findByStudentId(Long studentId);

    List<Enrollment> findByStudentIdAndActiveTrue(Long studentId);

    @Query(
            value = "SELECT s FROM Students s " +
                    "WHERE s.active = true AND EXISTS (" +
                    "    SELECT e.id FROM Enrollment e " +
                    "    WHERE e.student = s AND e.active = true AND e.course.active = true" +
                    ") ORDER BY s.id DESC",
            countQuery = "SELECT COUNT(s) FROM Students s " +
                    "WHERE s.active = true AND EXISTS (" +
                    "    SELECT e.id FROM Enrollment e " +
                    "    WHERE e.student = s AND e.active = true AND e.course.active = true" +
                    ")"
    )
    Page<Students> findEnrolledStudents(Pageable pageable);

    @Query("SELECT e FROM Enrollment e " +
            "JOIN FETCH e.student s " +
            "JOIN FETCH e.course c " +
            "WHERE e.active = true AND s.active = true AND c.active = true " +
            "AND s.id IN :studentIds")
    List<Enrollment> findActiveEnrollmentsByStudentIds(@Param("studentIds") List<Long> studentIds);

    @Query("SELECT e FROM Enrollment e " +
            "JOIN FETCH e.student s " +
            "JOIN FETCH e.course c " +
            "WHERE e.active = true AND s.active = true AND c.active = true " +
            "AND s.id = :studentId " +
            "ORDER BY e.enrollmentDate DESC, c.id ASC")
    List<Enrollment> findActiveEnrollmentsByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT c.courseName FROM Enrollment e " +
            "JOIN e.student s " +
            "JOIN e.course c " +
            "WHERE e.active = true AND s.active = true AND c.active = true " +
            "GROUP BY c.id, c.courseName " +
            "ORDER BY COUNT(e.id) DESC, c.id ASC")
    List<String> findTopPerformingCourseNames(Pageable pageable);

    @Query("SELECT COUNT(DISTINCT s.id) FROM Enrollment e " +
            "JOIN e.student s " +
            "JOIN e.course c " +
            "WHERE e.active = true AND s.active = true AND c.active = true " +
            "AND e.enrollmentDate >= :startDate AND e.enrollmentDate <= :endDate")
    long countDistinctEnrolledStudentsBetween(@Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate);

    @Query("SELECT e FROM Enrollment e " +
            "JOIN FETCH e.student s " +
            "JOIN FETCH e.course c " +
            "WHERE e.active = true AND s.active = true AND c.active = true " +
            "ORDER BY e.enrollmentDate DESC, e.id DESC")
    List<Enrollment> findRecentEnrollments(Pageable pageable);
}