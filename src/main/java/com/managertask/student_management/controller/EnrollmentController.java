package com.managertask.student_management.controller;

import com.managertask.student_management.dto.EnrolledStudentSummaryDto;
import com.managertask.student_management.dto.EnrollmentDetailsDto;
import com.managertask.student_management.dto.EnrollmentDto;
import com.managertask.student_management.model.Courses;
import com.managertask.student_management.model.Students;
import com.managertask.student_management.repository.CourseRepository;
import com.managertask.student_management.repository.StudentRepository;
import com.managertask.student_management.service.EnrollmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/enrollments")
public class EnrollmentController {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentController.class);

    private final EnrollmentService enrollmentService;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentController(EnrollmentService enrollmentService,
                                StudentRepository studentRepository,
                                CourseRepository courseRepository) {
        this.enrollmentService = enrollmentService;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping({"", "/showEnroll"})
    public String showEnrollCourseForm(Model model) {
        List<Students> activeStudents = studentRepository.findAll().stream()
                .filter(Students::isActive)
                .toList();
        List<Courses> activeCourses = courseRepository.findAll().stream()
                .filter(Courses::isActive)
                .toList();

        model.addAttribute("enrollmentDto", new EnrollmentDto());
        model.addAttribute("students", activeStudents);
        model.addAttribute("courses", activeCourses);
        return "enroll-course";
    }

    @PostMapping
    public String enrollStudentToCourses(
            @ModelAttribute("enrollmentDto") EnrollmentDto enrollmentDto,
            RedirectAttributes redirectAttributes) {
        try {
            enrollmentService.enrollStudentToCourses(enrollmentDto);
            redirectAttributes.addFlashAttribute("successMessage", "Student enrolled successfully.");
            return "redirect:/enrollments/enrollmentList?page=0&size=3";
        } catch (IllegalArgumentException e) {
            log.warn("Enrollment failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/enrollments/showEnroll";
        }
    }

    @GetMapping("/enrollmentList")
    public String listEnrolledStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            Model model) {

        Page<EnrolledStudentSummaryDto> enrolledPage =
                enrollmentService.getEnrolledStudents(page, size);

        model.addAttribute("enrolledStudents", enrolledPage.getContent());
        model.addAttribute("currentPage", enrolledPage.getNumber());
        model.addAttribute("totalPages", enrolledPage.getTotalPages());
        model.addAttribute("totalItems", enrolledPage.getTotalElements());
        model.addAttribute("pageSize", enrolledPage.getSize());

        return "enrolled-students";
    }

    @GetMapping("/{studentId:\\d+}")
    public String getEnrollmentDetails(@PathVariable Long studentId, Model model) {
        EnrollmentDetailsDto details = enrollmentService.getEnrollmentDetailsByStudentId(studentId);
        model.addAttribute("enrollment", details);
        return "enrollment-details";
    }
}