package com.auction.service;

import com.auction.dto.AutoBidRequest;
import com.auction.entity.Auction;
import com.auction.entity.AutoBid;
import com.auction.entity.User;
import com.auction.repository.AuctionRepository;
import com.auction.repository.AutoBidRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Feature 1: Proxy/Auto-Bidding Service
 * Manages user proxy bid configurations and triggers auto-bids.
 */
@Service
public class AutoBidService {

    @Autowired
    private AutoBidRepository autoBidRepository;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidService bidService;

    /**
     * Create or update a proxy bid for the given user on the given auction.
     */
    @Transactional
    public AutoBid setAutoBid(AutoBidRequest request, User bidder) {
        Auction auction = auctionRepository.findById(request.getAuctionId())
                .orElseThrow(() -> new RuntimeException("Auction not found"));

        if (!"APPROVED".equals(auction.getStatus())) {
            throw new RuntimeException("Cannot set auto-bid on a non-active auction");
        }
        if (LocalDateTime.now().isAfter(auction.getEndTime())) {
            throw new RuntimeException("Auction has already ended");
        }
        if (auction.getSeller().getId().equals(bidder.getId())) {
            throw new RuntimeException("Sellers cannot place auto-bids on their own auctions");
        }

        double currentHighest = auction.getCurrentPrice() != null
                ? auction.getCurrentPrice() : auction.getStartingPrice();

        if (request.getMaxAmount() <= currentHighest) {
            throw new RuntimeException(
                "Auto-bid maximum must be greater than current price of ₹" + currentHighest);
        }

        Optional<AutoBid> existing = autoBidRepository
                .findByAuctionIdAndBidderId(auction.getId(), bidder.getId());

        AutoBid autoBid;
        if (existing.isPresent()) {
            // Update existing (whether active or not)
            autoBid = existing.get();
            autoBid.setMaxAmount(request.getMaxAmount());
            autoBid.setActive(true);
        } else {
            // Create new
            autoBid = new AutoBid(auction, bidder, request.getMaxAmount());
        }
        AutoBid saved = autoBidRepository.save(autoBid);
        
        // Trigger smart proxy bidding calculations immediately
        bidService.processProxyBidding(auction.getId());
        
        return saved;
    }

    /**
     * Cancel the user's proxy bid on a specific auction.
     */
    @Transactional
    public void cancelAutoBid(Long auctionId, User bidder) {
        autoBidRepository.findByAuctionIdAndBidderIdAndActiveTrue(auctionId, bidder.getId())
                .ifPresent(autoBid -> {
                    autoBid.setActive(false);
                    autoBidRepository.save(autoBid);
                });
    }

    /**
     * Get the current proxy bid config for a user on an auction.
     */
    public Optional<AutoBid> getAutoBid(Long auctionId, Long bidderId) {
        return autoBidRepository.findByAuctionIdAndBidderIdAndActiveTrue(auctionId, bidderId);
    }
}
