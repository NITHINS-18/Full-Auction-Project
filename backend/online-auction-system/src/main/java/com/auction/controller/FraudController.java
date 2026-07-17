package com.auction.controller;

import com.auction.entity.FraudFlag;
import com.auction.entity.User;
import com.auction.repository.UserRepository;
import com.auction.security.UserDetailsImpl;
import com.auction.service.FraudDetectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Feature 5: Fraud Detection Controller (admin-only)
 */
@RestController
@RequestMapping("/api/admin/fraud")
@CrossOrigin(origins = "http://localhost:3000")
public class FraudController {

    @Autowired
    private FraudDetectionService fraudDetectionService;

    @Autowired
    private UserRepository userRepository;

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl details = (UserDetailsImpl) auth.getPrincipal();
        return details.getUsername();
    }

    @GetMapping("/flags")
    public ResponseEntity<List<FraudFlag>> getAllFlags(
            @RequestParam(defaultValue = "false") boolean unresolvedOnly) {
        if (unresolvedOnly) {
            return ResponseEntity.ok(fraudDetectionService.getUnresolvedFlags());
        }
        return ResponseEntity.ok(fraudDetectionService.getAllFlags());
    }

    @PutMapping("/flags/{id}/resolve")
    public ResponseEntity<?> resolveFlag(@PathVariable Long id) {
        try {
            FraudFlag resolved = fraudDetectionService.resolveFlag(id, getCurrentUsername());
            return ResponseEntity.ok(resolved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/flags/count")
    public ResponseEntity<?> getUnresolvedCount() {
        return ResponseEntity.ok(fraudDetectionService.countUnresolved());
    }
}
