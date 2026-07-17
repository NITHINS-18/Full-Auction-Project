package com.auction.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;
import com.auction.entity.Bid;
import java.util.Optional;

public interface BidRepository extends JpaRepository<Bid, Long> {

    List<Bid> findByAuctionIdOrderByAmountDesc(Long auctionId);
    Optional<Bid> findTopByAuctionIdOrderByAmountDesc(Long auctionId);

    List<Bid> findByBidderIdOrderByBidTimeDesc(Long bidderId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Bid b WHERE b.auction.id = :auctionId")
    void deleteByAuctionId(@Param("auctionId") Long auctionId);

    // Delete all bids placed by a user (used before deleting the user)
    @Modifying
    @Transactional
    @Query("DELETE FROM Bid b WHERE b.bidder.id = :bidderId")
    void deleteByBidderId(@Param("bidderId") Long bidderId);

    // Feature 5: Fraud detection - count bids by same user on same auction
    long countByBidderIdAndAuctionId(Long bidderId, Long auctionId);

    // Feature 5: Get recent bids by same user on same auction (for rapid-bid detection)
    List<Bid> findByBidderIdAndAuctionIdOrderByBidTimeDesc(Long bidderId, Long auctionId);

    // Feature 10: Bid velocity - count bids on an auction within a time window
    long countByAuctionIdAndBidTimeBetween(Long auctionId, LocalDateTime from, LocalDateTime to);

    // Feature 10: Total bids across all auctions in a time window
    long countByBidTimeBetween(LocalDateTime from, LocalDateTime to);

    // Feature 7: Get auctions a user has bid on (for recommendation engine)
    @Query("SELECT DISTINCT b.auction.id FROM Bid b WHERE b.bidder.id = :userId ORDER BY b.bidTime DESC")
    List<Long> findDistinctAuctionIdsByBidderIdOrderByBidTimeDesc(@Param("userId") Long userId);

    // Feature 7: Categories user has engaged with
    @Query("SELECT DISTINCT b.auction.category FROM Bid b WHERE b.bidder.id = :userId")
    List<String> findDistinctCategoriesByBidderId(@Param("userId") Long userId);

    // Feature 2: Get final prices of completed auctions in same category
    @Query("SELECT b.amount FROM Bid b WHERE b.auction.category = :category " +
           "AND b.auction.status = 'EXPIRED' " +
           "AND b.amount = b.auction.currentPrice " +
           "ORDER BY b.auction.endTime DESC")
    List<Double> findFinalPricesByCategory(@Param("category") String category);

    // Feature 10: Count total bids
    // Feature 5: Shill detection - count distinct bidders on an auction
    @Query("SELECT COUNT(DISTINCT b.bidder.id) FROM Bid b WHERE b.auction.id = :auctionId")
    long countDistinctBiddersByAuctionId(@Param("auctionId") Long auctionId);
    long countByAuctionId(Long auctionId);
    long count();
}
