package com.auction.controller;

import com.auction.security.UserDetailsImpl;
import com.auction.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:3000")
public class AIController {

    @Autowired
    private AIService aiService;

    /**
     * 1. Final Bid Price Prediction
     */
    @GetMapping("/predict-price/{auctionId}")
    public ResponseEntity<?> getPredictPrice(@PathVariable Long auctionId) {
        try {
            return ResponseEntity.ok(aiService.predictFinalPrice(auctionId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 2. Winning Probability Prediction
     */
    public static class WinningProbabilityRequest {
        public Long auctionId;
        public Double bidAmount;
    }

    @PostMapping("/winning-probability")
    public ResponseEntity<?> getWinningProbability(@RequestBody WinningProbabilityRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl details = (UserDetailsImpl) auth.getPrincipal();

        try {
            return ResponseEntity.ok(aiService.calculateWinningProbability(
                    request.auctionId, details.getId(), request.bidAmount));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 3. Smart Bid Recommendation
     */
    @GetMapping("/bid-recommendation/{auctionId}")
    public ResponseEntity<?> getBidRecommendation(@PathVariable Long auctionId) {
        try {
            return ResponseEntity.ok(aiService.suggestSmartBid(auctionId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 4. Fraud Detection Alert
     */
    @GetMapping("/fraud-check/{auctionId}")
    public ResponseEntity<?> getFraudCheck(@PathVariable Long auctionId) {
        try {
            return ResponseEntity.ok(aiService.analyzeFraudRisk(auctionId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 5. Auction Demand Prediction (Before publishing)
     */
    public static class DemandPredictionRequest {
        public String category;
        public Double startingPrice;
    }

    @PostMapping("/demand-prediction")
    public ResponseEntity<?> getDemandPrediction(@RequestBody DemandPredictionRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl details = (UserDetailsImpl) auth.getPrincipal();

        try {
            return ResponseEntity.ok(aiService.predictDemand(request.category, request.startingPrice, details.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 6. Auction Success Score (Before publishing)
     */
    public static class SuccessScoreRequest {
        public String category;
        public Double startingPrice;
        public String description;
    }

    @PostMapping("/success-score")
    public ResponseEntity<?> getSuccessScore(@RequestBody SuccessScoreRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl details = (UserDetailsImpl) auth.getPrincipal();

        try {
            return ResponseEntity.ok(aiService.calculateSuccessScore(
                    request.category, request.startingPrice, details.getId(), request.description));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 7. Personalized Recommendations (Recommended, Trending, AI Suggested)
     */
    @GetMapping("/recommendations")
    public ResponseEntity<?> getRecommendations() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl details = (UserDetailsImpl) auth.getPrincipal();

        try {
            return ResponseEntity.ok(aiService.getPersonalizedRecommendations(details.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 8. Admin AI Dashboard (Admin-only)
     */
    @GetMapping("/admin-dashboard")
    public ResponseEntity<?> getAdminDashboard() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl details = (UserDetailsImpl) auth.getPrincipal();

        boolean isAdmin = details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            return ResponseEntity.status(403).body("Access denied: Admin role required");
        }

        try {
            return ResponseEntity.ok(aiService.getAdminAIDashboard());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
