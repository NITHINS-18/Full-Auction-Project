package com.auction.controller;

import com.auction.entity.Auction;
import com.auction.entity.User;
import com.auction.repository.UserRepository;
import com.auction.security.UserDetailsImpl;
import com.auction.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Feature 7: Personalized Recommendations Controller
 */
@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin(origins = "http://localhost:3000")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private UserRepository userRepository;

    /**
     * Get personalized auction recommendations for the logged-in user.
     */
    @GetMapping
    public ResponseEntity<List<Auction>> getRecommendations() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl details = (UserDetailsImpl) auth.getPrincipal();
        List<Auction> recommendations = recommendationService.getRecommendations(details.getId());
        return ResponseEntity.ok(recommendations);
    }
}
