package com.auction.service;

import com.auction.dto.BidPredictionResponse;
import com.auction.entity.Auction;
import com.auction.repository.AuctionRepository;
import com.auction.repository.BidRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * Feature 2: Bid Prediction / Suggested Bid Service
 * Uses historical final sale prices for similar items to suggest competitive bids.
 */
@Service
public class BidPredictionService {

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidRepository bidRepository;

    /**
     * Compute a suggested bid range for the given auction based on
     * historical final prices of completed auctions in the same category.
     */
    public BidPredictionResponse getSuggestedBid(Long auctionId) {
        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() -> new RuntimeException("Auction not found"));

        String category = auction.getCategory();
        double currentPrice = auction.getCurrentPrice() != null
                ? auction.getCurrentPrice() : auction.getStartingPrice();

        // Fetch historical final prices from same category
        List<Double> finalPrices = bidRepository.findFinalPricesByCategory(category);

        if (finalPrices == null || finalPrices.isEmpty()) {
            // No historical data — suggest a 10% increment above current
            double suggested = Math.round(currentPrice * 1.10 * 100.0) / 100.0;
            return new BidPredictionResponse(
                currentPrice + 1,
                suggested,
                suggested,
                0,
                category,
                "No historical data for " + category + ". Suggesting 10% above current price."
            );
        }

        // Statistical analysis
        Collections.sort(finalPrices);
        double median = computeMedian(finalPrices);
        double q1 = computeMedian(finalPrices.subList(0, finalPrices.size() / 2));
        double q3 = computeMedian(finalPrices.subList((finalPrices.size() + 1) / 2, finalPrices.size()));
        double iqr = q3 - q1;

        // Suggested min: just above current price, at least Q1-based
        double suggestedMin = Math.max(currentPrice + 1, Math.round(q1 * 100.0) / 100.0);
        // Suggested max: conservative Q3 ceiling
        double suggestedMax = Math.round((q3 + 0.5 * iqr) * 100.0) / 100.0;

        // Clamp to be above current price
        suggestedMin = Math.max(suggestedMin, currentPrice + 1);
        suggestedMax = Math.max(suggestedMax, suggestedMin + 1);

        String confidence = finalPrices.size() >= 10 ? "High" : finalPrices.size() >= 5 ? "Medium" : "Low";

        return new BidPredictionResponse(
            Math.round(suggestedMin * 100.0) / 100.0,
            Math.round(suggestedMax * 100.0) / 100.0,
            Math.round(median * 100.0) / 100.0,
            finalPrices.size(),
            category,
            confidence + " confidence based on " + finalPrices.size() + " completed " + category + " auctions."
        );
    }

    /**
     * Feature 6: Suggest reserve/starting price to sellers based on comparable listings.
     */
    public BidPredictionResponse getReservePriceSuggestion(String category) {
        List<Double> finalPrices = bidRepository.findFinalPricesByCategory(category);

        if (finalPrices == null || finalPrices.isEmpty()) {
            return new BidPredictionResponse(
                null, null, null, 0, category,
                "No completed auctions found in " + category + " to compute a reserve price suggestion."
            );
        }

        Collections.sort(finalPrices);
        double median = computeMedian(finalPrices);
        // Suggest reserve at 60% of median (conservative — not too high to deter bidders)
        double suggestedReserve = Math.round(median * 0.60 * 100.0) / 100.0;
        double suggestedStart = Math.round(median * 0.40 * 100.0) / 100.0;

        return new BidPredictionResponse(
            suggestedStart,
            suggestedReserve,
            Math.round(median * 100.0) / 100.0,
            finalPrices.size(),
            category,
            "Based on " + finalPrices.size() + " completed " + category +
            " auctions with median price ₹" + Math.round(median)
        );
    }

    private double computeMedian(List<Double> sorted) {
        if (sorted.isEmpty()) return 0;
        int size = sorted.size();
        if (size % 2 == 0) {
            return (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0;
        } else {
            return sorted.get(size / 2);
        }
    }
}
