package com.managertask.student_management.dto;

import java.util.List;

public class DashboardDto {

    private long totalStudents;
    private long totalCourses;
    private String topPerformingCourse;
    private long enrolledThisMonth;
    private List<RecentEnrollmentDto> recentEnrollments;

    public DashboardDto() {
    }

    public DashboardDto(long totalStudents, long totalCourses, String topPerformingCourse,
                        long enrolledThisMonth, List<RecentEnrollmentDto> recentEnrollments) {
        this.totalStudents = totalStudents;
        this.totalCourses = totalCourses;
        this.topPerformingCourse = topPerformingCourse;
        this.enrolledThisMonth = enrolledThisMonth;
        this.recentEnrollments = recentEnrollments;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalCourses() {
        return totalCourses;
    }

    public void setTotalCourses(long totalCourses) {
        this.totalCourses = totalCourses;
    }

    public String getTopPerformingCourse() {
        return topPerformingCourse;
    }

    public void setTopPerformingCourse(String topPerformingCourse) {
        this.topPerformingCourse = topPerformingCourse;
    }

    public long getEnrolledThisMonth() {
        return enrolledThisMonth;
    }

    public void setEnrolledThisMonth(long enrolledThisMonth) {
        this.enrolledThisMonth = enrolledThisMonth;
    }

    public List<RecentEnrollmentDto> getRecentEnrollments() {
        return recentEnrollments;
    }

    public void setRecentEnrollments(List<RecentEnrollmentDto> recentEnrollments) {
        this.recentEnrollments = recentEnrollments;
    }
}