package com.auction.service;

import com.auction.entity.Auction;
import com.auction.entity.Bid;
import com.auction.entity.User;
import com.auction.repository.AuctionRepository;
import com.auction.repository.BidRepository;
import com.auction.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AuctionResultService {

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidRepository bidRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    /**
     * Runs every 5 minutes and finalizes auctions whose end time has passed and are still ACTIVE.
     * It determines the highest bid, marks the auction as SOLD, records the winnerId,
     * and sends an email notification to the winner.
     */
    @Scheduled(cron = "0 */5 * * * *")
    @Transactional
    public void finalizeExpiredAuctions() {
        List<Auction> pending = auctionRepository.findByStatusAndEndTimeBefore("ACTIVE", LocalDateTime.now());
        for (Auction auction : pending) {
            // Find the highest bid for this auction
            Optional<Bid> winningBid = bidRepository.findTopByAuctionIdOrderByAmountDesc(auction.getId());
            if (winningBid.isPresent()) {
                User winner = winningBid.get().getBidder();
                auction.setWinnerId(winner.getId());
                auction.setStatus("SOLD");
                auctionRepository.save(auction);

                // Send email notification
                String subject = "Congratulations! You won the auction: " + auction.getTitle();
                String body = "Dear " + winner.getUsername() + ",\n\n" +
                        "You are the highest bidder for the auction \"" + auction.getTitle() + "\". " +
                        "Please proceed to payment and delivery arrangements.\n\n" +
                        "Auction Details:\n" +
                        "- Title: " + auction.getTitle() + "\n" +
                        "- Winning Bid: $" + winningBid.get().getAmount() + "\n" +
                        "- End Time: " + auction.getEndTime() + "\n\n" +
                        "Thank you for using our platform.\n" +
                        "Best regards,\nAuction Team";
                notificationService.sendEmail(winner.getEmail(), subject, body);
                // Create in-app notification
                com.auction.entity.Notification notif = new com.auction.entity.Notification(winner, "You won the auction: " + auction.getTitle(), "/buyer/order/" + auction.getId());
                notificationService.createNotification(notif);
            } else {
                // No bids – simply mark as CLOSED
                auction.setStatus("CLOSED");
                auctionRepository.save(auction);
            }
        }
    }
}
