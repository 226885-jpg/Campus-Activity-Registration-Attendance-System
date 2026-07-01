package com.querycrew.campusactivity.repository;

import com.querycrew.campusactivity.model.Activity;
import com.querycrew.campusactivity.model.Registration;
import com.querycrew.campusactivity.model.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    boolean existsByStudentAndActivity(Student student, Activity activity);

    long countByStudent(Student student);

    long countByActivity(Activity activity);

    long countByActivityAndStatus(Activity activity, String status);

    long countByStatus(String status);

    List<Registration> findByStatus(String status);

    List<Registration> findByActivityId(Long activityId);

    List<Registration> findTop5ByOrderByRegistrationDateDesc();
}
