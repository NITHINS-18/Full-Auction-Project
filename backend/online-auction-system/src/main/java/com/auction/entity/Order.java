package com.auction.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "auction_id", nullable = false)
    private Auction auction;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;



    @Column(name = "winning_bid_amount", nullable = false)
    private Double winningBidAmount;

    @Embedded
    private DeliveryAddress deliveryAddress;

    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate = LocalDateTime.now();

    @Column(name = "payment_id")
    private String paymentId; // Razorpay payment ID

    @Column(name = "razorpay_order_id")
    private String razorpayOrderId; // Razorpay order ID

    @Column(name = "payment_status")
    private String paymentStatus; // e.g., PAID, UNPAID, FAILED

    @Column(name = "payment_date")
    private LocalDateTime paymentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status")
    private DeliveryStatus deliveryStatus;

    @Column(name = "tracking_number")
    private String trackingNumber;

    @Column(name = "estimated_delivery_date")
    private LocalDateTime estimatedDeliveryDate;

    // Getters and setters omitted for brevity; generate them via IDE.

    public Order() {}

    // Constructor with essential fields
    public Order(Auction auction, User buyer, User seller, Double winningBidAmount, DeliveryAddress deliveryAddress) {
        this.auction = auction;
        this.buyer = buyer;
        this.seller = seller;
        this.winningBidAmount = winningBidAmount;
        this.deliveryAddress = deliveryAddress;
        this.deliveryStatus = DeliveryStatus.PROCESSING;
    }

    
    // --- Getters and Setters ---
    public Long getId() { return id; }
    public Auction getAuction() { return auction; }
    public User getBuyer() { return buyer; }
    public User getSeller() { return seller; }
    public Double getWinningBidAmount() { return winningBidAmount; }
    public DeliveryAddress getDeliveryAddress() { return deliveryAddress; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public DeliveryStatus getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(DeliveryStatus deliveryStatus) { this.deliveryStatus = deliveryStatus; }
    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    public LocalDateTime getEstimatedDeliveryDate() { return estimatedDeliveryDate; }
    public void setEstimatedDeliveryDate(LocalDateTime estimatedDeliveryDate) { this.estimatedDeliveryDate = estimatedDeliveryDate; }

}
