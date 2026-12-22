package com.managertask.student_management.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EnrolledCourseDto {

    private Long courseId;
    private String courseName;
    private String description;
    private BigDecimal fees;
    private LocalDate enrollmentDate;

    public EnrolledCourseDto() {
    }

    public EnrolledCourseDto(Long courseId, String courseName, String description,
                             BigDecimal fees, LocalDate enrollmentDate) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.description = description;
        this.fees = fees;
        this.enrollmentDate = enrollmentDate;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getFees() {
        return fees;
    }

    public void setFees(BigDecimal fees) {
        this.fees = fees;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }
}