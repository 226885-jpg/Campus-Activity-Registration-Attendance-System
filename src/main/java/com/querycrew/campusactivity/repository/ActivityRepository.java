package com.querycrew.campusactivity.repository;

import com.querycrew.campusactivity.model.Activity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findTop5ByOrderByActivityDateAsc();

    List<Activity> findByActivityNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(String name, String category);
}
