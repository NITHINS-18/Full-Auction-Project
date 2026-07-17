package com.auction.repository;

import com.auction.entity.AuctionTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<AuctionTransaction, Long> {
    // Find transaction by auction id
    AuctionTransaction findByAuctionId(Long auctionId);
    // Find all transactions for a buyer
    List<AuctionTransaction> findByBuyerId(Long buyerId);
    // Find all transactions for a seller
    List<AuctionTransaction> findBySellerId(Long sellerId);

    @Modifying
    @Transactional
    @Query("DELETE FROM AuctionTransaction t WHERE t.auction.id = :auctionId")
    void deleteByAuctionId(@Param("auctionId") Long auctionId);
}
