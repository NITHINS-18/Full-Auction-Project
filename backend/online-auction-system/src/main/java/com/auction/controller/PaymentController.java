package com.auction.controller;

import com.auction.entity.Payment;
import com.auction.entity.User;
import com.auction.repository.UserRepository;
import com.auction.service.PaymentService;
import com.auction.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private UserRepository userRepository;

    // DTO for creating order
    public static class CreateOrderRequest {
        public Long auctionId;
    }

    // DTO for verification
    public static class VerifyPaymentRequest {
        public String razorpayOrderId;
        public String razorpayPaymentId;
        public String razorpaySignature;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createPaymentOrder(@RequestBody CreateOrderRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Logged in user not found"));
        try {
            Payment payment = paymentService.createOrder(request.auctionId, user);
            // Return minimal info needed by frontend
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    new java.util.HashMap<String, Object>() {{
                        put("paymentId", payment.getId());
                        put("orderId", payment.getRazorpayOrderId());
                        put("status", payment.getStatus());
                    }}
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody VerifyPaymentRequest request) {
        try {
            Payment payment = paymentService.verifyPayment(
                    request.razorpayOrderId,
                    request.razorpayPaymentId,
                    request.razorpaySignature
            );
            // Optionally update auction payment status
            return ResponseEntity.ok(new java.util.HashMap<String, Object>() {{
                put("paymentId", payment.getId());
                put("status", payment.getStatus());
                put("paidAt", payment.getPaidAt());
            }});
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
