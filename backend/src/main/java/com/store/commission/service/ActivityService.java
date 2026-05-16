package com.store.commission.service;

import com.store.commission.model.Activity;
import com.store.commission.repository.InMemoryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ActivityService {
    
    private final InMemoryRepository repository;
    
    public ActivityService(InMemoryRepository repository) {
        this.repository = repository;
    }
    
    public Activity createActivity(Activity activity) {
        activity.setStatus("ACTIVE");
        return repository.saveActivity(activity);
    }
    
    public Activity updateActivity(Activity activity) {
        return repository.saveActivity(activity);
    }
    
    public Optional<Activity> getActivityById(Long id) {
        return repository.findActivityById(id);
    }
    
    public List<Activity> getAllActivities() {
        return repository.findAllActivities();
    }
    
    public List<Activity> getActiveActivities(LocalDate date) {
        return repository.findActiveActivities(date);
    }
    
    public Activity deactivateActivity(Long id) {
        Optional<Activity> optActivity = repository.findActivityById(id);
        if (optActivity.isPresent()) {
            Activity activity = optActivity.get();
            activity.setStatus("INACTIVE");
            return repository.saveActivity(activity);
        }
        return null;
    }
    
    public BigDecimal getMaxBonusMultiplier(LocalDate date) {
        List<Activity> activeActivities = getActiveActivities(date);
        if (activeActivities.isEmpty()) {
            return BigDecimal.ONE;
        }
        return activeActivities.stream()
            .map(Activity::getBonusMultiplier)
            .max(BigDecimal::compareTo)
            .orElse(BigDecimal.ONE);
    }
}
