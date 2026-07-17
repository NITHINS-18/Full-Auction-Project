package com.auction.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.auction.entity.Auction;
import java.time.LocalDateTime;


public interface AuctionRepository extends JpaRepository<Auction, Long> {

    List<Auction> findByStatus(String status);
    List<Auction> findByWinnerId(Long winnerId);
    // Method moved to BidRepository
    List<Auction> findByStatusAndEndTimeBefore(String status, java.time.LocalDateTime endTime);

    List<Auction> findBySellerId(Long sellerId);

    List<Auction> findBySellerIdAndStatus(Long sellerId, String status);

    // Active auctions: status is APPROVED and endTime > current time
    @Query("SELECT a FROM Auction a WHERE a.status = 'APPROVED' AND a.endTime > :now")
    List<Auction> findActiveAuctions(@Param("now") LocalDateTime now);

    // Search and filter active auctions
    @Query("SELECT a FROM Auction a WHERE a.status = 'APPROVED' AND a.endTime > :now " +
           "AND (:category IS NULL OR a.category = :category) " +
           "AND (:query IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(a.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Auction> searchActiveAuctions(
        @Param("now") LocalDateTime now,
        @Param("category") String category,
        @Param("query") String query
    );

    // Feature 2 & 6: Get completed auctions by category for price analysis
    @Query("SELECT a FROM Auction a WHERE a.category = :category AND a.status = 'EXPIRED' ORDER BY a.endTime DESC")
    List<Auction> findCompletedByCategory(@Param("category") String category);

    // Feature 7: Get active auctions in specified categories (for recommendations)
    @Query("SELECT a FROM Auction a WHERE a.status = 'APPROVED' AND a.endTime > :now " +
           "AND a.category IN :categories ORDER BY a.endTime ASC")
    List<Auction> findActiveAuctionsByCategories(
        @Param("now") LocalDateTime now,
        @Param("categories") List<String> categories
    );

    // Feature 7: Get popular auctions by bid count (for new user recommendations)
    @Query("SELECT a FROM Auction a WHERE a.status = 'APPROVED' AND a.endTime > :now " +
           "ORDER BY a.currentPrice DESC")
    List<Auction> findMostActiveAuctions(@Param("now") LocalDateTime now);

    // Feature 10: Count auctions by status
    long countByStatus(String status);
}