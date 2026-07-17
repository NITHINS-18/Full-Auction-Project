package com.auction.service;

import com.auction.dto.AuctionRequest;
import com.auction.entity.Auction;
import com.auction.entity.User;
import com.auction.repository.AuctionRepository;
import com.auction.repository.AutoBidRepository;
import com.auction.repository.BidRepository;
import com.auction.repository.FraudFlagRepository;
import com.auction.repository.OrderRepository;
import com.auction.repository.PaymentRepository;
import com.auction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuctionService {

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private AutoBidRepository autoBidRepository;

    @Autowired
    private FraudFlagRepository fraudFlagRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public Auction createAuction(AuctionRequest request, User seller) {
        Auction auction = new Auction();
        auction.setTitle(request.getTitle());
        auction.setDescription(request.getDescription());
        auction.setStartingPrice(request.getStartingPrice());
        auction.setCurrentPrice(request.getStartingPrice()); // Initial bid is starting price
        auction.setEndTime(request.getEndTime());
        auction.setCategory(request.getCategory());
        auction.setImageUrl(request.getImageUrl());
        auction.setStatus("PENDING"); // Defaults to pending approval from Admin
        auction.setSeller(seller);

        // Optional: seller-set maximum bid cap
        if (request.getMaxBidLimit() != null && request.getMaxBidLimit() > 0) {
            if (request.getMaxBidLimit() <= request.getStartingPrice()) {
                throw new RuntimeException("Maximum bid limit must be greater than the starting price.");
            }
            auction.setMaxBidLimit(request.getMaxBidLimit());
        }

        return auctionRepository.save(auction);
    }

    public List<Auction> getAllAuctions() {
        return auctionRepository.findAll();
    }

    public List<Auction> getActiveAuctions() {
        return auctionRepository.findActiveAuctions(LocalDateTime.now());
    }

    public List<Auction> searchActiveAuctions(String category, String query) {
        String cleanCategory = (category != null && !category.trim().isEmpty() && !category.equals("All")) ? category.trim() : null;
        String cleanQuery = (query != null && !query.trim().isEmpty()) ? query.trim() : null;
        return auctionRepository.searchActiveAuctions(LocalDateTime.now(), cleanCategory, cleanQuery);
    }

    @Transactional
    public Auction getAuctionById(Long id) {
        Auction auction = auctionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Auction not found with id: " + id));
        // Feature 10: Increment view count on each fetch
        auction.setViewCount(auction.getViewCount() + 1);
        auctionRepository.save(auction);
        return auction;
    }

    /**
     * Feature 10: Increment watcher count for an auction.
     */
    @Transactional
    public Auction watchAuction(Long id) {
        Auction auction = auctionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Auction not found with id: " + id));
        auction.setWatcherCount(auction.getWatcherCount() + 1);
        return auctionRepository.save(auction);
    }

    public List<Auction> getAuctionsBySeller(Long sellerId) {
        return auctionRepository.findBySellerId(sellerId);
    }

    public Auction updateAuction(Long id, AuctionRequest request, User user) {
        Auction auction = getAuctionById(id);

        // Validate that user is the seller or is an admin
        if (!auction.getSeller().getId().equals(user.getId()) && !user.getRole().equals("ADMIN")) {
            throw new RuntimeException("Unauthorized to update this auction");
        }

        auction.setTitle(request.getTitle());
        auction.setDescription(request.getDescription());
        auction.setStartingPrice(request.getStartingPrice());

        // Only update current price if no bids have been placed yet
        if (auction.getCurrentPrice() == null || auction.getCurrentPrice().equals(auction.getStartingPrice())) {
            auction.setCurrentPrice(request.getStartingPrice());
        }

        auction.setEndTime(request.getEndTime());
        auction.setCategory(request.getCategory());
        auction.setImageUrl(request.getImageUrl());

        // Update maxBidLimit
        if (request.getMaxBidLimit() != null && request.getMaxBidLimit() > 0) {
            if (request.getMaxBidLimit() <= request.getStartingPrice()) {
                throw new RuntimeException("Maximum bid limit must be greater than the starting price.");
            }
            auction.setMaxBidLimit(request.getMaxBidLimit());
        } else {
            auction.setMaxBidLimit(null); // Allow clearing the limit
        }

        return auctionRepository.save(auction);
    }

    /**
     * Delete an auction. For admin, this is a force-delete that removes all bids first
     * to bypass the FK constraint. The reason is logged to the console (or can be emailed
     * to the seller in a future iteration).
     */
    @Transactional
    public void deleteAuction(Long id, User user, String reason) {
        Auction auction = auctionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Auction not found with id: " + id));

        // Validate that user is the seller or is an admin
        if (!auction.getSeller().getId().equals(user.getId()) && !user.getRole().equals("ADMIN")) {
            throw new RuntimeException("Unauthorized to delete this auction");
        }

        // If admin, log the reason
        if (user.getRole().equals("ADMIN")) {
            String loggedReason = (reason != null && !reason.trim().isEmpty()) ? reason.trim() : "No reason provided";
            System.out.println("=== ADMIN AUCTION DELETION ===");
            System.out.println("Admin: " + user.getUsername() + " (ID: " + user.getId() + ")");
            System.out.println("Auction: [" + auction.getId() + "] " + auction.getTitle());
            System.out.println("Seller: " + auction.getSeller().getUsername() + " (Email: " + auction.getSeller().getEmail() + ")");
            System.out.println("Reason: " + loggedReason);
            System.out.println("==============================");
        }

        // Always delete child records first (regardless of who is deleting)
        // Order matters: payments → orders → transactions → fraud_flags → auto_bids → bids → auction
        paymentRepository.deleteByAuctionId(id);
        orderRepository.deleteByAuctionId(id);
        transactionRepository.deleteByAuctionId(id);
        fraudFlagRepository.deleteByAuctionId(id);
        autoBidRepository.deleteByAuctionId(id);
        bidRepository.deleteByAuctionId(id);

        auctionRepository.delete(auction);
    }

    public Auction approveAuction(Long id) {
        Auction auction = getAuctionById(id);
        auction.setStatus("APPROVED");
        return auctionRepository.save(auction);
    }

    public Auction disableAuction(Long id) {
        Auction auction = getAuctionById(id);
        auction.setStatus("DISABLED");
        return auctionRepository.save(auction);
    }
}
