package com.nutriscan.controller;

import com.nutriscan.dto.MealEntryRequest;
import com.nutriscan.dto.MealEntryResponse;
import com.nutriscan.dto.MealSummaryResponse;
import com.nutriscan.model.User;
import com.nutriscan.service.MealService;
import com.nutriscan.service.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controller for meal logging, history, and calorie summary (Increment 3).
 */
@RestController
@RequestMapping("/api/meals")
public class MealController {

    private final MealService mealService;
    private final UserService userService;

    public MealController(MealService mealService, UserService userService) {
        this.mealService = mealService;
        this.userService = userService;
    }

    private User getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }

        String email;
        if (authentication.getPrincipal() instanceof OAuth2User oauth2User) {
            email = oauth2User.getAttribute("email");
        } else {
            email = authentication.getName();
        }

        if (email == null) return null;
        return userService.findByEmail(email.trim().toLowerCase()).orElse(null);
    }

    /**
     * POST /api/meals
     * Log a food/meal entry.
     */
    @PostMapping
    public ResponseEntity<?> logMeal(@Valid @RequestBody MealEntryRequest request,
                                    BindingResult bindingResult,
                                    Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: Please log in to log meals"));
        }

        if (bindingResult.hasErrors()) {
            String firstError = bindingResult.getAllErrors().get(0).getDefaultMessage();
            return ResponseEntity.badRequest().body(Map.of("error", firstError));
        }

        try {
            MealEntryResponse response = mealService.logMeal(user, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to log meal entry"));
        }
    }

    /**
     * GET /api/meals?date=YYYY-MM-DD
     * Retrieve meal entries for a specific day.
     */
    @GetMapping
    public ResponseEntity<?> getMeals(
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: Please log in to view meals"));
        }

        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        List<MealEntryResponse> meals = mealService.getMealsForDate(user, targetDate);
        return ResponseEntity.ok(meals);
    }

    /**
     * GET /api/meals/summary?date=YYYY-MM-DD
     * Retrieve total calories, daily target, and target exceeded status.
     */
    @GetMapping("/summary")
    public ResponseEntity<?> getSummary(
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: Please log in to view meal summary"));
        }

        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        MealSummaryResponse summary = mealService.getSummaryForDate(user, targetDate);
        return ResponseEntity.ok(summary);
    }

    /**
     * DELETE /api/meals/{id}
     * Remove a logged meal entry. Enforces user ownership.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMeal(@PathVariable("id") Long id, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: Please log in to delete meals"));
        }

        try {
            mealService.deleteMeal(user, id);
            return ResponseEntity.ok(Map.of("message", "Meal entry deleted successfully"));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete meal entry"));
        }
    }
}
