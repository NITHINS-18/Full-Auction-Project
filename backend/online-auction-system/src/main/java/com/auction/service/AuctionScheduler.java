package com.auction.service;

import com.auction.entity.Auction;
import com.auction.entity.AuctionTransaction;
import com.auction.entity.Bid;
import com.auction.entity.Notification;
import com.auction.repository.BidRepository;
import com.auction.service.TransactionService;
import com.auction.service.NotificationService;
import com.auction.repository.AuctionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class AuctionScheduler {
    private static final Logger logger = LoggerFactory.getLogger(AuctionScheduler.class);

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private NotificationService notificationService;

    // Run every 30 seconds to automatically close past auctions
    @Scheduled(fixedRate = 30000)
    @Transactional
    public void expireAuctions() {
        LocalDateTime now = LocalDateTime.now();
        List<Auction> auctions = auctionRepository.findAll();
        
        int expiredCount = 0;
        for (Auction auction : auctions) {
            if ("APPROVED".equals(auction.getStatus()) && now.isAfter(auction.getEndTime())) {
                auction.setStatus("EXPIRED");
                auctionRepository.save(auction);
                // Determine winning bid
                List<Bid> bids = bidRepository.findByAuctionIdOrderByAmountDesc(auction.getId());
                if (!bids.isEmpty()) {
                    Bid winningBid = bids.get(0);
                    // Create transaction
                    AuctionTransaction transaction = transactionService.createTransaction(auction, winningBid);
                    // Notify winner
                    Notification notification = new Notification(
                            winningBid.getBidder(),
                            "Congratulations! You won the auction for " + auction.getTitle() + ".",
                            "/transaction/" + transaction.getId()
                    );
                    notificationService.createNotification(notification);
                }
                expiredCount++;
            }
        }
        
        if (expiredCount > 0) {
            logger.info("Scheduler: Closed {} expired auctions at {}", expiredCount, now);
        }
    }
}
