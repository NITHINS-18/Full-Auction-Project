package com.auction.controller;

import com.auction.dto.OrderRequestDTO;
import com.auction.dto.DeliveryStatusUpdateDTO;
import com.auction.entity.Auction;
import com.auction.entity.Order;
import com.auction.entity.DeliveryStatus;
import com.auction.service.OrderService;
import com.auction.repository.AuctionRepository;
import com.auction.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:3000")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private OrderRepository orderRepository;

    // Helper to get current user ID from JWT (assumes principal provides getId())
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException("Unauthenticated");
        }
        Object principal = authentication.getPrincipal();
        try {
            return (Long) principal.getClass().getMethod("getId").invoke(principal);
        } catch (Exception e) {
            throw new RuntimeException("Unable to extract user id from authentication principal", e);
        }
    }

    // 1. Buyer view of won auctions (pending order creation)
    @GetMapping("/winning")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<List<Auction>> getWinningAuctions() {
        Long userId = getCurrentUserId();
        List<Auction> won = auctionRepository.findByWinnerId(userId);
        return ResponseEntity.ok(won);
    }

    // 2. Create order after delivery address + payment verification
    @PostMapping("/{auctionId}")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<Order> createOrder(@PathVariable Long auctionId,
                                             @RequestBody OrderRequestDTO request) {
        Long buyerId = getCurrentUserId();
        Order order = orderService.createOrder(auctionId, buyerId, request);
        return ResponseEntity.ok(order);
    }

    // 3. Buyer view of their orders
    @GetMapping("/my")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<List<Order>> getMyOrders() {
        Long buyerId = getCurrentUserId();
        List<Order> orders = orderService.getOrdersByBuyer(buyerId);
        return ResponseEntity.ok(orders);
    }

    // 4. Seller view of orders for auctions they sold
    @GetMapping("/sold")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<List<Order>> getSoldOrders() {
        Long sellerId = getCurrentUserId();
        List<Order> orders = orderService.getOrdersBySeller(sellerId);
        return ResponseEntity.ok(orders);
    }

    // 5. Seller updates delivery status (and optional tracking number)
    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<Order> updateDeliveryStatus(@PathVariable Long orderId,
                                                      @RequestBody DeliveryStatusUpdateDTO dto) {
        DeliveryStatus status = DeliveryStatus.valueOf(dto.getStatus());
        Order updated = orderService.updateDeliveryStatus(orderId, status, dto.getTrackingNumber());
        return ResponseEntity.ok(updated);
    }

    // 5b. Seller confirms buyer claim
    @PutMapping("/{orderId}/confirm")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<Order> confirmOrder(@PathVariable Long orderId) {
        Long sellerId = getCurrentUserId();
        Order confirmed = orderService.confirmOrder(orderId, sellerId);
        return ResponseEntity.ok(confirmed);
    }

    // 6. Admin view with optional status filter
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Order>> adminGetOrders(@RequestParam(required = false) DeliveryStatus status) {
        if (status != null) {
            return ResponseEntity.ok(orderRepository.findByDeliveryStatus(status));
        }
        return ResponseEntity.ok(orderRepository.findAll());
    }
}
