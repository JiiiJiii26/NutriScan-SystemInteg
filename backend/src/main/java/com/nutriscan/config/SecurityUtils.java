package com.nutriscan.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;

/**
 * Utility for safely extracting the authenticated student's identity
 * exclusively from the Spring Security context.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static String getAuthenticatedEmail(Authentication authentication) {
        Authentication auth = (authentication != null)
                ? authentication
                : SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }

        String email;
        if (auth.getPrincipal() instanceof OAuth2User oauth2User) {
            email = oauth2User.getAttribute("email");
        } else {
            email = auth.getName();
        }

        return (email != null && !email.isBlank()) ? email.trim().toLowerCase() : null;
    }
}
