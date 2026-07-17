package com.auction.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import com.auction.entity.FraudFlag;

public interface FraudFlagRepository extends JpaRepository<FraudFlag, Long> {

    List<FraudFlag> findAllByOrderByFlaggedAtDesc();

    List<FraudFlag> findByResolvedFalseOrderByFlaggedAtDesc();

    List<FraudFlag> findByAuctionId(Long auctionId);

    List<FraudFlag> findBySuspectUserId(Long userId);

    long countByResolvedFalse();

    // Check if a specific flag type already exists for a user on an auction (avoid duplicate flags)
    boolean existsByAuctionIdAndSuspectUserIdAndFlagTypeAndResolvedFalse(
        Long auctionId, Long userId, String flagType);

    // Delete all fraud flags for a suspect user (used before deleting the user)
    @Modifying
    @Transactional
    @Query("DELETE FROM FraudFlag f WHERE f.suspectUser.id = :userId")
    void deleteBySuspectUserId(@Param("userId") Long userId);

    // Delete all fraud flags for an auction (used before deleting the auction)
    @Modifying
    @Transactional
    @Query("DELETE FROM FraudFlag f WHERE f.auction.id = :auctionId")
    void deleteByAuctionId(@Param("auctionId") Long auctionId);
}
