package com.managertask.student_management.dto;

import java.time.LocalDate;

public class RecentEnrollmentDto {

    private Long studentId;
    private String studentName;
    private String courseName;
    private LocalDate enrollmentDate;
    private String duration;

    public RecentEnrollmentDto() {
    }

    public RecentEnrollmentDto(Long studentId, String studentName, String courseName,
                               LocalDate enrollmentDate, String duration) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseName = courseName;
        this.enrollmentDate = enrollmentDate;
        this.duration = duration;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }
}