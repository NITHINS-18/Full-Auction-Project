package com.auction.service;

import com.auction.entity.Auction;
import com.auction.entity.Bid;
import com.auction.entity.FraudFlag;
import com.auction.entity.User;
import com.auction.repository.BidRepository;
import com.auction.repository.FraudFlagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Feature 5: Fraud / Anomaly Detection Service
 * Analyzes each bid for suspicious patterns and flags them for admin review.
 *
 * Patterns detected:
 * - RAPID_BIDDING: Same user bids > 3 times on same auction within 5 minutes
 * - LARGE_JUMP: Single bid increases price by > 5x the typical increment
 * - SHILL_BIDDING: Very few unique bidders driving up price (admin check)
 */
@Service
public class FraudDetectionService {

    private static final int RAPID_BID_THRESHOLD = 3;           // 3 bids
    private static final int RAPID_BID_WINDOW_MINUTES = 5;       // within 5 minutes
    private static final double LARGE_JUMP_MULTIPLIER = 5.0;     // 5x the minimum increment

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private FraudFlagRepository fraudFlagRepository;

    /**
     * Analyze a newly placed bid for suspicious patterns.
     * Called after every successful bid placement.
     */
    public void analyzeNewBid(Bid newBid) {
        Auction auction = newBid.getAuction();
        User bidder = newBid.getBidder();

        checkRapidBidding(newBid, auction, bidder);
        checkLargeJump(newBid, auction, bidder);
        checkShillBidding(newBid, auction, bidder);
    }

    /**
     * Check if the user has bid too many times in rapid succession on this auction.
     */
    private void checkRapidBidding(Bid newBid, Auction auction, User bidder) {
        List<Bid> recentBids = bidRepository.findByBidderIdAndAuctionIdOrderByBidTimeDesc(
            bidder.getId(), auction.getId()
        );

        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(RAPID_BID_WINDOW_MINUTES);
        long recentCount = recentBids.stream()
                .filter(b -> b.getBidTime().isAfter(windowStart))
                .count();

        if (recentCount >= RAPID_BID_THRESHOLD) {
            boolean alreadyFlagged = fraudFlagRepository
                .existsByAuctionIdAndSuspectUserIdAndFlagTypeAndResolvedFalse(
                    auction.getId(), bidder.getId(), "RAPID_BIDDING");

            if (!alreadyFlagged) {
                FraudFlag flag = new FraudFlag(
                    auction, bidder,
                    "User \"" + bidder.getUsername() + "\" placed " + recentCount +
                    " bids on auction #" + auction.getId() + " (\"" + auction.getTitle() +
                    "\") within " + RAPID_BID_WINDOW_MINUTES + " minutes. " +
                    "Latest bid: ₹" + newBid.getAmount(),
                    "RAPID_BIDDING"
                );
                fraudFlagRepository.save(flag);
                System.out.println("[FRAUD] RAPID_BIDDING flag created for user: " + bidder.getUsername());
            }
        }
    }

    /**
     * Check if a bid jumps the price by an unusually large amount.
     */
    private void checkLargeJump(Bid newBid, Auction auction, User bidder) {
        // Typical increment is ₹1 or 1% of starting price, whichever is higher
        double typicalIncrement = Math.max(1.0, auction.getStartingPrice() * 0.01);
        double previousPrice = auction.getStartingPrice(); // before this bid

        List<Bid> allBids = bidRepository.findByAuctionIdOrderByAmountDesc(auction.getId());
        if (allBids.size() > 1) {
            // Second highest bid is the previous price
            previousPrice = allBids.get(1).getAmount();
        }

        double jump = newBid.getAmount() - previousPrice;
        if (jump > typicalIncrement * LARGE_JUMP_MULTIPLIER && jump > 500) {
            boolean alreadyFlagged = fraudFlagRepository
                .existsByAuctionIdAndSuspectUserIdAndFlagTypeAndResolvedFalse(
                    auction.getId(), bidder.getId(), "LARGE_JUMP");

            if (!alreadyFlagged) {
                FraudFlag flag = new FraudFlag(
                    auction, bidder,
                    "User \"" + bidder.getUsername() + "\" placed an unusually large bid jump of ₹" +
                    String.format("%.2f", jump) + " (from ₹" + String.format("%.2f", previousPrice) +
                    " to ₹" + String.format("%.2f", newBid.getAmount()) + ") on auction \"" +
                    auction.getTitle() + "\". Typical increment: ₹" + String.format("%.2f", typicalIncrement),
                    "LARGE_JUMP"
                );
                fraudFlagRepository.save(flag);
                System.out.println("[FRAUD] LARGE_JUMP flag created for user: " + bidder.getUsername());
            }
        }
    }

    /**
     * Detect potential shill bidding: very few distinct bidders on an auction and a large price jump.
     * If distinct bidders < 3 and the latest bid is a LARGE_JUMP, flag as SHILL_BIDDING.
     */
    private void checkShillBidding(Bid newBid, Auction auction, User bidder) {
        long distinctBidders = bidRepository.countDistinctBiddersByAuctionId(auction.getId());
        if (distinctBidders < 3) {
            // Reuse the LARGE_JUMP detection logic to see if this bid already flagged as large jump
            // We'll simply check the amount difference again
            double typicalIncrement = Math.max(1.0, auction.getStartingPrice() * 0.01);
            double previousPrice = auction.getStartingPrice();
            List<Bid> allBids = bidRepository.findByAuctionIdOrderByAmountDesc(auction.getId());
            if (allBids.size() > 1) {
                previousPrice = allBids.get(1).getAmount();
            }
            double jump = newBid.getAmount() - previousPrice;
            if (jump > typicalIncrement * LARGE_JUMP_MULTIPLIER && jump > 500) {
                boolean alreadyFlagged = fraudFlagRepository
                        .existsByAuctionIdAndSuspectUserIdAndFlagTypeAndResolvedFalse(
                                auction.getId(), bidder.getId(), "SHILL_BIDDING");
                if (!alreadyFlagged) {
                    FraudFlag flag = new FraudFlag(
                            auction, bidder,
                            "Potential shill bidding detected: only " + distinctBidders + " distinct bidders on auction #" + auction.getId()
                                    + " with a large price jump of ₹" + jump,
                            "SHILL_BIDDING"
                    );
                    fraudFlagRepository.save(flag);
                    System.out.println("[FRAUD] SHILL_BIDDING flag created for auction: " + auction.getId());
                }
            }
        }
    }



    /**
     * Get all fraud flags (for admin).
     */
    public List<FraudFlag> getAllFlags() {
        return fraudFlagRepository.findAllByOrderByFlaggedAtDesc();
    }

    /**
     * Get only unresolved fraud flags.
     */
    public List<FraudFlag> getUnresolvedFlags() {
        return fraudFlagRepository.findByResolvedFalseOrderByFlaggedAtDesc();
    }

    /**
     * Resolve a fraud flag (mark as reviewed by admin).
     */
    public FraudFlag resolveFlag(Long flagId, String adminUsername) {
        FraudFlag flag = fraudFlagRepository.findById(flagId)
                .orElseThrow(() -> new RuntimeException("Fraud flag not found: " + flagId));
        flag.setResolved(true);
        flag.setResolvedAt(LocalDateTime.now());
        flag.setResolvedBy(adminUsername);
        return fraudFlagRepository.save(flag);
    }

    /**
     * Count of unresolved flags (for admin dashboard badge).
     */
    public long countUnresolved() {
        return fraudFlagRepository.countByResolvedFalse();
    }
}
