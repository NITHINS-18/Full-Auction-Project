package com.auction.service;

import com.auction.dto.AuctionRequest;
import com.auction.entity.Auction;
import com.auction.entity.User;
import com.auction.repository.AuctionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuctionService {

    @Autowired
    private AuctionRepository auctionRepository;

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

    public Auction getAuctionById(Long id) {
        return auctionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Auction not found with id: " + id));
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

        return auctionRepository.save(auction);
    }

    public void deleteAuction(Long id, User user) {
        Auction auction = getAuctionById(id);

        // Validate that user is the seller or is an admin
        if (!auction.getSeller().getId().equals(user.getId()) && !user.getRole().equals("ADMIN")) {
            throw new RuntimeException("Unauthorized to delete this auction");
        }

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
