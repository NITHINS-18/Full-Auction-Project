package com.auction.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDateTime;

/**
 * Feature 1: Proxy/Auto-Bidding
 * Persists a user's proxy bid configuration for a specific auction.
 * The system will auto-place incremental bids on their behalf up to maxAmount.
 */
@Entity
@Table(name = "auto_bids", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"auction_id", "bidder_id"})
})
public class AutoBid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "auction_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Auction auction;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "bidder_id", nullable = false)
    private User bidder;

    @Column(nullable = false)
    private Double maxAmount; // The maximum amount this user is willing to auto-bid up to

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean active = true; // False when cancelled or auction ended

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();

    public AutoBid() {}

    public AutoBid(Auction auction, User bidder, Double maxAmount) {
        this.auction = auction;
        this.bidder = bidder;
        this.maxAmount = maxAmount;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Auction getAuction() { return auction; }
    public void setAuction(Auction auction) { this.auction = auction; }

    public User getBidder() { return bidder; }
    public void setBidder(User bidder) { this.bidder = bidder; }

    public Double getMaxAmount() { return maxAmount; }
    public void setMaxAmount(Double maxAmount) {
        this.maxAmount = maxAmount;
        this.updatedAt = LocalDateTime.now();
    }

    public Boolean getActive() { return active == null ? false : active; }
    public void setActive(Boolean active) {
        this.active = active;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
