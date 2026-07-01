package com.querycrew.campusactivity.controller;

import com.querycrew.campusactivity.model.Activity;
import com.querycrew.campusactivity.model.Registration;
import com.querycrew.campusactivity.repository.ActivityRepository;
import com.querycrew.campusactivity.repository.AttendanceRepository;
import com.querycrew.campusactivity.repository.RegistrationRepository;
import com.querycrew.campusactivity.repository.StudentRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final StudentRepository studentRepository;
    private final ActivityRepository activityRepository;
    private final RegistrationRepository registrationRepository;
    private final AttendanceRepository attendanceRepository;

    public DashboardController(
            StudentRepository studentRepository,
            ActivityRepository activityRepository,
            RegistrationRepository registrationRepository,
            AttendanceRepository attendanceRepository) {
        this.studentRepository = studentRepository;
        this.activityRepository = activityRepository;
        this.registrationRepository = registrationRepository;
        this.attendanceRepository = attendanceRepository;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        long registrations = registrationRepository.count();
        long present = attendanceRepository.countByAttendanceStatus("PRESENT");
        long absent = attendanceRepository.countByAttendanceStatus("ABSENT");
        long recorded = present + absent;
        long attendanceRate = recorded == 0 ? 0 : Math.round((present * 100.0) / recorded);
        List<Activity> recentActivities = activityRepository.findTop5ByOrderByActivityDateAsc();
        List<Registration> recentRegistrations = registrationRepository.findTop5ByOrderByRegistrationDateDesc();

        model.addAttribute("totalStudents", studentRepository.count());
        model.addAttribute("totalActivities", activityRepository.count());
        model.addAttribute("totalRegistrations", registrations);
        model.addAttribute("attendanceRate", attendanceRate);
        model.addAttribute("recentActivities", recentActivities);
        model.addAttribute("recentRegistrations", recentRegistrations);
        model.addAttribute("capacityAlerts", buildCapacityAlerts(activityRepository.findAll()));
        model.addAttribute("registeredCounts", buildRegisteredCounts(recentActivities));
        model.addAttribute("remainingSeats", buildRemainingSeats(recentActivities));
        model.addAttribute("registeredCount", registrationRepository.countByStatus("REGISTERED"));
        model.addAttribute("pendingAttendanceCount", Math.max(0, registrationRepository.countByStatus("REGISTERED") - recorded));

        return "dashboard";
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

    private List<CapacityAlert> buildCapacityAlerts(List<Activity> activities) {
        List<CapacityAlert> capacityAlerts = new ArrayList<>();
        for (Activity activity : activities) {
            long registeredCount = registrationRepository.countByActivityAndStatus(activity, "REGISTERED");
            long remainingSeats = Math.max(0, activity.getCapacity() - registeredCount);
            if (remainingSeats <= 5) {
                capacityAlerts.add(new CapacityAlert(activity, registeredCount, remainingSeats));
            }
        }
        return capacityAlerts;
    }

    public static class CapacityAlert {
        private final Activity activity;
        private final long registeredCount;
        private final long remainingSeats;

        public CapacityAlert(Activity activity, long registeredCount, long remainingSeats) {
            this.activity = activity;
            this.registeredCount = registeredCount;
            this.remainingSeats = remainingSeats;
        }

        public Activity getActivity() {
            return activity;
        }

        public long getRegisteredCount() {
            return registeredCount;
        }

        public long getRemainingSeats() {
            return remainingSeats;
        }
    }
}
