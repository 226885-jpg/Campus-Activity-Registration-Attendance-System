package com.querycrew.campusactivity.repository;

import com.querycrew.campusactivity.model.Attendance;
import com.querycrew.campusactivity.model.Registration;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByRegistration(Registration registration);

    long countByAttendanceStatus(String attendanceStatus);
}
