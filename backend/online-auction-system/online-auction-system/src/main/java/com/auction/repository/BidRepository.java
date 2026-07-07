package com.auction.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.auction.entity.Bid;

public interface BidRepository extends JpaRepository<Bid, Long> {

    List<Bid> findByAuctionIdOrderByAmountDesc(Long auctionId);

    List<Bid> findByBidderIdOrderByBidTimeDesc(Long bidderId);
}
