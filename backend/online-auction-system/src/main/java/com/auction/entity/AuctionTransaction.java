package com.auction.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents the post‑auction transaction workflow between buyer and seller.
 */
@Entity
@Table(name = "auction_transactions")
public class AuctionTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "auction_id", nullable = false)
    private Auction auction;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    // Monetary amount of the winning bid
    @Column(nullable = false)
    private Double amount;

    // Shipping details supplied by buyer
    private String shippingAddress;
    private String recipientName;
    private String phoneNumber;

    // UPI payment reference supplied by buyer after scanning QR
    private String upiReference;

    // Current status of the transaction (PENDING_DETAILS, PENDING_PAYMENT, PENDING_CONFIRMATION, PAID, SHIPPED, DELIVERED)
    @Column(nullable = false, length = 32)
    private String status;

    // Shipment tracking info supplied by seller
    private String trackingNumber;
    private String carrier;

    // Timestamps for state transitions
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime paidAt;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;

    // ---------------- Constructors ----------------
    public AuctionTransaction() {}

    public AuctionTransaction(Auction auction, User buyer, User seller, Double amount) {
        this.auction = auction;
        this.buyer = buyer;
        this.seller = seller;
        this.amount = amount;
        this.status = "PENDING_DETAILS";
        this.createdAt = LocalDateTime.now();
    }

    // ---------------- Getters / Setters ----------------
    public Long getId() { return id; }
    public Auction getAuction() { return auction; }
    public void setAuction(Auction auction) { this.auction = auction; }
    public User getBuyer() { return buyer; }
    public void setBuyer(User buyer) { this.buyer = buyer; }
    public User getSeller() { return seller; }
    public void setSeller(User seller) { this.seller = seller; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getUpiReference() { return upiReference; }
    public void setUpiReference(String upiReference) { this.upiReference = upiReference; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    public String getCarrier() { return carrier; }
    public void setCarrier(String carrier) { this.carrier = carrier; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
    public LocalDateTime getShippedAt() { return shippedAt; }
    public void setShippedAt(LocalDateTime shippedAt) { this.shippedAt = shippedAt; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }
}
