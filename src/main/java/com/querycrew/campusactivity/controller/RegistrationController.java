package com.querycrew.campusactivity.controller;

import com.querycrew.campusactivity.model.Activity;
import com.querycrew.campusactivity.model.Registration;
import com.querycrew.campusactivity.model.Student;
import com.querycrew.campusactivity.repository.ActivityRepository;
import com.querycrew.campusactivity.repository.AttendanceRepository;
import com.querycrew.campusactivity.repository.RegistrationRepository;
import com.querycrew.campusactivity.repository.StudentRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registrations")
public class RegistrationController {

    private final RegistrationRepository registrationRepository;
    private final StudentRepository studentRepository;
    private final ActivityRepository activityRepository;
    private final AttendanceRepository attendanceRepository;

    public RegistrationController(
            RegistrationRepository registrationRepository,
            StudentRepository studentRepository,
            ActivityRepository activityRepository,
            AttendanceRepository attendanceRepository) {
        this.registrationRepository = registrationRepository;
        this.studentRepository = studentRepository;
        this.activityRepository = activityRepository;
        this.attendanceRepository = attendanceRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("registrations", registrationRepository.findAll());
        return "registrations/list";
    }

    @GetMapping("/new")
    public String form(Model model) {
        List<Activity> activities = activityRepository.findAll();
        model.addAttribute("students", studentRepository.findAll());
        model.addAttribute("activities", activities);
        model.addAttribute("registeredCounts", buildRegisteredCounts(activities));
        model.addAttribute("remainingSeats", buildRemainingSeats(activities));
        return "registrations/form";
    }

    @PostMapping
    public String save(
            @RequestParam Long studentId,
            @RequestParam Long activityId,
            RedirectAttributes redirectAttributes) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found"));

        if (registrationRepository.existsByStudentAndActivity(student, activity)) {
            redirectAttributes.addFlashAttribute("errorMessage", "This student is already registered for the selected activity.");
            return "redirect:/registrations/new";
        }

        long registeredCount = registrationRepository.countByActivityAndStatus(activity, "REGISTERED");
        if (registeredCount >= activity.getCapacity()) {
            redirectAttributes.addFlashAttribute("errorMessage", "This activity is already full. Please choose another activity.");
            return "redirect:/registrations/new";
        }

        Registration registration = new Registration();
        registration.setStudent(student);
        registration.setActivity(activity);
        registration.setStatus("REGISTERED");
        registrationRepository.save(registration);

        redirectAttributes.addFlashAttribute("successMessage", "Registration has been created successfully.");
        return "redirect:/registrations";
    }

    @PostMapping("/cancel")
    public String cancel(@RequestParam Long registrationId, RedirectAttributes redirectAttributes) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));
        attendanceRepository.findByRegistration(registration).ifPresent(attendance -> {
            registration.setAttendance(null);
            attendanceRepository.delete(attendance);
        });
        registration.setStatus("CANCELLED");
        registrationRepository.save(registration);
        redirectAttributes.addFlashAttribute("successMessage", "Registration has been cancelled and the seat is released.");
        return "redirect:/registrations";
    }

    @PostMapping("/reactivate")
    public String reactivate(@RequestParam Long registrationId, RedirectAttributes redirectAttributes) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));
        Activity activity = registration.getActivity();
        long registeredCount = registrationRepository.countByActivityAndStatus(activity, "REGISTERED");

        if (registeredCount >= activity.getCapacity()) {
            redirectAttributes.addFlashAttribute("errorMessage", "This registration cannot be reactivated because the activity is already full.");
            return "redirect:/registrations";
        }

        registration.setStatus("REGISTERED");
        registrationRepository.save(registration);
        redirectAttributes.addFlashAttribute("successMessage", "Registration has been reactivated successfully.");
        return "redirect:/registrations";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long registrationId, RedirectAttributes redirectAttributes) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));
        attendanceRepository.findByRegistration(registration).ifPresent(attendanceRepository::delete);
        registrationRepository.delete(registration);
        redirectAttributes.addFlashAttribute("successMessage", "Registration record has been deleted.");
        return "redirect:/registrations";
    }

    private Map<Long, Long> buildRegisteredCounts(List<Activity> activities) {
        Map<Long, Long> registeredCounts = new HashMap<>();
        for (Activity activity : activities) {
            registeredCounts.put(activity.getId(), registrationRepository.countByActivityAndStatus(activity, "REGISTERED"));
        }
        return registeredCounts;
    }

    private Map<Long, Long> buildRemainingSeats(List<Activity> activities) {
        Map<Long, Long> remainingSeats = new HashMap<>();
        for (Activity activity : activities) {
            long registeredCount = registrationRepository.countByActivityAndStatus(activity, "REGISTERED");
            remainingSeats.put(activity.getId(), Math.max(0, activity.getCapacity() - registeredCount));
        }
        return remainingSeats;
    }
}
