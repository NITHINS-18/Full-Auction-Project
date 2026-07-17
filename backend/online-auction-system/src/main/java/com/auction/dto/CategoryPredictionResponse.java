package com.auction.dto;

public class CategoryPredictionResponse {
    private String category;
    private double confidence; // 0.0 - 1.0
    private String[] suggestions; // optional additional suggestions

    public CategoryPredictionResponse() {}

    public CategoryPredictionResponse(String category, double confidence) {
        this.category = category;
        this.confidence = confidence;
    }

    public CategoryPredictionResponse(String category, double confidence, String[] suggestions) {
        this.category = category;
        this.confidence = confidence;
        this.suggestions = suggestions;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public String[] getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(String[] suggestions) {
        this.suggestions = suggestions;
    }
}
