package com.auction.dto;

public class DeleteAuctionRequest {
    private String reason;

    public DeleteAuctionRequest() {}

    public DeleteAuctionRequest(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
