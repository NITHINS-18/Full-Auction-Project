package com.auction.controller;

import com.auction.dto.SystemStatsResponse;
import com.auction.repository.AuctionRepository;
import com.auction.repository.BidRepository;
import com.auction.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidRepository bidRepository;

    @GetMapping("/stats")
    public ResponseEntity<SystemStatsResponse> getSystemStats() {
        long users = userRepository.count();
        long auctions = auctionRepository.count();
        long bids = bidRepository.count();

        return ResponseEntity.ok(new SystemStatsResponse(users, auctions, bids));
    }
}
