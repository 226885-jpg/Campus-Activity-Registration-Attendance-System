package com.querycrew.campusactivity.controller;

import com.querycrew.campusactivity.model.Activity;
import com.querycrew.campusactivity.repository.ActivityRepository;
import com.querycrew.campusactivity.repository.RegistrationRepository;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
@RequestMapping("/activities")
public class ActivityController {

    private final ActivityRepository activityRepository;
    private final RegistrationRepository registrationRepository;

    public ActivityController(ActivityRepository activityRepository, RegistrationRepository registrationRepository) {
        this.activityRepository = activityRepository;
        this.registrationRepository = registrationRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        List<Activity> activities;
        if (keyword == null || keyword.isBlank()) {
            activities = activityRepository.findAll();
        } else {
            activities = activityRepository.findByActivityNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(keyword, keyword);
        }
        model.addAttribute("activities", activities);
        model.addAttribute("registeredCounts", buildRegisteredCounts(activities));
        model.addAttribute("remainingSeats", buildRemainingSeats(activities));
        model.addAttribute("keyword", keyword);
        return "activities/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("activity", new Activity());
        model.addAttribute("pageTitle", "Add Activity");
        return "activities/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Activity activity, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", activity.getId() == null ? "Add Activity" : "Edit Activity");
            return "activities/form";
        }
        activityRepository.save(activity);
        return "redirect:/activities";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found"));
        model.addAttribute("activity", activity);
        model.addAttribute("pageTitle", "Edit Activity");
        return "activities/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activity not found"));

        if (registrationRepository.countByActivity(activity) > 0) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "This activity has registration records. Delete or cancel the registrations first.");
            return "redirect:/activities";
        }

        activityRepository.delete(activity);
        redirectAttributes.addFlashAttribute("successMessage", "Activity record has been deleted.");
        return "redirect:/activities";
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
