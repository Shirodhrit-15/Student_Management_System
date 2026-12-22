package com.managertask.student_management.service.imp;

import com.managertask.student_management.dto.EnrolledCourseDto;
import com.managertask.student_management.dto.EnrolledStudentSummaryDto;
import com.managertask.student_management.dto.EnrollmentDetailsDto;
import com.managertask.student_management.dto.EnrollmentDto;
import com.managertask.student_management.model.Courses;
import com.managertask.student_management.model.Enrollment;
import com.managertask.student_management.model.Students;
import com.managertask.student_management.repository.CourseRepository;
import com.managertask.student_management.repository.EnrollmentRepository;
import com.managertask.student_management.repository.StudentRepository;
import com.managertask.student_management.service.EnrollmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentServiceImpl.class);
    private static final int MAX_PAGE_SIZE = 50;

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository,
                                 StudentRepository studentRepository,
                                 CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional
    public void enrollStudentToCourses(EnrollmentDto enrollmentDto) {
        log.info("EnrollmentServiceImpl::enrollStudentToCourses()");
        if (enrollmentDto.getStudentId() == null) {
            throw new IllegalArgumentException("studentId is null");
        }
        if (enrollmentDto.getCourseIds() == null || enrollmentDto.getCourseIds().isEmpty()) {
            throw new IllegalArgumentException("courseIds is null");
        }
        Students students = studentRepository.findById(enrollmentDto.getStudentId())
                .filter(Students::isActive)
                .orElseThrow(() -> new IllegalArgumentException("student not found"));
        List<Long> uniqueCourseIds = enrollmentDto.getCourseIds().stream()
                .distinct()
                .toList();
        List<Enrollment> enrollments = new ArrayList<>();
        for (Long courseId : uniqueCourseIds) {
            Courses course = courseRepository.findById(courseId)
                    .filter(Courses::isActive)
                    .orElseThrow(() -> new IllegalArgumentException("course not found"));
            boolean alreadyEnrolled = enrollmentRepository
                    .existsByStudentIdAndCourseIdAndActiveTrue(students.getId(), courseId);
            if (!alreadyEnrolled) {
                Enrollment enrollment = new Enrollment();
                enrollment.setStudent(students);
                enrollment.setCourse(course);
                enrollment.setEnrollmentDate(LocalDate.now());
                enrollment.setActive(true);
                enrollments.add(enrollment);
            }
        }
        if (enrollments.isEmpty()) {
            throw new IllegalArgumentException("Student is already enrolled");
        }
        enrollmentRepository.saveAll(enrollments);
        log.info("Saved {} enrollment(s) for student id: {}", enrollments.size(), students.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EnrolledStudentSummaryDto> getEnrolledStudents(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize);

        log.info("Fetching enrolled students - page: {}, size: {}", safePage, safeSize);

        Page<Students> studentPage = enrollmentRepository.findEnrolledStudents(pageable);
        if (studentPage.isEmpty()) {
            log.info("No enrolled students found for page: {}, size: {}", safePage, safeSize);
            return new PageImpl<>(List.of(), pageable, studentPage.getTotalElements());
        }

        List<Long> studentIds = studentPage.getContent().stream()
                .map(Students::getId)
                .toList();

        Map<Long, List<Enrollment>> enrollmentsByStudentId = enrollmentRepository
                .findActiveEnrollmentsByStudentIds(studentIds)
                .stream()
                .collect(Collectors.groupingBy(e -> e.getStudent().getId()));

        List<EnrolledStudentSummaryDto> summaries = new ArrayList<>();
        for (Students student : studentPage.getContent()) {
            List<Enrollment> studentEnrollments = enrollmentsByStudentId
                    .getOrDefault(student.getId(), List.of());

            BigDecimal totalFee = BigDecimal.ZERO;
            for (Enrollment e : studentEnrollments) {
                totalFee = totalFee.add(toBigDecimal(e.getCourse().getFees()));
            }

            summaries.add(new EnrolledStudentSummaryDto(
                    student.getId(),
                    student.getFirstName() + " " + student.getLastName(),
                    student.getEmail(),
                    studentEnrollments.size(),
                    totalFee
            ));
        }

        log.info("Fetched {} enrolled student(s) out of {} total",
                summaries.size(), studentPage.getTotalElements());

        return new PageImpl<>(summaries, pageable, studentPage.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public EnrollmentDetailsDto getEnrollmentDetailsByStudentId(Long studentId) {
        if (studentId == null) {
            throw new IllegalArgumentException("studentId is null");
        }

        Students student = studentRepository.findById(studentId)
                .filter(Students::isActive)
                .orElseThrow(() -> new IllegalArgumentException("student not found"));

        List<Enrollment> enrollments = enrollmentRepository
                .findActiveEnrollmentsByStudentId(student.getId());

        List<EnrolledCourseDto> courses = new ArrayList<>();
        BigDecimal totalFee = BigDecimal.ZERO;

        for (Enrollment e : enrollments) {
            Courses course = e.getCourse();
            BigDecimal fee = toBigDecimal(course.getFees());
            totalFee = totalFee.add(fee);

            courses.add(new EnrolledCourseDto(
                    course.getId(),
                    course.getCourseName(),
                    course.getDescription(),
                    fee,
                    e.getEnrollmentDate()
            ));
        }

        log.info("Fetched {} active enrollment(s) for student id: {}", courses.size(), student.getId());

        return new EnrollmentDetailsDto(
                student.getId(),
                student.getFirstName() + " " + student.getLastName(),
                student.getEmail(),
                courses.size(),
                totalFee,
                courses
        );
    }

    private BigDecimal toBigDecimal(Number fee) {
        if (fee == null) {
            return BigDecimal.ZERO;
        }
        if (fee instanceof BigDecimal bd) {
            return bd;
        }
        return BigDecimal.valueOf(fee.doubleValue());
    }
}