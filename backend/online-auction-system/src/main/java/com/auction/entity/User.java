package com.auction.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = true)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;
    @Column(nullable = true)
    private Boolean isVerified = false;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus accountStatus = AccountStatus.INACTIVE;
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = true)
    private String totpSecret;

    // Added role and enabled fields for user status management
    private String role;
    private boolean enabled;

    public String getTotpSecret() {
        return totpSecret;
    }

    public void setTotpSecret(String totpSecret) {
        this.totpSecret = totpSecret;
    }

    // Feature 8: Budget Management
    private Double budgetCap; // User's self-set spending cap (null = no cap)

    private Double totalSpent = 0.0; // Running total of highest bids on won/active auctions

    // Profile fields
    @Column(length = 20)
    private String phone;

    @Column(length = 500)
    private String bio;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String avatarUrl;

    // No-args constructor
    public User() {}

    // All-args constructor
    public User(Long id, String username, String name, String email, String password, String role) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.enabled = false;
        this.totalSpent = 0.0;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Double getBudgetCap() {
        return budgetCap;
    }

    public void setBudgetCap(Double budgetCap) {
        this.budgetCap = budgetCap;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        this.isVerified = true;
        this.accountStatus = AccountStatus.ACTIVE;
    }
    public Double getTotalSpent() {
        return totalSpent == null ? 0.0 : totalSpent;
    }

    public void setTotalSpent(Double totalSpent) {
        this.totalSpent = totalSpent;
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
}