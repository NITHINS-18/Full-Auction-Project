package com.auction.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Feature 5: Fraud / Anomaly Detection
 * Stores flagged suspicious bidding patterns for admin review.
 */
@Entity
@Table(name = "fraud_flags")
public class FraudFlag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "auction_id", nullable = false)
    private Auction auction;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "suspect_user_id", nullable = false)
    private User suspectUser;

    @Column(nullable = false, length = 512)
    private String reason; // Human-readable description of the anomaly

    @Column(nullable = false)
    private String flagType; // RAPID_BIDDING, SHILL_BIDDING, LARGE_JUMP, SAME_IP_MULTI_ACCOUNT

    @Column(nullable = false)
    private LocalDateTime flaggedAt;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean resolved = false;

    private LocalDateTime resolvedAt;

    private String resolvedBy; // Admin username who resolved it

    public FraudFlag() {}

    public FraudFlag(Auction auction, User suspectUser, String reason, String flagType) {
        this.auction = auction;
        this.suspectUser = suspectUser;
        this.reason = reason;
        this.flagType = flagType;
        this.flaggedAt = LocalDateTime.now();
        this.resolved = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Auction getAuction() { return auction; }
    public void setAuction(Auction auction) { this.auction = auction; }

    public User getSuspectUser() { return suspectUser; }
    public void setSuspectUser(User suspectUser) { this.suspectUser = suspectUser; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getFlagType() { return flagType; }
    public void setFlagType(String flagType) { this.flagType = flagType; }

    public LocalDateTime getFlaggedAt() { return flaggedAt; }
    public void setFlaggedAt(LocalDateTime flaggedAt) { this.flaggedAt = flaggedAt; }

    public Boolean getResolved() { return resolved == null ? false : resolved; }
    public void setResolved(Boolean resolved) { this.resolved = resolved; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }

    public String getResolvedBy() { return resolvedBy; }
    public void setResolvedBy(String resolvedBy) { this.resolvedBy = resolvedBy; }
}
