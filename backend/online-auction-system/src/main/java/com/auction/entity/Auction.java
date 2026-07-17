package com.auction.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auctions")
public class Auction {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Double startingPrice;

    private Double currentPrice;

    private Double maxBidLimit; // Optional: seller-set maximum bid cap

    private Double reservePrice; // Suggested/set reserve price (Feature 6)

    @Column(nullable = false)
    private LocalDateTime endTime;

    private String category;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String imageUrl;

    @Column(nullable = false)
    private String status; // PENDING, APPROVED, DISABLED, EXPIRED
    private String paymentStatus = "UNPAID"; // UNPAID / PAID

    @Column(columnDefinition = "BIGINT DEFAULT 0")
    private Long viewCount = 0L; // Feature 10: analytics

    @Column(columnDefinition = "BIGINT DEFAULT 0")
    private Long watcherCount = 0L; // Feature 10: analytics

    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean antiSnipeExtended = false; // Feature 3: anti-sniping flag

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(name = "winner_id")
    private Long winnerId; // ID of winning bidder

    public Auction() {}

    public Auction(Long id, String title, String description, Double startingPrice, Double currentPrice,
                    Double maxBidLimit, Double reservePrice, LocalDateTime endTime, String category,
                    String imageUrl, String status, User seller) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.startingPrice = startingPrice;
        this.currentPrice = currentPrice;
        this.maxBidLimit = maxBidLimit;
        this.reservePrice = reservePrice;
        this.endTime = endTime;
        this.category = category;
        this.imageUrl = imageUrl;
        this.status = status;
        this.seller = seller;
        this.viewCount = 0L;
        this.watcherCount = 0L;
        this.antiSnipeExtended = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getStartingPrice() {
        return startingPrice;
    }

    public void setStartingPrice(Double startingPrice) {
        this.startingPrice = startingPrice;
    }

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public Double getMaxBidLimit() {
        return maxBidLimit;
    }

    public void setMaxBidLimit(Double maxBidLimit) {
        this.maxBidLimit = maxBidLimit;
    }

    public Double getReservePrice() {
        return reservePrice;
    }

    public void setReservePrice(Double reservePrice) {
        this.reservePrice = reservePrice;
    }

    public Long getViewCount() {
        return viewCount == null ? 0L : viewCount;
    }

    public void setViewCount(Long viewCount) {
        this.viewCount = viewCount;
    }

    public Long getWatcherCount() {
        return watcherCount == null ? 0L : watcherCount;
    }

    public void setWatcherCount(Long watcherCount) {
        this.watcherCount = watcherCount;
    }

    public Boolean getAntiSnipeExtended() {
        return antiSnipeExtended == null ? false : antiSnipeExtended;
    }

    public void setAntiSnipeExtended(Boolean antiSnipeExtended) {
        this.antiSnipeExtended = antiSnipeExtended;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public User getSeller() {
        return seller;
    }

    public void setSeller(User seller) {
        this.seller = seller;
    }

    public Long getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(Long winnerId) {
        this.winnerId = winnerId;
    }

    public String getPaymentStatus() {
        return paymentStatus == null ? "UNPAID" : paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}