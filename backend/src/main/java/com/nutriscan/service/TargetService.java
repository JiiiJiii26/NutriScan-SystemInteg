package com.nutriscan.service;

import com.nutriscan.dto.TargetRequest;
import com.nutriscan.dto.TargetResponse;
import com.nutriscan.model.CalorieTarget;
import com.nutriscan.model.User;
import com.nutriscan.repository.CalorieTargetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service managing user daily calorie intake targets.
 */
@Service
public class TargetService {

    private final CalorieTargetRepository targetRepository;

    public TargetService(CalorieTargetRepository targetRepository) {
        this.targetRepository = targetRepository;
    }

    /**
     * Get the active calorie target for a user.
     */
    @Transactional(readOnly = true)
    public Optional<CalorieTarget> getTarget(User user) {
        return targetRepository.findByUser(user);
    }

    /**
     * Create or update the single daily calorie target for a user.
     */
    @Transactional(rollbackFor = Exception.class)
    public TargetResponse setTarget(User user, TargetRequest request) {
        if (request.getDailyCalories() == null || request.getDailyCalories() < 500 || request.getDailyCalories() > 10000) {
            throw new IllegalArgumentException("Daily calorie target must be between 500 and 10,000 kcal");
        }

        CalorieTarget target = targetRepository.findByUser(user)
                .map(existing -> {
                    existing.setDailyCalories(request.getDailyCalories());
                    existing.setUpdatedAt(LocalDateTime.now());
                    return existing;
                })
                .orElseGet(() -> new CalorieTarget(user, request.getDailyCalories()));

        CalorieTarget saved = targetRepository.save(target);
        return toResponse(saved);
    }

    public TargetResponse toResponse(CalorieTarget target) {
        if (target == null) return null;
        return new TargetResponse(target.getId(), target.getDailyCalories(), target.getUpdatedAt());
    }
}
