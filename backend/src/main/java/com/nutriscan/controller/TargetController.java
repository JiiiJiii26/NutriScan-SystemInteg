package com.nutriscan.controller;

import com.nutriscan.dto.TargetRequest;
import com.nutriscan.dto.TargetResponse;
import com.nutriscan.model.User;
import com.nutriscan.service.TargetService;
import com.nutriscan.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for managing daily calorie targets (Increment 3).
 */
@RestController
@RequestMapping("/api/target")
public class TargetController {

    private final TargetService targetService;
    private final UserService userService;

    public TargetController(TargetService targetService, UserService userService) {
        this.targetService = targetService;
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
     * GET /api/target
     * Retrieve the current logged-in user's daily calorie target.
     */
    @GetMapping
    public ResponseEntity<?> getTarget(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: Please log in to view your calorie target"));
        }

        return targetService.getTarget(user)
                .map(targetService::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok().build());
    }

    /**
     * POST /api/target
     * Set or update the user's daily calorie target.
     */
    @PostMapping
    public ResponseEntity<?> setTarget(@Valid @RequestBody TargetRequest request,
                                      BindingResult bindingResult,
                                      Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: Please log in to set calorie target"));
        }

        if (bindingResult.hasErrors()) {
            String firstError = bindingResult.getAllErrors().get(0).getDefaultMessage();
            return ResponseEntity.badRequest().body(Map.of("error", firstError));
        }

        try {
            TargetResponse response = targetService.setTarget(user, request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to save calorie target"));
        }
    }
}
