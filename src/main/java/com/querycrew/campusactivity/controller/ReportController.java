package com.querycrew.campusactivity.controller;

import com.querycrew.campusactivity.model.Activity;
import com.querycrew.campusactivity.model.Registration;
import com.querycrew.campusactivity.repository.ActivityRepository;
import com.querycrew.campusactivity.repository.RegistrationRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ActivityRepository activityRepository;
    private final RegistrationRepository registrationRepository;

    public ReportController(ActivityRepository activityRepository, RegistrationRepository registrationRepository) {
        this.activityRepository = activityRepository;
        this.registrationRepository = registrationRepository;
    }

    @GetMapping
    public String activityReports(Model model) {
        List<ActivityReportRow> reportRows = new ArrayList<>();

        for (Activity activity : activityRepository.findAll()) {
            List<Registration> registrations = registrationRepository.findByActivityId(activity.getId());
            long registeredCount = registrations.stream()
                    .filter(registration -> "REGISTERED".equals(registration.getStatus()))
                    .count();
            long cancelledCount = registrations.stream()
                    .filter(registration -> "CANCELLED".equals(registration.getStatus()))
                    .count();
            long presentCount = countAttendance(registrations, "PRESENT");
            long absentCount = countAttendance(registrations, "ABSENT");
            long pendingCount = Math.max(0, registeredCount - presentCount - absentCount);
            long remainingSeats = Math.max(0, activity.getCapacity() - registeredCount);
            long attendanceRate = registeredCount == 0 ? 0 : Math.round((presentCount * 100.0) / registeredCount);
            long capacityUsage = activity.getCapacity() == 0 ? 0 : Math.round((registeredCount * 100.0) / activity.getCapacity());

            reportRows.add(new ActivityReportRow(
                    activity,
                    registeredCount,
                    cancelledCount,
                    presentCount,
                    absentCount,
                    pendingCount,
                    remainingSeats,
                    attendanceRate,
                    capacityUsage));
        }

        model.addAttribute("reportRows", reportRows);
        return "reports/activity";
    }

    private long countAttendance(List<Registration> registrations, String attendanceStatus) {
        return registrations.stream()
                .filter(registration -> "REGISTERED".equals(registration.getStatus()))
                .filter(registration -> registration.getAttendance() != null)
                .filter(registration -> attendanceStatus.equals(registration.getAttendance().getAttendanceStatus()))
                .count();
    }

    public static class ActivityReportRow {
        private final Activity activity;
        private final long registeredCount;
        private final long cancelledCount;
        private final long presentCount;
        private final long absentCount;
        private final long pendingCount;
        private final long remainingSeats;
        private final long attendanceRate;
        private final long capacityUsage;

        public ActivityReportRow(
                Activity activity,
                long registeredCount,
                long cancelledCount,
                long presentCount,
                long absentCount,
                long pendingCount,
                long remainingSeats,
                long attendanceRate,
                long capacityUsage) {
            this.activity = activity;
            this.registeredCount = registeredCount;
            this.cancelledCount = cancelledCount;
            this.presentCount = presentCount;
            this.absentCount = absentCount;
            this.pendingCount = pendingCount;
            this.remainingSeats = remainingSeats;
            this.attendanceRate = attendanceRate;
            this.capacityUsage = capacityUsage;
        }

        public Activity getActivity() {
            return activity;
        }

        public long getRegisteredCount() {
            return registeredCount;
        }

        public long getCancelledCount() {
            return cancelledCount;
        }

        public long getPresentCount() {
            return presentCount;
        }

        public long getAbsentCount() {
            return absentCount;
        }

        public long getPendingCount() {
            return pendingCount;
        }

        public long getRemainingSeats() {
            return remainingSeats;
        }

        public long getAttendanceRate() {
            return attendanceRate;
        }

        public long getCapacityUsage() {
            return capacityUsage;
        }
    }
}
