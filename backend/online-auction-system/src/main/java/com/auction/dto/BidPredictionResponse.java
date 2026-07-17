package com.auction.dto;

/**
 * Feature 2: Response DTO for bid prediction/suggestion endpoint.
 */
public class BidPredictionResponse {

    private Double suggestedMin;   // Conservative lower bound
    private Double suggestedMax;   // Aggressive upper bound
    private Double median;         // Median of historical final prices
    private int basedOnCount;      // Number of similar auctions used in calculation
    private String category;
    private String message;        // Human-readable explanation

    public BidPredictionResponse() {}

    public BidPredictionResponse(Double suggestedMin, Double suggestedMax, Double median,
                                  int basedOnCount, String category, String message) {
        this.suggestedMin = suggestedMin;
        this.suggestedMax = suggestedMax;
        this.median = median;
        this.basedOnCount = basedOnCount;
        this.category = category;
        this.message = message;
    }

    public Double getSuggestedMin() { return suggestedMin; }
    public void setSuggestedMin(Double suggestedMin) { this.suggestedMin = suggestedMin; }

    public Double getSuggestedMax() { return suggestedMax; }
    public void setSuggestedMax(Double suggestedMax) { this.suggestedMax = suggestedMax; }

    public Double getMedian() { return median; }
    public void setMedian(Double median) { this.median = median; }

    public int getBasedOnCount() { return basedOnCount; }
    public void setBasedOnCount(int basedOnCount) { this.basedOnCount = basedOnCount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
