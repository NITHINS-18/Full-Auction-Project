package com.auction.service;

import com.auction.entity.Auction;
import com.auction.entity.AuctionTransaction;
import com.auction.entity.Bid;
import com.auction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    /**
     * Create a new transaction record when an auction expires and a winning bid is identified.
     * The transaction starts in the PENDING_DETAILS state, awaiting buyer shipping information.
     */
    @Transactional
    public AuctionTransaction createTransaction(Auction auction, Bid winningBid) {
        AuctionTransaction transaction = new AuctionTransaction(
                auction,
                winningBid.getBidder(),
                auction.getSeller(),
                winningBid.getAmount()
        );
        // Status is set to PENDING_DETAILS in the constructor
        return transactionRepository.save(transaction);
    }

    // Additional service methods (e.g., update shipping, payment, etc.) can be added later.
}
