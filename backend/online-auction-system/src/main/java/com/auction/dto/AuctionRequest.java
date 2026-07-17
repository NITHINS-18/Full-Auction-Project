package com.auction.dto;

import java.time.LocalDateTime;

public class AuctionRequest {
    private String title;
    private String description;
    private Double startingPrice;
    private LocalDateTime endTime;
    private String category;
    private String imageUrl;
    private Double maxBidLimit; // Optional: seller-set maximum bid cap

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getStartingPrice() {
        return startingPrice;
    }

    public void setStartingPrice(Double startingPrice) {
        this.startingPrice = startingPrice;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Double getMaxBidLimit() {
        return maxBidLimit;
    }

    public void setMaxBidLimit(Double maxBidLimit) {
        this.maxBidLimit = maxBidLimit;
    }
}
