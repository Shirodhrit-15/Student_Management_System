package com.managertask.student_management.dto;

import java.math.BigDecimal;

public class EnrolledStudentSummaryDto {

    private Long studentId;
    private String studentName;
    private String email;
    private int coursesCount;
    private BigDecimal totalFee;

    public EnrolledStudentSummaryDto() {
    }

    public EnrolledStudentSummaryDto(Long studentId, String studentName, String email, int coursesCount, BigDecimal totalFee) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.coursesCount = coursesCount;
        this.totalFee = totalFee;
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

    public int getCoursesCount() {
        return coursesCount;
    }

    public void setCoursesCount(int coursesCount) {
        this.coursesCount = coursesCount;
    }

    public BigDecimal getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(BigDecimal totalFee) {
        this.totalFee = totalFee;
    }
}