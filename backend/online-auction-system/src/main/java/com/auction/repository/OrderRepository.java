package com.auction.repository;

import com.auction.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByBuyerId(Long buyerId);
    List<Order> findBySellerId(Long sellerId);
    List<Order> findByDeliveryStatus(com.auction.entity.DeliveryStatus status);
    Optional<Order> findByRazorpayOrderId(String razorpayOrderId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Order o WHERE o.auction.id = :auctionId")
    void deleteByAuctionId(@Param("auctionId") Long auctionId);
}
