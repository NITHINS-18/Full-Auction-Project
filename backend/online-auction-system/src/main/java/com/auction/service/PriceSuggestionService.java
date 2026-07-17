package com.auction.service;

import com.auction.dto.PriceSuggestionResponse;
import com.auction.repository.AuctionRepository;
import com.auction.repository.BidRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PriceSuggestionService {

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidRepository bidRepository;

    /**
     * Simple price suggestion based on average final price of completed auctions in the same category.
     * If no historical data exists, returns null and a friendly message.
     */
    public PriceSuggestionResponse suggestStartingPrice(String category) {
        List<Double> finalPrices = bidRepository.findFinalPricesByCategory(category);
        if (finalPrices == null || finalPrices.isEmpty()) {
            return new PriceSuggestionResponse(null, "No historical data for category " + category + ", please set a custom price.");
        }
        double sum = finalPrices.stream().mapToDouble(Double::doubleValue).sum();
        double avg = Math.round((sum / finalPrices.size()) * 100.0) / 100.0;
        return new PriceSuggestionResponse(avg, "Suggested starting price based on " + finalPrices.size() + " completed auctions in " + category + ".");
    }
}
