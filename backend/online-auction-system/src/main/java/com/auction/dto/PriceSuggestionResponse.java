package com.auction.dto;

public class PriceSuggestionResponse {
    private Double suggestedStartingPrice;
    private String message;

    public PriceSuggestionResponse() {}

    public PriceSuggestionResponse(Double suggestedStartingPrice, String message) {
        this.suggestedStartingPrice = suggestedStartingPrice;
        this.message = message;
    }

    public Double getSuggestedStartingPrice() {
        return suggestedStartingPrice;
    }

    public void setSuggestedStartingPrice(Double suggestedStartingPrice) {
        this.suggestedStartingPrice = suggestedStartingPrice;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
