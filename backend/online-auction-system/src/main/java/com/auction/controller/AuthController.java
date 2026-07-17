package com.auction.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.auction.dto.LoginRequest;
import com.auction.dto.RegisterResponse;
import com.auction.dto.RegisterRequest;
import com.auction.dto.VerifyOtpRequest;
import com.auction.security.JwtUtils;
import com.auction.security.UserDetailsImpl;
import com.auction.service.UserService;
import com.auction.service.OtpService;
import com.auction.dto.ResendOtpRequest;
import com.auction.entity.EmailVerification;
import java.util.Optional;
import com.auction.repository.EmailVerificationRepository;
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private OtpService otpService;

    @Autowired
    private EmailVerificationRepository emailVerificationRepository;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest signUpRequest) {
        logger.info("Register request received for username: {}", signUpRequest.getUsername());
        try {
            RegisterResponse response = userService.register(signUpRequest);
            if (response.getMessage().toLowerCase().contains("exists")) {
                logger.warn("Registration failed: {}", response.getMessage());
                return ResponseEntity.badRequest().body(Map.of("message", response.getMessage()));
            }
            logger.info("Registration successful: {}", response.getMessage());
            return ResponseEntity.ok(Map.of("message", response.getMessage()));
        } catch (Exception ex) {
            logger.error("Registration error: {}", ex.getMessage(), ex);
            return ResponseEntity.status(500).body(Map.of("message", ex.getMessage()));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest request) {
        boolean valid = otpService.verifyOtp(request.getEmail(), request.getOtp());
        if (!valid) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired OTP"));
        }
        // OTP is valid — now create the real User from the pending registration data
        boolean created = userService.createUserAfterVerification(request.getEmail());
        if (created) {
            return ResponseEntity.ok(Map.of("message", "Verification successful"));
        } else {
            return ResponseEntity.status(500).body(Map.of("message", "Verification failed: registration data not found. Please register again."));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        logger.info("Login attempt for username: {}", loginRequest.getUsername());
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = new JwtUtils().generateJwtToken(authentication);
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            logger.info("Login successful for user id: {}", userDetails.getId());
            return ResponseEntity.ok(Map.of(
                    "token", jwt,
                    "id", userDetails.getId(),
                    "username", userDetails.getUsername(),
                    "email", userDetails.getEmail(),
                    "role", userDetails.getAuthorities().stream().findFirst()
                            .map(org.springframework.security.core.GrantedAuthority::getAuthority)
                            .map(r -> r.replace("ROLE_", ""))
                            .orElse("BUYER")
            ));
        } catch (Exception ex) {
            logger.warn("Login failed for username {}: {}", loginRequest.getUsername(), ex.getMessage());
            return ResponseEntity.status(401).body(Map.of("message", ex.getMessage()));
        }
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(@RequestBody ResendOtpRequest request) {
        String email = request.getEmail();
        LocalDateTime now = LocalDateTime.now();

        Optional<EmailVerification> latestOpt = emailVerificationRepository.findTopByEmailOrderByCreatedAtDesc(email);
        if (latestOpt.isPresent()) {
            EmailVerification latest = latestOpt.get();
            Duration since = Duration.between(latest.getCreatedAt(), now);
            if (since.getSeconds() < 60) {
                return ResponseEntity.status(429).body(Map.of("message", "Please wait before requesting another OTP"));
            }
        }

        if (latestOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "No pending registration found. Please register again."));
        }

        // Preserve the registration data (username, password, role) from the old record
        EmailVerification old = latestOpt.get();
        String otp = otpService.generateOtp();
        EmailVerification newVerification = new EmailVerification(
                email,
                old.getUsername(),
                old.getPassword(),
                old.getRole(),
                otp,
                now.plusMinutes(10)
        );
        emailVerificationRepository.deleteByEmail(email);
        emailVerificationRepository.save(newVerification);
        otpService.sendOtpEmail(email, otp);
        return ResponseEntity.ok(Map.of("message", "OTP resent"));
    }
}
