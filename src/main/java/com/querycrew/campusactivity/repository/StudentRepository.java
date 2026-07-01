package com.querycrew.campusactivity.repository;

import com.querycrew.campusactivity.model.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByStudentNameContainingIgnoreCaseOrProgrammeContainingIgnoreCase(String name, String programme);
}
