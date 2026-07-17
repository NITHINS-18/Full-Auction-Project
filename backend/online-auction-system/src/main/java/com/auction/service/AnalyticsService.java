package com.auction.service;

import com.auction.entity.Auction;
import com.auction.repository.AuctionRepository;
import com.auction.repository.BidRepository;
import com.auction.repository.FraudFlagRepository;
import com.auction.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Feature 10: Analytics Service
 * Provides seller-level and admin-level analytics metrics.
 */
@Service
public class AnalyticsService {

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FraudFlagRepository fraudFlagRepository;

    /**
     * Get analytics for a specific seller.
     * Returns: total views, total bids received, watcher counts, revenue, auction breakdown.
     */
    public Map<String, Object> getSellerAnalytics(Long sellerId) {
        List<Auction> allAuctions = auctionRepository.findBySellerId(sellerId);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourAgo = now.minusHours(1);

        long totalViews = allAuctions.stream().mapToLong(Auction::getViewCount).sum();
        long totalWatchers = allAuctions.stream().mapToLong(Auction::getWatcherCount).sum();

        long activeCount = allAuctions.stream().filter(a -> "APPROVED".equals(a.getStatus()) && a.getEndTime().isAfter(now)).count();
        long pendingCount = allAuctions.stream().filter(a -> "PENDING".equals(a.getStatus())).count();
        long expiredCount = allAuctions.stream().filter(a -> "EXPIRED".equals(a.getStatus())).count();

        // Total bid count received on seller's auctions
        long totalBidsReceived = allAuctions.stream()
                .mapToLong(a -> bidRepository.countByAuctionIdAndBidTimeBetween(a.getId(), LocalDateTime.MIN, now))
                .sum();

        // Bid velocity (bids in last hour across all seller's auctions)
        long bidsLastHour = allAuctions.stream()
                .mapToLong(a -> bidRepository.countByAuctionIdAndBidTimeBetween(a.getId(), oneHourAgo, now))
                .sum();

        // Revenue = sum of currentPrice for expired/closed auctions
        double totalRevenue = allAuctions.stream()
                .filter(a -> "EXPIRED".equals(a.getStatus()) && a.getCurrentPrice() != null)
                .mapToDouble(Auction::getCurrentPrice)
                .sum();

        // Per-auction detail with bid velocity
        List<Map<String, Object>> auctionDetails = allAuctions.stream().map(a -> {
            Map<String, Object> detail = new HashMap<>();
            detail.put("id", a.getId());
            detail.put("title", a.getTitle());
            detail.put("status", a.getStatus());
            detail.put("category", a.getCategory());
            detail.put("startingPrice", a.getStartingPrice());
            detail.put("currentPrice", a.getCurrentPrice() != null ? a.getCurrentPrice() : a.getStartingPrice());
            detail.put("viewCount", a.getViewCount());
            detail.put("watcherCount", a.getWatcherCount());
            detail.put("endTime", a.getEndTime().toString());
            long bidsOnThisAuction = bidRepository.countByAuctionIdAndBidTimeBetween(
                    a.getId(), LocalDateTime.MIN, now);
            detail.put("totalBids", bidsOnThisAuction);
            long bidVelocity = bidRepository.countByAuctionIdAndBidTimeBetween(
                    a.getId(), oneHourAgo, now);
            detail.put("bidsLastHour", bidVelocity);
            return detail;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("totalAuctions", allAuctions.size());
        result.put("activeAuctions", activeCount);
        result.put("pendingAuctions", pendingCount);
        result.put("expiredAuctions", expiredCount);
        result.put("totalViews", totalViews);
        result.put("totalWatchers", totalWatchers);
        result.put("totalBidsReceived", totalBidsReceived);
        result.put("bidsLastHour", bidsLastHour);
        result.put("totalRevenue", Math.round(totalRevenue * 100.0) / 100.0);
        result.put("auctions", auctionDetails);

        return result;
    }

    /**
     * Get platform-wide analytics for admin.
     */
    public Map<String, Object> getAdminAnalytics() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourAgo = now.minusHours(1);
        LocalDateTime oneDayAgo = now.minusHours(24);

        long totalUsers = userRepository.count();
        long totalAuctions = auctionRepository.count();
        long activeAuctions = auctionRepository.countByStatus("APPROVED");
        long pendingAuctions = auctionRepository.countByStatus("PENDING");
        long expiredAuctions = auctionRepository.countByStatus("EXPIRED");
        long totalBids = bidRepository.count();
        long bidsLast24h = bidRepository.countByBidTimeBetween(oneDayAgo, now);
        long bidsLastHour = bidRepository.countByBidTimeBetween(oneHourAgo, now);
        long unresolvedFlags = fraudFlagRepository.countByResolvedFalse();

        // Top categories by auction count
        List<Auction> allAuctions = auctionRepository.findAll();
        Map<String, Long> categoryBreakdown = allAuctions.stream()
                .filter(a -> a.getCategory() != null)
                .collect(Collectors.groupingBy(Auction::getCategory, Collectors.counting()));

        // Total platform revenue
        double totalRevenue = allAuctions.stream()
                .filter(a -> "EXPIRED".equals(a.getStatus()) && a.getCurrentPrice() != null)
                .mapToDouble(Auction::getCurrentPrice)
                .sum();

        Map<String, Object> result = new HashMap<>();
        result.put("totalUsers", totalUsers);
        result.put("totalAuctions", totalAuctions);
        result.put("activeAuctions", activeAuctions);
        result.put("pendingAuctions", pendingAuctions);
        result.put("expiredAuctions", expiredAuctions);
        result.put("totalBids", totalBids);
        result.put("bidsLast24h", bidsLast24h);
        result.put("bidsLastHour", bidsLastHour);
        result.put("unresolvedFraudFlags", unresolvedFlags);
        result.put("categoryBreakdown", categoryBreakdown);
        result.put("totalRevenue", Math.round(totalRevenue * 100.0) / 100.0);

        return result;
    }
}
