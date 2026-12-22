package com.managertask.student_management.service;

import com.managertask.student_management.dto.EnrolledStudentSummaryDto;
import com.managertask.student_management.dto.EnrollmentDetailsDto;
import com.managertask.student_management.dto.EnrollmentDto;
import org.springframework.data.domain.Page;

public interface EnrollmentService {

    void enrollStudentToCourses(EnrollmentDto enrollmentDto);

    Page<EnrolledStudentSummaryDto> getEnrolledStudents(int page, int size);

    EnrollmentDetailsDto getEnrollmentDetailsByStudentId(Long studentId);
}