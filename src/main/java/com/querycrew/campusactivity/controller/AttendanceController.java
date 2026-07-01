package com.querycrew.campusactivity.controller;

import com.querycrew.campusactivity.model.Attendance;
import com.querycrew.campusactivity.model.Registration;
import com.querycrew.campusactivity.repository.ActivityRepository;
import com.querycrew.campusactivity.repository.AttendanceRepository;
import com.querycrew.campusactivity.repository.RegistrationRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceRepository attendanceRepository;
    private final RegistrationRepository registrationRepository;
    private final ActivityRepository activityRepository;

    public AttendanceController(
            AttendanceRepository attendanceRepository,
            RegistrationRepository registrationRepository,
            ActivityRepository activityRepository) {
        this.attendanceRepository = attendanceRepository;
        this.registrationRepository = registrationRepository;
        this.activityRepository = activityRepository;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) String attendanceStatus,
            @RequestParam(required = false) String keyword,
            Model model) {
        List<Registration> registrations = registrationRepository.findByStatus("REGISTERED")
                .stream()
                .filter(registration -> activityId == null || registration.getActivity().getId().equals(activityId))
                .filter(registration -> matchesAttendanceStatus(registration, attendanceStatus))
                .filter(registration -> matchesKeyword(registration, keyword))
                .toList();

        model.addAttribute("registrations", registrations);
        model.addAttribute("activities", activityRepository.findAll());
        model.addAttribute("selectedActivityId", activityId);
        model.addAttribute("selectedAttendanceStatus", attendanceStatus);
        model.addAttribute("keyword", keyword);
        return "attendance/list";
    }

    @PostMapping
    public String mark(
            @RequestParam Long registrationId,
            @RequestParam String attendanceStatus,
            @RequestParam(required = false) String remarks,
            RedirectAttributes redirectAttributes) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));

        if (!"REGISTERED".equals(registration.getStatus())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Attendance can only be marked for active registrations.");
            return "redirect:/attendance";
        }

        Attendance attendance = attendanceRepository.findByRegistration(registration)
                .orElseGet(Attendance::new);
        attendance.setRegistration(registration);
        attendance.setAttendanceStatus(attendanceStatus);
        attendance.setRemarks(remarks);
        attendanceRepository.save(attendance);

        redirectAttributes.addFlashAttribute("successMessage", "Attendance has been updated successfully.");
        return "redirect:/attendance";
    }

    private boolean matchesAttendanceStatus(Registration registration, String attendanceStatus) {
        if (attendanceStatus == null || attendanceStatus.isBlank()) {
            return true;
        }
        String currentStatus = registration.getAttendance() == null
                ? "PENDING"
                : registration.getAttendance().getAttendanceStatus();
        return attendanceStatus.equals(currentStatus);
    }

    private boolean matchesKeyword(Registration registration, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String normalizedKeyword = keyword.toLowerCase(Locale.ROOT);
        return registration.getStudent().getStudentName().toLowerCase(Locale.ROOT).contains(normalizedKeyword)
                || registration.getActivity().getActivityName().toLowerCase(Locale.ROOT).contains(normalizedKeyword);
    }
}
