package com.auction.service;

import com.auction.entity.*;
import com.auction.repository.UserRepository;
import com.auction.repository.OrderRepository;
import com.auction.repository.AuctionRepository;
import com.auction.repository.PaymentRepository;
import com.auction.dto.OrderRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.auction.repository.BidRepository bidRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PaymentService paymentService;

    /**
     * Create a new order after the buyer provides delivery address.
     * This method assumes the buyer is the winner of the auction.
     */
    @Transactional
    public Order createOrder(Long auctionId, Long buyerId, OrderRequestDTO request) {
        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() -> new RuntimeException("Auction not found"));
                
        // If the scheduled task has not run yet, dynamically resolve the winner on request
        if (auction.getWinnerId() == null) {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            if (auction.getEndTime().isBefore(now)) {
                var winningBid = bidRepository.findTopByAuctionIdOrderByAmountDesc(auctionId)
                        .orElseThrow(() -> new RuntimeException("No bids found to determine a winner"));
                auction.setWinnerId(winningBid.getBidder().getId());
                auction.setStatus("SOLD");
                auctionRepository.save(auction);
            }
        }

        // Verify that the caller is the winning bidder
        if (auction.getWinnerId() == null || !auction.getWinnerId().equals(buyerId)) {
            throw new RuntimeException("Only the winning buyer can create an order");
        }

        // Check if order already exists
        java.util.List<Order> existingOrders = orderRepository.findByBuyerId(buyerId);
        for (Order o : existingOrders) {
            if (o.getAuction().getId().equals(auctionId)) {
                return o;
            }
        }

        // Load buyer entity via UserRepository
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer not found"));

        // Build DeliveryAddress embeddable
        DeliveryAddress address = new DeliveryAddress(
                request.getFullName(),
                request.getMobileNumber(),
                request.getAddressLine(),
                request.getCity(),
                request.getState(),
                request.getPincode()
        );

        double bidAmount = auction.getCurrentPrice() != null ? auction.getCurrentPrice() : auction.getStartingPrice();

        Order order = new Order(
                auction,
                buyer,
                auction.getSeller(),
                bidAmount,
                address
        );
        order.setRazorpayOrderId("order_mock_" + System.currentTimeMillis());
        order.setPaymentStatus("PENDING_CONFIRMATION");
        order.setDeliveryStatus(DeliveryStatus.PROCESSING);
        
        Order savedOrder = orderRepository.save(order);

        // Send Email to Buyer
        String buyerSubject = "Auction Claim Registered: " + auction.getTitle();
        String buyerBody = "Dear " + buyer.getUsername() + ",\n\n" +
                "Your claim for the auction \"" + auction.getTitle() + "\" has been successfully submitted.\n" +
                "The seller \"" + auction.getSeller().getUsername() + "\" has been notified to confirm the claim. " +
                "Once confirmed, you can proceed with the payment from your dashboard.\n\n" +
                "Amount: ₹" + bidAmount + "\n\n" +
                "Best regards,\nAuction Team";
        notificationService.sendEmail(buyer.getEmail(), buyerSubject, buyerBody);

        // Send Email to Seller
        String sellerSubject = "Action Required: Confirm Won Auction Claim - " + auction.getTitle();
        String sellerBody = "Dear " + auction.getSeller().getUsername() + ",\n\n" +
                "Buyer " + buyer.getUsername() + " has claimed the won item \"" + auction.getTitle() + "\" and provided shipping details.\n" +
                "Please log in to your dashboard to confirm the claim and share your payment details/QR code with the buyer.\n\n" +
                "Buyer Name: " + request.getFullName() + "\n" +
                "Phone: " + request.getMobileNumber() + "\n" +
                "Delivery Address: " + request.getAddressLine() + ", " + request.getCity() + ", " + request.getState() + " - " + request.getPincode() + "\n\n" +
                "Best regards,\nAuction Team";
        notificationService.sendEmail(auction.getSeller().getEmail(), sellerSubject, sellerBody);

        return savedOrder;
    }

    @Transactional
    public Order confirmOrder(Long orderId, Long sellerId) {
        Order order = getOrder(orderId);
        if (!order.getSeller().getId().equals(sellerId)) {
            throw new RuntimeException("Unauthorized: Only the seller of this item can confirm the order.");
        }
        order.setPaymentStatus("AWAITING_PAYMENT");
        Order saved = orderRepository.save(order);

        // Notify Buyer
        String buyerSubject = "Seller Confirmed: Proceed to Pay for " + order.getAuction().getTitle();
        String buyerBody = "Dear " + order.getBuyer().getUsername() + ",\n\n" +
                "The seller has confirmed your claim for \"" + order.getAuction().getTitle() + "\".\n" +
                "Please go to your dashboard, view the order, and complete your payment via Razorpay or UPI QR Code.\n\n" +
                "Amount to Pay: ₹" + order.getWinningBidAmount() + "\n\n" +
                "Best regards,\nAuction Team";
        notificationService.sendEmail(order.getBuyer().getEmail(), buyerSubject, buyerBody);

        return saved;
    }

    public Order getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public java.util.List<Order> getOrdersByBuyer(Long buyerId) {
        return orderRepository.findByBuyerId(buyerId);
    }

    public java.util.List<Order> getOrdersBySeller(Long sellerId) {
        return orderRepository.findBySellerId(sellerId);
    }

    @Transactional
    public Order updateDeliveryStatus(Long orderId, DeliveryStatus status, String trackingNumber) {
        Order order = getOrder(orderId);
        order.setDeliveryStatus(status);
        if (trackingNumber != null) {
            order.setTrackingNumber(trackingNumber);
        }
        return orderRepository.save(order);
    }
}
