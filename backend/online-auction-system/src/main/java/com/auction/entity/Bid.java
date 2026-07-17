package com.auction.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bids")
public class Bid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private LocalDateTime bidTime;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "auction_id", nullable = false)
    private Auction auction;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "bidder_id", nullable = false)
    private User bidder;

    // Feature 1 & 9: Audit trail — was this bid placed by the auto-bidding system?
    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isAutoBid = false;

    // No-args constructor
    public Bid() {}

    // All-args constructor
    public Bid(Long id, Double amount, LocalDateTime bidTime, Auction auction, User bidder) {
        this.id = id;
        this.amount = amount;
        this.bidTime = bidTime;
        this.auction = auction;
        this.bidder = bidder;
        this.isAutoBid = false;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public Double getAmount() {
        return amount;
    }

    public LocalDateTime getBidTime() {
        return bidTime;
    }

    public Auction getAuction() {
        return auction;
    }

    public User getBidder() {
        return bidder;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public void setBidTime(LocalDateTime bidTime) {
        this.bidTime = bidTime;
    }

    public void setAuction(Auction auction) {
        this.auction = auction;
    }

    public void setBidder(User bidder) {
        this.bidder = bidder;
    }

    public Boolean getIsAutoBid() {
        return isAutoBid == null ? false : isAutoBid;
    }

    public void setIsAutoBid(Boolean isAutoBid) {
        this.isAutoBid = isAutoBid;
    }
}
