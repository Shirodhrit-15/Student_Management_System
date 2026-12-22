package com.managertask.student_management.controller;

import com.managertask.student_management.dto.CourseDto;
import com.managertask.student_management.service.CourseService;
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
@RequestMapping("/courses")
public class CourseController {

    private static final Logger log = LoggerFactory.getLogger(CourseController.class);

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public String listCourses(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "2") int size,
                              Model model) {
        Page<CourseDto> courses = courseService.getCourses(page, size);
        model.addAttribute("courses", courses);
        return "courses";
    }

    @GetMapping("/new")
    public String showCreateCourse(Model model) {
        model.addAttribute("courseDto", new CourseDto());
        return "add-course";
    }

    @PostMapping
    public String createCourse(@Valid @ModelAttribute("courseDto") CourseDto courseDto,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (courseService.existsByCourseCode(courseDto.getCourseCode())) {
            result.rejectValue("courseCode", "error.courseDto", "Course code already exists");
        }

        if (result.hasErrors()) {
            return "add-course";
        }

        courseService.createCourse(courseDto);
        redirectAttributes.addFlashAttribute("successMessage", "Course created successfully!");
        return "redirect:/courses";
    }

    @GetMapping("/{id}")
    public String viewCourse(@PathVariable Long id, Model model) {
        CourseDto course = courseService.getCourseById(id);
        model.addAttribute("course", course);
        return "view-course";
    }

    @GetMapping("/{id}/edit")
    public String showEditCourse(@PathVariable Long id, Model model) {
        CourseDto courseDto = courseService.getCourseById(id);
        model.addAttribute("courseDto", courseDto);
        return "edit-course";
    }

    @PostMapping("/{id}/edit")
    public String updateCourse(@PathVariable Long id,
                               @Valid @ModelAttribute("courseDto") CourseDto courseDto,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (courseService.existsByCourseCodeAndIdNot(courseDto.getCourseCode(), id)) {
            result.rejectValue("courseCode", "error.courseDto", "Course code already exists");
        }

        if (result.hasErrors()) {
            courseDto.setId(id);
            return "edit-course";
        }

        courseService.updateCourse(id, courseDto);
        redirectAttributes.addFlashAttribute("successMessage", "Course updated successfully!");
        return "redirect:/courses";
    }

}