package com.auction.service;

import com.auction.dto.BidRequest;
import com.auction.dto.BidUpdateMessage;
import com.auction.entity.Auction;
import com.auction.entity.AutoBid;
import com.auction.entity.Bid;
import com.auction.entity.User;
import com.auction.repository.AuctionRepository;
import com.auction.repository.AutoBidRepository;
import com.auction.repository.BidRepository;
import com.auction.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BidService {

    private static final int SNIPE_WINDOW_MINUTES = 3;
    private static final int SNIPE_EXTENSION_MINUTES = 3;

    /** Minimum auto-bid increment as a fraction of the starting price. */
    private static final double MIN_BID_INCREMENT_PERCENT = 0.02; // 2%
    /** Absolute floor for the minimum increment regardless of price. */
    private static final double MIN_BID_INCREMENT_FLOOR = 10.0;   // ₹10

    /**
     * Calculates the minimum increment for a proxy/auto-bid step.
     * Returns the greater of (startingPrice × 2%) and ₹10.
     */
    private double getMinIncrement(Auction auction) {
        return Math.max(MIN_BID_INCREMENT_FLOOR, auction.getStartingPrice() * MIN_BID_INCREMENT_PERCENT);
    }

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private AutoBidRepository autoBidRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FraudDetectionService fraudDetectionService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Place a manual bid on behalf of a user.
     * Triggers: anti-sniping, budget check, auto-bid cascade, fraud analysis, WebSocket broadcast.
     */
    @Transactional
    public Bid placeBid(BidRequest request, User bidder) {
        Auction auction = auctionRepository.findById(request.getAuctionId())
                .orElseThrow(() -> new RuntimeException("Auction not found with id: " + request.getAuctionId()));

        // ── Validation ──────────────────────────────────────────────────────────

        if (!"APPROVED".equals(auction.getStatus())) {
            throw new RuntimeException("This auction is not open for bidding");
        }
        if (LocalDateTime.now().isAfter(auction.getEndTime())) {
            throw new RuntimeException("Bidding has closed for this auction");
        }
        if (auction.getSeller().getId().equals(bidder.getId())) {
            throw new RuntimeException("You cannot bid on your own auction");
        }

        Double currentHighest = auction.getCurrentPrice() != null
                ? auction.getCurrentPrice() : auction.getStartingPrice();

        if (request.getAmount() <= currentHighest) {
            throw new RuntimeException(
                "Bid amount must be strictly greater than current price of ₹" + currentHighest);
        }
        if (auction.getMaxBidLimit() != null && request.getAmount() > auction.getMaxBidLimit()) {
            throw new RuntimeException(
                "Your bid of ₹" + request.getAmount() + " exceeds the maximum bid limit of ₹" +
                auction.getMaxBidLimit() + " set by the seller.");
        }

        // ── Feature 8: Budget Cap Check ─────────────────────────────────────────
        if (bidder.getBudgetCap() != null && bidder.getBudgetCap() > 0) {
            double projected = bidder.getTotalSpent() + request.getAmount();
            if (projected > bidder.getBudgetCap()) {
                throw new RuntimeException(
                    "This bid of ₹" + request.getAmount() + " would exceed your spending budget cap of ₹" +
                    bidder.getBudgetCap() + ". You have ₹" +
                    String.format("%.2f", bidder.getBudgetCap() - bidder.getTotalSpent()) +
                    " remaining.");
            }
        }

        // ── Create and Save Manual Bid ──────────────────────────────────────────
        Bid bid = new Bid();
        bid.setAmount(request.getAmount());
        bid.setBidTime(LocalDateTime.now());
        bid.setAuction(auction);
        bid.setBidder(bidder);
        bid.setIsAutoBid(false);

        // Update auction's current price
        auction.setCurrentPrice(request.getAmount());

        // ── Feature 3: Anti-Sniping Protection ──────────────────────────────────
        boolean snipeExtended = false;
        long minutesLeft = java.time.Duration.between(LocalDateTime.now(), auction.getEndTime()).toMinutes();
        if (minutesLeft >= 0 && minutesLeft <= SNIPE_WINDOW_MINUTES) {
            auction.setEndTime(auction.getEndTime().plusMinutes(SNIPE_EXTENSION_MINUTES));
            auction.setAntiSnipeExtended(true);
            snipeExtended = true;
            System.out.println("[ANTI-SNIPE] Auction #" + auction.getId() +
                " extended by " + SNIPE_EXTENSION_MINUTES + " minutes due to last-second bid.");
        }

        // Auto-close if max bid limit hit
        if (auction.getMaxBidLimit() != null && request.getAmount().equals(auction.getMaxBidLimit())) {
            auction.setStatus("EXPIRED");
        }

        auctionRepository.save(auction);
        Bid savedBid = bidRepository.save(bid);

        // ── Feature 5: Fraud Detection ──────────────────────────────────────────
        try {
            fraudDetectionService.analyzeNewBid(savedBid);
        } catch (Exception e) {
            System.err.println("[FRAUD] Analysis error (non-critical): " + e.getMessage());
        }

        // ── Feature 4: WebSocket Broadcast (for the manual bid) ─────────────────
        broadcastBidUpdate(auction, bidder.getUsername(), "BID_PLACED", snipeExtended);

        // ── Feature 1: Trigger Smart Proxy Bidding Calculations ───────────────
        processProxyBidding(auction.getId());

        return savedBid;
    }

    /**
     * Feature 1: Deterministic Proxy/Auto-Bidding Engine
     * Evaluates active proxy limits mathematically in a single step to avoid database row spam.
     */
    @Transactional
    public void processProxyBidding(Long auctionId) {
        Auction auction = auctionRepository.findById(auctionId).orElse(null);
        if (auction == null || !"APPROVED".equals(auction.getStatus())) return;
        if (LocalDateTime.now().isAfter(auction.getEndTime())) return;

        // ── Step 1: Deactivate any auto-bid whose cap has been surpassed ─────────
        // This ensures a manual bidder who bids above the auto-bid max wins cleanly.
        double currentAuctionPrice = auction.getCurrentPrice() != null
                ? auction.getCurrentPrice() : auction.getStartingPrice();

        List<AutoBid> allActive = autoBidRepository.findByAuctionIdAndActiveTrueOrderByMaxAmountDesc(auctionId);
        for (AutoBid ab : allActive) {
            if (ab.getMaxAmount() <= currentAuctionPrice) {
                ab.setActive(false);
                autoBidRepository.save(ab);
                System.out.println("[AUTO-BID] Deactivated auto-bid for " + ab.getBidder().getUsername()
                    + " — their cap of ₹" + ab.getMaxAmount()
                    + " has been exceeded by current price ₹" + currentAuctionPrice);
            }
        }

        // ── Step 2: Evaluate remaining active auto-bids ──────────────────────────
        List<Bid> bids = bidRepository.findByAuctionIdOrderByAmountDesc(auctionId);
        double minIncrement = getMinIncrement(auction);

        if (bids.isEmpty()) {
            // No bids have been placed yet — purely auto-bid vs auto-bid.
            List<AutoBid> autoBids = autoBidRepository.findByAuctionIdAndActiveTrueOrderByMaxAmountDesc(auctionId);
            if (autoBids.isEmpty()) return;

            AutoBid highestAuto = autoBids.get(0);

            if (autoBids.size() > 1) {
                AutoBid secondAuto = autoBids.get(1);
                // Winner bids just one increment above the runner-up
                double finalPrice = Math.min(highestAuto.getMaxAmount(), secondAuto.getMaxAmount() + minIncrement);
                placeAutoBidInDb(auction, highestAuto.getBidder(), finalPrice);

                // Deactivate the defeated auto-bids
                for (int i = 1; i < autoBids.size(); i++) {
                    autoBids.get(i).setActive(false);
                    autoBidRepository.save(autoBids.get(i));
                }
            } else {
                // Only one auto-bid: place at starting price
                placeAutoBidInDb(auction, highestAuto.getBidder(), auction.getStartingPrice());
            }
            return;
        }

        Bid highestBid = bids.get(0);
        User currentLeader = highestBid.getBidder();
        double currentPrice = highestBid.getAmount();

        // Get active auto-bids by COMPETITORS (non-leaders)
        List<AutoBid> otherAutoBids = autoBidRepository.findByAuctionIdAndActiveTrueOrderByMaxAmountDesc(auctionId)
                .stream()
                .filter(ab -> !ab.getBidder().getId().equals(currentLeader.getId()))
                .collect(Collectors.toList());

        if (otherAutoBids.isEmpty()) {
            return; // No competitor auto-bids active
        }

        // Check if the current leader also has an active auto-bid config
        AutoBid leaderAutoBid = autoBidRepository.findByAuctionIdAndBidderIdAndActiveTrue(auctionId, currentLeader.getId())
                .orElse(null);

        AutoBid competitorAutoBid = otherAutoBids.get(0); // Highest competitor auto-bid

        if (leaderAutoBid != null) {
            // Bidding war between current leader's proxy and competitor's proxy
            if (leaderAutoBid.getMaxAmount() >= competitorAutoBid.getMaxAmount()) {
                // Leader wins/retains lead
                if (leaderAutoBid.getMaxAmount().equals(competitorAutoBid.getMaxAmount())) {
                    // Tie-breaker: earlier creation wins
                    if (leaderAutoBid.getCreatedAt().isBefore(competitorAutoBid.getCreatedAt())) {
                        double finalPrice = leaderAutoBid.getMaxAmount();
                        if (finalPrice > currentPrice) {
                            placeAutoBidInDb(auction, currentLeader, finalPrice);
                        }
                        competitorAutoBid.setActive(false);
                        autoBidRepository.save(competitorAutoBid);
                    } else {
                        double finalPrice = competitorAutoBid.getMaxAmount();
                        placeAutoBidInDb(auction, competitorAutoBid.getBidder(), finalPrice);
                        leaderAutoBid.setActive(false);
                        autoBidRepository.save(leaderAutoBid);
                    }
                } else {
                    // Leader has strictly higher limit — step just one increment above competitor
                    double finalPrice = Math.min(leaderAutoBid.getMaxAmount(),
                            competitorAutoBid.getMaxAmount() + minIncrement);
                    if (finalPrice > currentPrice) {
                        placeAutoBidInDb(auction, currentLeader, finalPrice);
                    }
                    competitorAutoBid.setActive(false);
                    autoBidRepository.save(competitorAutoBid);
                }
            } else {
                // Competitor's auto-bid cap is higher — competitor wins the proxy war
                double finalPrice = Math.min(competitorAutoBid.getMaxAmount(),
                        leaderAutoBid.getMaxAmount() + minIncrement);
                placeAutoBidInDb(auction, competitorAutoBid.getBidder(), finalPrice);
                leaderAutoBid.setActive(false);
                autoBidRepository.save(leaderAutoBid);
            }

            // Deactivate all lower competitor auto-bids
            for (int i = 1; i < otherAutoBids.size(); i++) {
                otherAutoBids.get(i).setActive(false);
                autoBidRepository.save(otherAutoBids.get(i));
            }
        } else {
            // ── Manual bid vs competitor auto-bid ───────────────────────────────
            if (competitorAutoBid.getMaxAmount() > currentPrice) {
                // Auto-bid can still respond — step one increment above the manual bid
                double finalPrice = Math.min(competitorAutoBid.getMaxAmount(),
                        currentPrice + minIncrement);
                placeAutoBidInDb(auction, competitorAutoBid.getBidder(), finalPrice);
            } else {
                // Manual bid has exceeded the auto-bid cap — auto-bid loses, deactivate it
                competitorAutoBid.setActive(false);
                autoBidRepository.save(competitorAutoBid);
                System.out.println("[AUTO-BID] " + competitorAutoBid.getBidder().getUsername()
                    + "'s auto-bid (max ₹" + competitorAutoBid.getMaxAmount()
                    + ") deactivated — manual bid of ₹" + currentPrice + " exceeds the cap. Manual bidder WINS!");
            }

            // Deactivate any remaining competitor auto-bids that cannot outbid the current price
            for (int i = 1; i < otherAutoBids.size(); i++) {
                if (otherAutoBids.get(i).getMaxAmount() <= currentPrice) {
                    otherAutoBids.get(i).setActive(false);
                    autoBidRepository.save(otherAutoBids.get(i));
                }
            }
        }
    }

    private void placeAutoBidInDb(Auction auction, User bidder, double amount) {
        if (auction.getMaxBidLimit() != null && amount > auction.getMaxBidLimit()) {
            amount = auction.getMaxBidLimit();
        }

        Bid bid = new Bid();
        bid.setAmount(amount);
        bid.setBidTime(LocalDateTime.now());
        bid.setAuction(auction);
        bid.setBidder(bidder);
        bid.setIsAutoBid(true);

        auction.setCurrentPrice(amount);

        // Anti-sniping checks
        boolean snipeExtended = false;
        long minutesLeft = java.time.Duration.between(LocalDateTime.now(), auction.getEndTime()).toMinutes();
        if (minutesLeft >= 0 && minutesLeft <= SNIPE_WINDOW_MINUTES) {
            auction.setEndTime(auction.getEndTime().plusMinutes(SNIPE_EXTENSION_MINUTES));
            auction.setAntiSnipeExtended(true);
            snipeExtended = true;
        }

        if (auction.getMaxBidLimit() != null && amount == auction.getMaxBidLimit()) {
            auction.setStatus("EXPIRED");
        }

        auctionRepository.save(auction);
        bidRepository.save(bid);

        broadcastBidUpdate(auction, bidder.getUsername(), "AUTO_BID_PLACED", snipeExtended);
    }

    private void broadcastBidUpdate(Auction auction, String bidderUsername, String eventType,
                                    boolean snipeExtended) {
        try {
            int totalBids = bidRepository.findByAuctionIdOrderByAmountDesc(auction.getId()).size();

            BidUpdateMessage message = new BidUpdateMessage(
                auction.getId(),
                auction.getCurrentPrice(),
                auction.getStartingPrice(),
                bidderUsername,
                totalBids,
                auction.getEndTime().toString(),
                snipeExtended,
                eventType
            );

            messagingTemplate.convertAndSend("/topic/auction/" + auction.getId(), message);
        } catch (Exception e) {
            System.err.println("[WEBSOCKET] Broadcast error: " + e.getMessage());
        }
    }

    public List<Bid> getBidsByAuction(Long auctionId) {
        return bidRepository.findByAuctionIdOrderByAmountDesc(auctionId);
    }

    public List<Bid> getBidsByBidder(Long bidderId) {
        return bidRepository.findByBidderIdOrderByBidTimeDesc(bidderId);
    }
}
