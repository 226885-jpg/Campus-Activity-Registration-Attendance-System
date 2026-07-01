package com.querycrew.campusactivity;

import com.querycrew.campusactivity.model.Activity;
import com.querycrew.campusactivity.model.Attendance;
import com.querycrew.campusactivity.model.Registration;
import com.querycrew.campusactivity.model.Student;
import com.querycrew.campusactivity.repository.ActivityRepository;
import com.querycrew.campusactivity.repository.AttendanceRepository;
import com.querycrew.campusactivity.repository.RegistrationRepository;
import com.querycrew.campusactivity.repository.StudentRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final ActivityRepository activityRepository;
    private final RegistrationRepository registrationRepository;
    private final AttendanceRepository attendanceRepository;

    public DataLoader(
            StudentRepository studentRepository,
            ActivityRepository activityRepository,
            RegistrationRepository registrationRepository,
            AttendanceRepository attendanceRepository) {
        this.studentRepository = studentRepository;
        this.activityRepository = activityRepository;
        this.registrationRepository = registrationRepository;
        this.attendanceRepository = attendanceRepository;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() > 0 || activityRepository.count() > 0) {
            return;
        }

        Student aisha = new Student();
        aisha.setStudentName("Aisha Rahman");
        aisha.setEmail("aisha.rahman@student.edu");
        aisha.setPhone("0123456789");
        aisha.setProgramme("Computer Science");
        aisha.setYearOfStudy(2);
        studentRepository.save(aisha);

        Student daniel = new Student();
        daniel.setStudentName("Daniel Lee");
        daniel.setEmail("daniel.lee@student.edu");
        daniel.setPhone("0112233445");
        daniel.setProgramme("Information Systems");
        daniel.setYearOfStudy(3);
        studentRepository.save(daniel);

        Activity workshop = new Activity();
        workshop.setActivityName("Database Design Workshop");
        workshop.setCategory("Workshop");
        workshop.setActivityDate(LocalDate.now().plusDays(6));
        workshop.setVenue("Lab 2");
        workshop.setCapacity(40);
        workshop.setDescription("Hands-on ERD and SQL workshop for students.");
        activityRepository.save(workshop);

        Activity challenge = new Activity();
        challenge.setActivityName("Campus Coding Challenge");
        challenge.setCategory("Competition");
        challenge.setActivityDate(LocalDate.now().plusDays(7));
        challenge.setVenue("Main Hall");
        challenge.setCapacity(80);
        challenge.setDescription("Team-based coding activity for campus participants.");
        activityRepository.save(challenge);

        Registration registration = new Registration();
        registration.setStudent(aisha);
        registration.setActivity(workshop);
        registration.setStatus("REGISTERED");
        registrationRepository.save(registration);

        Attendance attendance = new Attendance();
        attendance.setRegistration(registration);
        attendance.setAttendanceStatus("PRESENT");
        attendance.setRemarks("Checked in at registration desk");
        attendanceRepository.save(attendance);
    }
}
