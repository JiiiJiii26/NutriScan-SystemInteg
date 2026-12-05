package com.nutriscan.service;

import com.nutriscan.dto.MealEntryRequest;
import com.nutriscan.dto.MealEntryResponse;
import com.nutriscan.dto.MealSummaryResponse;
import com.nutriscan.model.CalorieTarget;
import com.nutriscan.model.MealEntry;
import com.nutriscan.model.User;
import com.nutriscan.repository.MealEntryRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Service managing student meal log entries and daily calorie calculations.
 */
@Service
public class MealService {

    private final MealEntryRepository mealEntryRepository;
    private final TargetService targetService;

    public MealService(MealEntryRepository mealEntryRepository, TargetService targetService) {
        this.mealEntryRepository = mealEntryRepository;
        this.targetService = targetService;
    }

    /**
     * Create and record a new meal entry for the user.
     * Calculates totalCalories = servings * caloriesPerServing.
     */
    @Transactional(rollbackFor = Exception.class)
    public MealEntryResponse logMeal(User user, MealEntryRequest request) {
        if (request.getServings() == null || request.getServings() <= 0) {
            throw new IllegalArgumentException("Servings must be greater than zero");
        }
        if (request.getCaloriesPerServing() == null || request.getCaloriesPerServing() < 0) {
            throw new IllegalArgumentException("Calories per serving cannot be negative");
        }

        String normalizedMealType = request.getMealType().trim().toUpperCase(Locale.ROOT);
        if (!normalizedMealType.equals("BREAKFAST") && !normalizedMealType.equals("LUNCH")
                && !normalizedMealType.equals("DINNER") && !normalizedMealType.equals("SNACK")) {
            throw new IllegalArgumentException("Meal type must be BREAKFAST, LUNCH, DINNER, or SNACK");
        }

        int totalCalories = (int) Math.round(request.getServings() * request.getCaloriesPerServing());

        MealEntry entry = new MealEntry(
                user,
                request.getEntryDate(),
                normalizedMealType,
                request.getProductName().trim(),
                request.getBarcode() != null ? request.getBarcode().trim() : null,
                request.getServings(),
                request.getCaloriesPerServing(),
                totalCalories
        );

        MealEntry saved = mealEntryRepository.save(entry);
        return toResponse(saved);
    }

    /**
     * Retrieve all meal entries for a specific date.
     */
    @Transactional(readOnly = true)
    public List<MealEntryResponse> getMealsForDate(User user, LocalDate date) {
        return mealEntryRepository.findByUserAndEntryDateOrderByCreatedAtAsc(user, date)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Generate daily summary including total calories consumed, active target, and whether target is exceeded.
     */
    @Transactional(readOnly = true)
    public MealSummaryResponse getSummaryForDate(User user, LocalDate date) {
        List<MealEntry> meals = mealEntryRepository.findByUserAndEntryDateOrderByCreatedAtAsc(user, date);
        int totalCalories = meals.stream().mapToInt(MealEntry::getTotalCalories).sum();

        Integer dailyTarget = targetService.getTarget(user)
                .map(CalorieTarget::getDailyCalories)
                .orElse(null);

        boolean isExceeded = (dailyTarget != null && totalCalories > dailyTarget);

        return new MealSummaryResponse(date, dailyTarget, totalCalories, isExceeded);
    }

    /**
     * Delete an entry, ensuring the user owns the record.
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteMeal(User user, Long mealId) {
        MealEntry entry = mealEntryRepository.findById(mealId)
                .orElseThrow(() -> new IllegalArgumentException("Meal entry not found"));

        if (!entry.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not authorized to delete another user's meal entry");
        }

        mealEntryRepository.delete(entry);
    }

    public MealEntryResponse toResponse(MealEntry entry) {
        return new MealEntryResponse(
                entry.getId(),
                entry.getEntryDate(),
                entry.getMealType(),
                entry.getProductName(),
                entry.getBarcode(),
                entry.getServings(),
                entry.getCaloriesPerServing(),
                entry.getTotalCalories(),
                entry.getCreatedAt()
        );
    }
}
