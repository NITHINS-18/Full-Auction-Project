package com.auction.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import com.auction.entity.AccountStatus;

@Entity
@Table(name = "email_verification")
public class EmailVerification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String otp;
    private LocalDateTime expiresAt;
    private Boolean isVerified = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus accountStatus = AccountStatus.INACTIVE;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // Temporary registration data — stored here until OTP is verified
    // Only after successful OTP verification will the User be created
    private String username;

    @Column(length = 512)
    private String password; // BCrypt encoded password

    private String role;
    private boolean enabled;

    public EmailVerification() {}

    // Used when storing registration data temporarily (before OTP verification)
    public EmailVerification(String email, String username, String password, String role,
                             String otp, LocalDateTime expiresAt) {
        this.email = email;
        this.username = username;
        this.password = password;
        this.role = role;
        this.otp = otp;
        this.expiresAt = expiresAt;
        this.createdAt = LocalDateTime.now();
    }

    // Legacy constructor (kept for resend-otp flow)
    public EmailVerification(String email, String otp, LocalDateTime expiresAt, LocalDateTime createdAt) {
        this.email = email;
        this.otp = otp;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        this.isVerified = true;
        this.accountStatus = AccountStatus.ACTIVE;
    }
}
