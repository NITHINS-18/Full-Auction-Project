package com.auction.controller;

import com.auction.security.UserDetailsImpl;
import com.auction.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Feature 10: Analytics Controller
 */
@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "http://localhost:3000")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    /**
     * Get analytics for a specific seller.
     * Sellers can only view their own analytics; admins can view any seller's.
     */
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<?> getSellerAnalytics(@PathVariable Long sellerId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl details = (UserDetailsImpl) auth.getPrincipal();

        boolean isAdmin = details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !details.getId().equals(sellerId)) {
            return ResponseEntity.status(403).body("Access denied: you can only view your own analytics");
        }

        try {
            Map<String, Object> analytics = analyticsService.getSellerAnalytics(sellerId);
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Get platform-wide analytics (admin-only).
     */
    @GetMapping("/admin")
    public ResponseEntity<?> getAdminAnalytics() {
        try {
            Map<String, Object> analytics = analyticsService.getAdminAnalytics();
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
