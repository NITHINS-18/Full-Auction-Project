package com.auction.service;

import com.auction.dto.BidRequest;
import com.auction.entity.Auction;
import com.auction.entity.Bid;
import com.auction.entity.User;
import com.auction.repository.AuctionRepository;
import com.auction.repository.BidRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BidService {

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private AuctionRepository auctionRepository;

    @Transactional
    public Bid placeBid(BidRequest request, User bidder) {
        Auction auction = auctionRepository.findById(request.getAuctionId())
                .orElseThrow(() -> new RuntimeException("Auction not found with id: " + request.getAuctionId()));

        // Check if auction is approved
        if (!"APPROVED".equals(auction.getStatus())) {
            throw new RuntimeException("This auction is not open for bidding");
        }

        // Check if auction is expired
        if (LocalDateTime.now().isAfter(auction.getEndTime())) {
            throw new RuntimeException("Bidding has closed for this auction");
        }

        // Check if bidder is the seller
        if (auction.getSeller().getId().equals(bidder.getId())) {
            throw new RuntimeException("You cannot bid on your own auction");
        }

        // Check if bid amount is higher than current bid (or starting price)
        Double currentHighest = auction.getCurrentPrice() != null ? auction.getCurrentPrice() : auction.getStartingPrice();
        if (request.getAmount() <= currentHighest) {
            throw new RuntimeException("Bid amount must be strictly greater than current price of ₹" + currentHighest);
        }

        // Create and save bid
        Bid bid = new Bid();
        bid.setAmount(request.getAmount());
        bid.setBidTime(LocalDateTime.now());
        bid.setAuction(auction);
        bid.setBidder(bidder);

        // Update auction's current price
        auction.setCurrentPrice(request.getAmount());
        auctionRepository.save(auction);

        return bidRepository.save(bid);
    }

    public List<Bid> getBidsByAuction(Long auctionId) {
        return bidRepository.findByAuctionIdOrderByAmountDesc(auctionId);
    }

    public List<Bid> getBidsByBidder(Long bidderId) {
        return bidRepository.findByBidderIdOrderByBidTimeDesc(bidderId);
    }
}
