package com.auction.controller;

import com.auction.dto.AutoBidRequest;
import com.auction.entity.AutoBid;
import com.auction.entity.User;
import com.auction.repository.UserRepository;
import com.auction.security.UserDetailsImpl;
import com.auction.service.AutoBidService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Feature 1: Proxy/Auto-Bidding Controller
 */
@RestController
@RequestMapping("/api/autobid")
@CrossOrigin(origins = "http://localhost:3000")
public class AutoBidController {

    @Autowired
    private AutoBidService autoBidService;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl details = (UserDetailsImpl) auth.getPrincipal();
        return userRepository.findById(details.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Set or update a proxy bid for the logged-in user.
     */
    @PostMapping
    public ResponseEntity<?> setAutoBid(@RequestBody AutoBidRequest request) {
        try {
            AutoBid autoBid = autoBidService.setAutoBid(request, getCurrentUser());
            return ResponseEntity.status(HttpStatus.CREATED).body(autoBid);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Cancel proxy bid for the logged-in user on a specific auction.
     */
    @DeleteMapping("/{auctionId}")
    public ResponseEntity<?> cancelAutoBid(@PathVariable Long auctionId) {
        try {
            autoBidService.cancelAutoBid(auctionId, getCurrentUser());
            return ResponseEntity.ok("Auto-bid cancelled successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Get the current proxy bid config for logged-in user on a specific auction.
     */
    @GetMapping("/{auctionId}")
    public ResponseEntity<?> getAutoBid(@PathVariable Long auctionId) {
        User user = getCurrentUser();
        Optional<AutoBid> autoBid = autoBidService.getAutoBid(auctionId, user.getId());
        if (autoBid.isPresent()) {
            return ResponseEntity.ok(autoBid.get());
        }
        return ResponseEntity.ok(null); // No active auto-bid
    }
}
