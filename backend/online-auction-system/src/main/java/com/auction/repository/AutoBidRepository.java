package com.auction.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import com.auction.entity.AutoBid;

public interface AutoBidRepository extends JpaRepository<AutoBid, Long> {

    // Get all active proxy bids for an auction (sorted by max amount desc - for conflict resolution)
    List<AutoBid> findByAuctionIdAndActiveTrueOrderByMaxAmountDesc(Long auctionId);

    // Check if a specific user has an active proxy bid on a specific auction
    Optional<AutoBid> findByAuctionIdAndBidderIdAndActiveTrue(Long auctionId, Long bidderId);

    // New method to fetch any auto-bid (active or inactive) for upsert logic
    Optional<AutoBid> findByAuctionIdAndBidderId(Long auctionId, Long bidderId);

    // All proxy bids by bidder
    List<AutoBid> findByBidderIdAndActiveTrue(Long bidderId);

    // Delete all auto-bids for a bidder (used before deleting the user)
    @Modifying
    @Transactional
    @Query("DELETE FROM AutoBid a WHERE a.bidder.id = :bidderId")
    void deleteByBidderId(@Param("bidderId") Long bidderId);

    // Delete all auto-bids for an auction (used before deleting the auction)
    @Modifying
    @Transactional
    @Query("DELETE FROM AutoBid a WHERE a.auction.id = :auctionId")
    void deleteByAuctionId(@Param("auctionId") Long auctionId);
}
