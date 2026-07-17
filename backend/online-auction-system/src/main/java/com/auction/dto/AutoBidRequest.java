package com.auction.dto;

/**
 * Feature 1: Request DTO for setting a proxy/auto-bid.
 */
public class AutoBidRequest {
    private Long auctionId;
    private Double maxAmount;

    public AutoBidRequest() {}

    public Long getAuctionId() { return auctionId; }
    public void setAuctionId(Long auctionId) { this.auctionId = auctionId; }

    public Double getMaxAmount() { return maxAmount; }
    public void setMaxAmount(Double maxAmount) { this.maxAmount = maxAmount; }
}
