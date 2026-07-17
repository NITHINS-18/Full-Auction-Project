package com.auction.repository;

import com.auction.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByRazorpayOrderId(String orderId);
    List<Payment> findByAuctionId(Long auctionId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Payment p WHERE p.auction.id = :auctionId")
    void deleteByAuctionId(@Param("auctionId") Long auctionId);
}
