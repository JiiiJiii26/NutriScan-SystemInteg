package com.nutriscan;

import com.nutriscan.dto.MealEntryRequest;
import com.nutriscan.dto.MealEntryResponse;
import com.nutriscan.dto.MealSummaryResponse;
import com.nutriscan.dto.TargetRequest;
import com.nutriscan.dto.TargetResponse;
import com.nutriscan.model.User;
import com.nutriscan.repository.CalorieTargetRepository;
import com.nutriscan.repository.MealEntryRepository;
import com.nutriscan.repository.UserRepository;
import com.nutriscan.service.MealService;
import com.nutriscan.service.TargetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class Increment3ServiceTest {

    @Autowired
    private TargetService targetService;

    @Autowired
    private MealService mealService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CalorieTargetRepository targetRepository;

    @Autowired
    private MealEntryRepository mealEntryRepository;

    private User studentA;
    private User studentB;

    @BeforeEach
    void setUp() {
        mealEntryRepository.deleteAll();
        targetRepository.deleteAll();
        userRepository.deleteAll();

        studentA = userRepository.save(new User("Student One", "student1@univ.edu.ph", "hash1", "STUDENT", "LOCAL"));
        studentB = userRepository.save(new User("Student Two", "student2@univ.edu.ph", "hash2", "STUDENT", "LOCAL"));
    }

    // =========================================================
    // Daily Calorie Target Tests
    // =========================================================

    @Test
    void testSetTarget_Success() {
        TargetResponse response = targetService.setTarget(studentA, new TargetRequest(2000));
        assertNotNull(response.getId());
        assertEquals(2000, response.getDailyCalories());

        // Verify retrieval
        assertTrue(targetService.getTarget(studentA).isPresent());
        assertEquals(2000, targetService.getTarget(studentA).get().getDailyCalories());
    }

    @Test
    void testUpdateTarget_ReplacesExisting() {
        targetService.setTarget(studentA, new TargetRequest(2000));
        TargetResponse updated = targetService.setTarget(studentA, new TargetRequest(1500));

        assertEquals(1500, updated.getDailyCalories());
        assertEquals(1, targetRepository.count());
    }

    @Test
    void testSetTarget_InvalidValue_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            targetService.setTarget(studentA, new TargetRequest(400));
        });

        assertThrows(IllegalArgumentException.class, () -> {
            targetService.setTarget(studentA, new TargetRequest(12000));
        });
    }

    // =========================================================
    // Meal Logging & Summary Tests
    // =========================================================

    @Test
    void testLogMeal_Success_CalculatesTotalCalories() {
        LocalDate today = LocalDate.now();
        MealEntryRequest request = new MealEntryRequest(
                today,
                "BREAKFAST",
                "Instant Pancit Canton",
                "4800016644810",
                1.5,
                260
        );

        MealEntryResponse response = mealService.logMeal(studentA, request);

        assertNotNull(response.getId());
        assertEquals("BREAKFAST", response.getMealType());
        assertEquals("Instant Pancit Canton", response.getProductName());
        assertEquals(1.5, response.getServings());
        assertEquals(260, response.getCaloriesPerServing());
        // 1.5 * 260 = 390
        assertEquals(390, response.getTotalCalories());
    }

    @Test
    void testLogMeal_InvalidServings_ThrowsException() {
        LocalDate today = LocalDate.now();
        MealEntryRequest request = new MealEntryRequest(
                today,
                "LUNCH",
                "Apple",
                null,
                0.0,
                95
        );

        assertThrows(IllegalArgumentException.class, () -> {
            mealService.logMeal(studentA, request);
        });
    }

    @Test
    void testGetMealsForDate_AndSummaryCalculation() {
        LocalDate today = LocalDate.now();
        targetService.setTarget(studentA, new TargetRequest(2000));

        // Meal 1: Coke 1 serving (140 kcal)
        mealService.logMeal(studentA, new MealEntryRequest(today, "BREAKFAST", "Coke", "5449000000996", 1.0, 140));

        // Meal 2: Coke 2 servings (140 kcal/serving -> 280 kcal)
        mealService.logMeal(studentA, new MealEntryRequest(today, "LUNCH", "Coke", "5449000000996", 2.0, 140));

        List<MealEntryResponse> meals = mealService.getMealsForDate(studentA, today);
        assertEquals(2, meals.size());

        MealSummaryResponse summary = mealService.getSummaryForDate(studentA, today);
        assertEquals(today, summary.getEntryDate());
        assertEquals(2000, summary.getDailyTarget());
        // 140 + 280 = 420
        assertEquals(420, summary.getTotalCalories());
        assertFalse(summary.isExceeded());
        assertEquals(1580, summary.getRemainingCalories());

        // Test yesterday date -> empty
        LocalDate yesterday = today.minusDays(1);
        List<MealEntryResponse> yesterdayMeals = mealService.getMealsForDate(studentA, yesterday);
        assertTrue(yesterdayMeals.isEmpty());

        MealSummaryResponse yesterdaySummary = mealService.getSummaryForDate(studentA, yesterday);
        assertEquals(0, yesterdaySummary.getTotalCalories());
    }

    @Test
    void testTargetExceeded_FlagTrue() {
        LocalDate today = LocalDate.now();
        // Target is 500 kcal
        targetService.setTarget(studentA, new TargetRequest(500));

        // Log 600 kcal
        mealService.logMeal(studentA, new MealEntryRequest(today, "DINNER", "Burger", null, 1.0, 600));

        MealSummaryResponse summary = mealService.getSummaryForDate(studentA, today);
        assertEquals(600, summary.getTotalCalories());
        assertEquals(500, summary.getDailyTarget());
        assertTrue(summary.isExceeded());
        assertEquals(-100, summary.getRemainingCalories());
    }

    @Test
    void testDeleteMeal_UnauthorizedUser_ThrowsAccessDenied() {
        LocalDate today = LocalDate.now();
        MealEntryResponse mealA = mealService.logMeal(studentA, new MealEntryRequest(today, "LUNCH", "Salad", null, 1.0, 200));

        // Student B attempts to delete Student A's meal -> 403 AccessDeniedException
        assertThrows(AccessDeniedException.class, () -> {
            mealService.deleteMeal(studentB, mealA.getId());
        });

        // Student A can delete own meal
        assertDoesNotThrow(() -> {
            mealService.deleteMeal(studentA, mealA.getId());
        });
        assertEquals(0, mealEntryRepository.count());
    }
}
