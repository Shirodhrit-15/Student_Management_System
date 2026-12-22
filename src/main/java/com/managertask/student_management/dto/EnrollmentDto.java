package com.managertask.student_management.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDto {

    @NotNull(message = "Please select a student")
    private Long studentId;

    @NotEmpty(message = "Please select at least one course")
    private List<Long> courseIds = new ArrayList<>();

    public EnrollmentDto() {
    }

    public EnrollmentDto(Long studentId, List<Long> courseIds) {
        this.studentId = studentId;
        this.courseIds = courseIds;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public List<Long> getCourseIds() {
        return courseIds;
    }

    public void setCourseIds(List<Long> courseIds) {
        this.courseIds = courseIds;
    }
}