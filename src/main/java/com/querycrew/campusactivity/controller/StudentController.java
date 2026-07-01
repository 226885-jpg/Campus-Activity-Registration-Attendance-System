package com.querycrew.campusactivity.controller;

import com.querycrew.campusactivity.model.Student;
import com.querycrew.campusactivity.repository.RegistrationRepository;
import com.querycrew.campusactivity.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository studentRepository;
    private final RegistrationRepository registrationRepository;

    public StudentController(StudentRepository studentRepository, RegistrationRepository registrationRepository) {
        this.studentRepository = studentRepository;
        this.registrationRepository = registrationRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        if (keyword == null || keyword.isBlank()) {
            model.addAttribute("students", studentRepository.findAll());
        } else {
            model.addAttribute("students",
                    studentRepository.findByStudentNameContainingIgnoreCaseOrProgrammeContainingIgnoreCase(keyword, keyword));
        }
        model.addAttribute("keyword", keyword);
        return "students/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("pageTitle", "Add Student");
        return "students/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Student student, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", student.getId() == null ? "Add Student" : "Edit Student");
            return "students/form";
        }
        studentRepository.save(student);
        return "redirect:/students";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        model.addAttribute("student", student);
        model.addAttribute("pageTitle", "Edit Student");
        return "students/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        if (registrationRepository.countByStudent(student) > 0) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "This student has registration records. Delete or cancel the registrations first.");
            return "redirect:/students";
        }

        studentRepository.delete(student);
        redirectAttributes.addFlashAttribute("successMessage", "Student record has been deleted.");
        return "redirect:/students";
    }
}
