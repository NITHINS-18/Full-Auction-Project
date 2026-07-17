package com.auction.service;

import com.auction.entity.Auction;
import com.auction.repository.AuctionRepository;
import com.auction.repository.BidRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Feature 7: Personalized Auction Recommendations
 * Recommends auctions based on user's bidding history categories.
 * Falls back to most popular active auctions for new users.
 */
@Service
public class RecommendationService {

    private static final int MAX_RECOMMENDATIONS = 6;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidRepository bidRepository;

    /**
     * Get personalized auction recommendations for a user.
     * Strategy:
     * 1. Find categories the user has bid on.
     * 2. Return active auctions in those categories (excluding ones already bid on).
     * 3. If not enough, fill with popular auctions.
     */
    public List<Auction> getRecommendations(Long userId) {
        LocalDateTime now = LocalDateTime.now();

        // Get categories this user has engaged with
        List<String> preferredCategories = bidRepository.findDistinctCategoriesByBidderId(userId);
        // Get auction IDs user has already bid on (exclude from recommendations)
        List<Long> alreadyBidOn = bidRepository.findDistinctAuctionIdsByBidderIdOrderByBidTimeDesc(userId);

        List<Auction> recommendations = new ArrayList<>();

        if (!preferredCategories.isEmpty()) {
            // Find active auctions in preferred categories
            List<Auction> categoryMatches = auctionRepository
                    .findActiveAuctionsByCategories(now, preferredCategories);

            // Filter out auctions user has already bid on
            categoryMatches = categoryMatches.stream()
                    .filter(a -> !alreadyBidOn.contains(a.getId()))
                    .collect(Collectors.toList());

            recommendations.addAll(categoryMatches);
        }

        // Top off with popular auctions if needed
        if (recommendations.size() < MAX_RECOMMENDATIONS) {
            List<Auction> popular = auctionRepository.findMostActiveAuctions(now);
            for (Auction a : popular) {
                if (recommendations.size() >= MAX_RECOMMENDATIONS) break;
                if (!alreadyBidOn.contains(a.getId()) &&
                    recommendations.stream().noneMatch(r -> r.getId().equals(a.getId()))) {
                    recommendations.add(a);
                }
            }
        }

        return recommendations.stream().limit(MAX_RECOMMENDATIONS).collect(Collectors.toList());
    }
}
