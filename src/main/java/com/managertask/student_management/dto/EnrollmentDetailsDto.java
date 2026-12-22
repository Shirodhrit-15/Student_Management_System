package com.managertask.student_management.dto;

import java.math.BigDecimal;
import java.util.List;

public class EnrollmentDetailsDto {

    private Long studentId;
    private String studentName;
    private String email;
    private int totalCourses;
    private BigDecimal totalFee;
    private List<EnrolledCourseDto> courses;

    public EnrollmentDetailsDto() {
    }

    public EnrollmentDetailsDto(Long studentId, String studentName, String email,
                                int totalCourses, BigDecimal totalFee, List<EnrolledCourseDto> courses) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.totalCourses = totalCourses;
        this.totalFee = totalFee;
        this.courses = courses;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getTotalCourses() {
        return totalCourses;
    }

    public void setTotalCourses(int totalCourses) {
        this.totalCourses = totalCourses;
    }

    public BigDecimal getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public List<EnrolledCourseDto> getCourses() {
        return courses;
    }

    public void setCourses(List<EnrolledCourseDto> courses) {
        this.courses = courses;
    }
}