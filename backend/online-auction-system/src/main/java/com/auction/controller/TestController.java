package com.auction.controller;

import com.auction.entity.*;
import com.auction.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "http://localhost:3000")
public class TestController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/seed")
    public ResponseEntity<?> seedTestData() {
        // 1. Create seller testseller
        User seller = userRepository.findByUsername("testseller").orElseGet(() -> {
            User u = new User();
            u.setUsername("testseller");
            u.setName("Test Seller");
            u.setEmail("seller@test.com");
            u.setPassword(passwordEncoder.encode("password"));
            u.setRole("SELLER");
            u.setEnabled(true);
            return userRepository.save(u);
        });

        // 2. Create buyer testbuyer
        User buyer = userRepository.findByUsername("testbuyer").orElseGet(() -> {
            User u = new User();
            u.setUsername("testbuyer");
            u.setName("Test Buyer");
            u.setEmail("buyer@test.com");
            u.setPassword(passwordEncoder.encode("password"));
            u.setRole("BUYER");
            u.setEnabled(true);
            return userRepository.save(u);
        });

        // 3. Create an active auction
        Auction activeAuction = new Auction();
        activeAuction.setTitle("Active Smartwatch");
        activeAuction.setDescription("A high-tech smartwatch in perfect condition.");
        activeAuction.setStartingPrice(1500.0);
        activeAuction.setCurrentPrice(1500.0);
        activeAuction.setEndTime(LocalDateTime.now().plusDays(2));
        activeAuction.setCategory("Electronics");
        activeAuction.setStatus("APPROVED");
        activeAuction.setSeller(seller);
        activeAuction.setImageUrl("https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=600");
        auctionRepository.save(activeAuction);

        // 4. Create an expired auction where buyer is winner
        Auction expiredAuction = new Auction();
        expiredAuction.setTitle("Vintage Leather Jacket");
        expiredAuction.setDescription("Beautiful vintage leather jacket from the 80s.");
        expiredAuction.setStartingPrice(2500.0);
        expiredAuction.setCurrentPrice(3500.0);
        expiredAuction.setEndTime(LocalDateTime.now().minusMinutes(5));
        expiredAuction.setCategory("Fashion");
        expiredAuction.setStatus("EXPIRED");
        expiredAuction.setPaymentStatus("UNPAID");
        expiredAuction.setSeller(seller);
        expiredAuction.setWinnerId(buyer.getId());
        expiredAuction.setImageUrl("https://images.unsplash.com/photo-1483985988355-763728e1935b?w=600");
        expiredAuction = auctionRepository.save(expiredAuction);

        // 5. Create winning bid
        Bid winningBid = new Bid();
        winningBid.setAmount(3500.0);
        winningBid.setBidTime(LocalDateTime.now().minusMinutes(10));
        winningBid.setAuction(expiredAuction);
        winningBid.setBidder(buyer);
        winningBid.setIsAutoBid(false);
        bidRepository.save(winningBid);

        return ResponseEntity.ok("Successfully seeded active and expired test data! Log in as 'testbuyer' with password 'password' to test payment.");
    }
}
