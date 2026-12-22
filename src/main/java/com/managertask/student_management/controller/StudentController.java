package com.managertask.student_management.controller;

import com.managertask.student_management.dto.StudentDto;
import com.managertask.student_management.service.StudentService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/students")
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public String listStudents(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "5") int size,
                               Model model) {
        log.info("GET /students - showing student list page: {}, size: {}", page, size);
        Page<StudentDto> students = studentService.getStudents(page, size);
        model.addAttribute("students", students);
        return "students";
    }

    @GetMapping("/new")
    public String showCreateStudent(Model model) {
        log.info("GET /students/new - showing create student page");
        model.addAttribute("studentDto", new StudentDto());
        return "add-student";
    }

    @PostMapping
    public String createStudent(@Valid @ModelAttribute("studentDto") StudentDto studentDto,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        log.info("POST /students - create student request received");

        if (studentService.existsByEmail(studentDto.getEmail())) {
            log.warn("POST /students - duplicate email: {}", studentDto.getEmail());
            bindingResult.rejectValue("email", "error.studentDto", "Email already exists");
        }

        if (studentService.existsByPhoneNumber(studentDto.getPhoneNumber())) {
            log.warn("POST /students - duplicate phone number: {}", studentDto.getPhoneNumber());
            bindingResult.rejectValue("phoneNumber", "error.studentDto", "Phone number already exists");
        }

        if (bindingResult.hasErrors()) {
            log.warn("POST /students - validation failed");
            return "add-student";
        }

        studentService.createStudent(studentDto);
        redirectAttributes.addFlashAttribute("successMessage", "Student created successfully!");
        log.info("POST /students - student created successfully");
        return "redirect:/students";
    }

    @GetMapping("/{id}")
    public String viewStudent(@PathVariable Long id,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        log.info("GET /students/{} - viewing student details", id);
        try {
            StudentDto student = studentService.getStudentById(id);
            model.addAttribute("student", student);
            return "view-student";
        } catch (EntityNotFoundException ex) {
            log.warn("GET /students/{} - {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
            return "redirect:/students";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditStudent(@PathVariable Long id,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        log.info("GET /students/{}/edit - showing edit student page", id);
        try {
            StudentDto studentDto = studentService.getStudentById(id);
            model.addAttribute("studentDto", studentDto);
            return "edit-student";
        } catch (EntityNotFoundException ex) {
            log.warn("GET /students/{}/edit - {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
            return "redirect:/students";
        }
    }

    @PostMapping("/{id}/edit")
    public String updateStudent(@PathVariable Long id,
                                @Valid @ModelAttribute("studentDto") StudentDto studentDto,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        log.info("POST /students/{}/edit - updating student details", id);

        if (studentService.existsByEmailAndIdNot(studentDto.getEmail(), id)) {
            log.warn("POST /students/{}/edit - duplicate email: {}", id, studentDto.getEmail());
            bindingResult.rejectValue("email", "error.studentDto", "Email already exists");
        }

        if (studentService.existsByPhoneNumberAndIdNot(studentDto.getPhoneNumber(), id)) {
            log.warn("POST /students/{}/edit - duplicate phone number: {}", id, studentDto.getPhoneNumber());
            bindingResult.rejectValue("phoneNumber", "error.studentDto", "Phone number already exists");
        }

        if (bindingResult.hasErrors()) {
            log.warn("POST /students/{}/edit - validation failed", id);
            studentDto.setId(id);
            return "edit-student";
        }

        try {
            studentService.updateStudent(id, studentDto);
            redirectAttributes.addFlashAttribute("successMessage", "Student updated successfully!");
            log.info("POST /students/{}/edit - student updated successfully", id);
        } catch (EntityNotFoundException ex) {
            log.warn("POST /students/{}/edit - {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/students";
    }

    @PostMapping("/{id}/delete")
    public String deleteStudent(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        log.info("POST /students/{}/delete - delete student request received", id);
        try {
            studentService.deleteStudent(id);
            redirectAttributes.addFlashAttribute("successMessage", "Student deleted successfully!");
            log.info("POST /students/{}/delete - student deleted successfully", id);
        } catch (EntityNotFoundException ex) {
            log.warn("POST /students/{}/delete - {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/students";
    }
}