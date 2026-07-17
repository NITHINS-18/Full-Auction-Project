package com.auction.dto;

/**
 * Feature 4: WebSocket broadcast payload.
 * Sent to /topic/auction/{id} after every bid update.
 */
public class BidUpdateMessage {

    private Long auctionId;
    private Double currentPrice;
    private Double startingPrice;
    private String highestBidderUsername;
    private int totalBids;
    private String auctionEndTime; // ISO string
    private Boolean antiSnipeExtended;
    private String eventType; // BID_PLACED, AUTO_BID_PLACED, AUCTION_EXTENDED, AUCTION_CLOSED

    public BidUpdateMessage() {}

    public BidUpdateMessage(Long auctionId, Double currentPrice, Double startingPrice,
                             String highestBidderUsername, int totalBids, String auctionEndTime,
                             Boolean antiSnipeExtended, String eventType) {
        this.auctionId = auctionId;
        this.currentPrice = currentPrice;
        this.startingPrice = startingPrice;
        this.highestBidderUsername = highestBidderUsername;
        this.totalBids = totalBids;
        this.auctionEndTime = auctionEndTime;
        this.antiSnipeExtended = antiSnipeExtended;
        this.eventType = eventType;
    }

    public Long getAuctionId() { return auctionId; }
    public void setAuctionId(Long auctionId) { this.auctionId = auctionId; }

    public Double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(Double currentPrice) { this.currentPrice = currentPrice; }

    public Double getStartingPrice() { return startingPrice; }
    public void setStartingPrice(Double startingPrice) { this.startingPrice = startingPrice; }

    public String getHighestBidderUsername() { return highestBidderUsername; }
    public void setHighestBidderUsername(String highestBidderUsername) { this.highestBidderUsername = highestBidderUsername; }

    public int getTotalBids() { return totalBids; }
    public void setTotalBids(int totalBids) { this.totalBids = totalBids; }

    public String getAuctionEndTime() { return auctionEndTime; }
    public void setAuctionEndTime(String auctionEndTime) { this.auctionEndTime = auctionEndTime; }

    public Boolean getAntiSnipeExtended() { return antiSnipeExtended; }
    public void setAntiSnipeExtended(Boolean antiSnipeExtended) { this.antiSnipeExtended = antiSnipeExtended; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
}
