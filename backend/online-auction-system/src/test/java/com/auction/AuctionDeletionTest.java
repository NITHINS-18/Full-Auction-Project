package com.auction;

import com.auction.entity.Auction;
import com.auction.entity.AutoBid;
import com.auction.entity.User;
import com.auction.repository.AuctionRepository;
import com.auction.repository.AutoBidRepository;
import com.auction.repository.UserRepository;
import com.auction.service.AuctionService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(classes = com.auction.online_auction_system.OnlineAuctionSystemApplication.class)
public class AuctionDeletionTest {

    @Autowired
    private AuctionService auctionService;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private AutoBidRepository autoBidRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @Transactional
    public void testCascadeDeleteAutoBids() {
        // create a seller
        User seller = new User();
        seller.setUsername("adminUser");
        seller.setPassword("pass");
        seller.setEmail("admin@example.com");
        seller.setRole("ADMIN");
        seller = userRepository.save(seller);

        // create an auction
        Auction auction = new Auction();
        auction.setTitle("Test Auction");
        auction.setDescription("Desc");
        auction.setStartingPrice(100.0);
        auction.setCurrentPrice(100.0);
        auction.setEndTime(java.time.LocalDateTime.now().plusDays(1));
        auction.setCategory("Electronics");
        auction.setImageUrl("http://example.com/img.jpg");
        auction.setStatus("APPROVED");
        auction.setSeller(seller);
        auction = auctionRepository.save(auction);

        // create a bidder
        User bidder = new User();
        bidder.setUsername("bidder");
        bidder.setPassword("pass");
        bidder.setEmail("bidder@example.com");
        bidder.setRole("USER");
        bidder = userRepository.save(bidder);

        // create an AutoBid for this auction
        AutoBid autoBid = new AutoBid();
        autoBid.setAuction(auction);
        autoBid.setBidder(bidder);
        autoBid.setMaxAmount(200.0);
        autoBidRepository.save(autoBid);

        // verify AutoBid exists
        Assertions.assertEquals(1, autoBidRepository.count());

        // delete auction as admin
        auctionService.deleteAuction(auction.getId(), seller, "test delete");
        auctionRepository.flush();

        // after deletion, AutoBid should also be removed
        Assertions.assertEquals(0, autoBidRepository.count());
        Assertions.assertFalse(auctionRepository.findById(auction.getId()).isPresent());
    }
}
