package com.auction.controller;

import com.auction.dto.BidRequest;
import com.auction.dto.BidPredictionResponse;
import com.auction.entity.Bid;
import com.auction.entity.User;
import com.auction.repository.UserRepository;
import com.auction.security.UserDetailsImpl;
import com.auction.service.BidService;
import com.auction.service.BidPredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bids")
@CrossOrigin(origins = "http://localhost:3000")
public class BidController {

    @Autowired
    private BidService bidService;

    @Autowired
    private BidPredictionService bidPredictionService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<?> placeBid(@RequestBody BidRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        User bidder = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Logged in user not found"));

        try {
            Bid bid = bidService.placeBid(request, bidder);
            return ResponseEntity.status(HttpStatus.CREATED).body(bid);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/auction/{auctionId}")
    public ResponseEntity<List<Bid>> getBidsByAuction(@PathVariable Long auctionId) {
        return ResponseEntity.ok(bidService.getBidsByAuction(auctionId));
    }

    @GetMapping("/bidder/{bidderId}")
    public ResponseEntity<?> getBidsByBidder(@PathVariable Long bidderId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl currentUser = (UserDetailsImpl) auth.getPrincipal();

        // Security check: user can only view their own bidding history, unless they are admin
        boolean isAdmin = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        if (!currentUser.getId().equals(bidderId) && !isAdmin) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access Denied: Cannot view other users' bidding history");
        }

        return ResponseEntity.ok(bidService.getBidsByBidder(bidderId));
    }

    /**
     * Feature 2: Get suggested bid range for an auction based on historical data.
     * Public endpoint — no auth required.
     */
    @GetMapping("/prediction/{auctionId}")
    public ResponseEntity<?> getBidPrediction(@PathVariable Long auctionId) {
        try {
            BidPredictionResponse prediction = bidPredictionService.getSuggestedBid(auctionId);
            return ResponseEntity.ok(prediction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
