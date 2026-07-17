package com.auction.controller;

import com.auction.dto.AuctionRequest;
import com.auction.dto.BidPredictionResponse;
import com.auction.dto.DeleteAuctionRequest;
import com.auction.entity.Auction;
import com.auction.entity.User;
import com.auction.repository.BidRepository;
import com.auction.repository.UserRepository;
import com.auction.security.UserDetailsImpl;
import com.auction.service.AuctionService;
import com.auction.service.BidPredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/auctions")
@CrossOrigin(origins = "http://localhost:3000")
public class AuctionController {

    @Autowired
    private AuctionService auctionService;

    @Autowired
    private BidPredictionService bidPredictionService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BidRepository bidRepository;

    @GetMapping
    public ResponseEntity<List<Auction>> getAllAuctions(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        if (category != null || search != null) {
            return ResponseEntity.ok(auctionService.searchActiveAuctions(category, search));
        }
        return ResponseEntity.ok(auctionService.getActiveAuctions());
    }

    @GetMapping("/all")
    public ResponseEntity<List<Auction>> getAdminAllAuctions() {
        return ResponseEntity.ok(auctionService.getAllAuctions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAuctionById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(auctionService.getAuctionById(id));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<Auction>> getAuctionsBySeller(@PathVariable Long sellerId) {
        return ResponseEntity.ok(auctionService.getAuctionsBySeller(sellerId));
    }

    @PostMapping
    public ResponseEntity<?> createAuction(@RequestBody AuctionRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        
        User seller = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Logged in user not found"));

        try {
            Auction auction = auctionService.createAuction(request, seller);
            return ResponseEntity.status(HttpStatus.CREATED).body(auction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAuction(@PathVariable Long id, @RequestBody AuctionRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Logged in user not found"));

        try {
            Auction auction = auctionService.updateAuction(id, request, user);
            return ResponseEntity.ok(auction);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    /**
     * Delete an auction.
     * - Sellers can only delete their own auctions (no reason required).
     * - Admins can delete any auction (reason required) — all bids are removed first
     *   to satisfy the FK constraint, then the auction is deleted.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAuction(
            @PathVariable Long id,
            @RequestBody(required = false) DeleteAuctionRequest deleteRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Logged in user not found"));

        // Admin must provide a reason
        if ("ADMIN".equals(user.getRole())) {
            if (deleteRequest == null || deleteRequest.getReason() == null || deleteRequest.getReason().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Admin must provide a reason for deleting this auction.");
            }
        }

        try {
            String reason = deleteRequest != null ? deleteRequest.getReason() : null;
            auctionService.deleteAuction(id, user, reason);
            return ResponseEntity.ok("Auction deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveAuction(@PathVariable Long id) {
        try {
            Auction auction = auctionService.approveAuction(id);
            return ResponseEntity.ok(auction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/disable")
    public ResponseEntity<?> disableAuction(@PathVariable Long id) {
        try {
            Auction auction = auctionService.disableAuction(id);
            return ResponseEntity.ok(auction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Feature 10: Increment watcher count for an auction.
     */
    @PostMapping("/{id}/watch")
    public ResponseEntity<?> watchAuction(@PathVariable Long id) {
        try {
            Auction auction = auctionService.watchAuction(id);
            return ResponseEntity.ok(auction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Feature 6: Get reserve price suggestion for a category.
     */
    @GetMapping("/reserve-suggestion")
    public ResponseEntity<?> getReserveSuggestion(@RequestParam String category) {
        try {
            BidPredictionResponse suggestion = bidPredictionService.getReservePriceSuggestion(category);
            return ResponseEntity.ok(suggestion);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Get the current leading (highest) bidder's details for an auction.
     * Only accessible by the auction's seller.
     */
    @GetMapping("/{id}/leading-bidder")
    public ResponseEntity<?> getLeadingBidder(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl currentUser = (UserDetailsImpl) auth.getPrincipal();

        try {
            Auction auction = auctionService.getAuctionById(id);

            // Only the seller of this auction can see bidder details
            if (!auction.getSeller().getId().equals(currentUser.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access Denied: Only the auction seller can view bidder details");
            }

            com.auction.repository.BidRepository bidRepo = bidRepository;
            java.util.Optional<com.auction.entity.Bid> topBid = bidRepo.findTopByAuctionIdOrderByAmountDesc(id);

            if (topBid.isEmpty()) {
                return ResponseEntity.ok(java.util.Collections.singletonMap("message", "No bids placed yet"));
            }

            com.auction.entity.Bid bid = topBid.get();
            com.auction.entity.User bidder = bid.getBidder();

            java.util.Map<String, Object> result = new java.util.LinkedHashMap<>();
            result.put("bidderId", bidder.getId());
            result.put("username", bidder.getUsername());
            result.put("name", bidder.getName());
            result.put("email", bidder.getEmail());
            result.put("phone", bidder.getPhone());
            result.put("bio", bidder.getBio());
            result.put("avatarUrl", bidder.getAvatarUrl());
            result.put("leadingBidAmount", bid.getAmount());
            result.put("bidTime", bid.getBidTime());
            result.put("isAutoBid", bid.getIsAutoBid());
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}