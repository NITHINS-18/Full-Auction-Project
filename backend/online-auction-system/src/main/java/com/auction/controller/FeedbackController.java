package com.auction.controller;

import com.auction.entity.Feedback;
import com.auction.entity.Order;
import com.auction.entity.User;
import com.auction.repository.FeedbackRepository;
import com.auction.repository.OrderRepository;
import com.auction.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedbacks")
@CrossOrigin(origins = "http://localhost:3000")
public class FeedbackController {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    // Helper to get current user ID from JWT principal
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException("Unauthenticated");
        }
        Object principal = authentication.getPrincipal();
        try {
            return (Long) principal.getClass().getMethod("getId").invoke(principal);
        } catch (Exception e) {
            throw new RuntimeException("Unable to extract user id from authentication principal", e);
        }
    }

    public static class FeedbackRequest {
        public Long orderId;
        public Integer rating;
        public String comment;
    }

    /**
     * Submit feedback/rating for an order.
     * Accessible by both BUYER and SELLER roles.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('BUYER', 'SELLER')")
    public ResponseEntity<?> submitFeedback(@RequestBody FeedbackRequest request) {
        Long authorId = getCurrentUserId();
        Order order = orderRepository.findById(request.orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("Author not found"));

        User target;
        // If author is the buyer, target is the seller
        if (order.getBuyer().getId().equals(authorId)) {
            target = order.getSeller();
        } else if (order.getSeller().getId().equals(authorId)) {
            // If author is the seller, target is the buyer
            target = order.getBuyer();
        } else {
            return ResponseEntity.status(403).body("You are not authorized to leave feedback for this order");
        }

        // Validate rating range
        if (request.rating < 1 || request.rating > 5) {
            return ResponseEntity.badRequest().body("Rating must be between 1 and 5 stars");
        }

        // Verify if this author already left feedback for this order
        List<Feedback> existing = feedbackRepository.findByOrderId(request.orderId);
        for (Feedback f : existing) {
            if (f.getAuthor().getId().equals(authorId)) {
                return ResponseEntity.badRequest().body("You have already submitted feedback for this order");
            }
        }

        Feedback feedback = new Feedback(order, author, target, request.rating, request.comment);
        Feedback saved = feedbackRepository.save(feedback);
        return ResponseEntity.ok(saved);
    }

    /**
     * Get all feedbacks received by a user.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Feedback>> getFeedbacksForUser(@PathVariable Long userId) {
        List<Feedback> list = feedbackRepository.findByTargetId(userId);
        return ResponseEntity.ok(list);
    }

    /**
     * Get all feedbacks submitted for a specific order.
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Feedback>> getFeedbacksForOrder(@PathVariable Long orderId) {
        List<Feedback> list = feedbackRepository.findByOrderId(orderId);
        return ResponseEntity.ok(list);
    }

    /**
     * Get all feedbacks submitted by a user.
     */
    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<Feedback>> getFeedbacksByAuthor(@PathVariable Long authorId) {
        List<Feedback> list = feedbackRepository.findByAuthorId(authorId);
        return ResponseEntity.ok(list);
    }
}
