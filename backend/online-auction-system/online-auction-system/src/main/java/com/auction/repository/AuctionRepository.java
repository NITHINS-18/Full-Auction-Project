package com.auction.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.auction.entity.Auction;
import java.time.LocalDateTime;

public interface AuctionRepository extends JpaRepository<Auction, Long> {

    List<Auction> findByStatus(String status);

    List<Auction> findBySellerId(Long sellerId);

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
}