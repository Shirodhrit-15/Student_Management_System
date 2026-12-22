package com.managertask.student_management.service.imp;

import com.managertask.student_management.dto.DashboardDto;
import com.managertask.student_management.dto.RecentEnrollmentDto;
import com.managertask.student_management.repository.CourseRepository;
import com.managertask.student_management.repository.EnrollmentRepository;
import com.managertask.student_management.repository.StudentRepository;
import com.managertask.student_management.service.DashboardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardServiceImpl.class);
    private static final int RECENT_LIMIT = 5;

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public DashboardServiceImpl(StudentRepository studentRepository,
                                CourseRepository courseRepository,
                                EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardDto getDashboardDto() {
        log.info("Fetching dashboard metrics");

        long totalStudents = studentRepository.countByActiveTrue();
        long totalCourses = courseRepository.countByActiveTrue();

        List<String> topCourses = enrollmentRepository
                .findTopPerformingCourseNames(PageRequest.of(0, 1));
        String topPerformingCourse = topCourses.isEmpty() ? "N/A" : topCourses.get(0);

        YearMonth currentMonth = YearMonth.now();
        long enrolledThisMonth = enrollmentRepository.countDistinctEnrolledStudentsBetween(
                currentMonth.atDay(1),
                currentMonth.atEndOfMonth()
        );

        List<RecentEnrollmentDto> recentEnrollments = enrollmentRepository
                .findRecentEnrollments(PageRequest.of(0, RECENT_LIMIT))
                .stream()
                .map(e -> new RecentEnrollmentDto(
                        e.getStudent().getId(),
                        e.getStudent().getFirstName() + " " + e.getStudent().getLastName(),
                        e.getCourse().getCourseName(),
                        e.getEnrollmentDate(),
                        e.getCourse().getDuration() // Verify getter/type in Courses.java
                ))
                .toList();

        return new DashboardDto(
                totalStudents,
                totalCourses,
                topPerformingCourse,
                enrolledThisMonth,
                recentEnrollments
        );
    }
}