package com.auction.service;

import com.auction.dto.CategoryPredictionResponse;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class CategoryPredictionService {

    // Simple keyword‑based heuristic for demo purposes
    private static final Map<String, String> KEYWORD_MAP = new HashMap<>();

    static {
        // Electronics
        KEYWORD_MAP.put("phone", "Electronics");
        KEYWORD_MAP.put("laptop", "Electronics");
        KEYWORD_MAP.put("camera", "Electronics");
        // Fashion
        KEYWORD_MAP.put("shirt", "Fashion");
        KEYWORD_MAP.put("dress", "Fashion");
        KEYWORD_MAP.put("shoes", "Fashion");
        // Art
        KEYWORD_MAP.put("painting", "Art");
        KEYWORD_MAP.put("sculpture", "Art");
        // Collectibles
        KEYWORD_MAP.put("coin", "Collectibles");
        KEYWORD_MAP.put("stamp", "Collectibles");
        // Misc – fallback
    }

    /**
     * Very lightweight prediction: scans title & description for known keywords.
     * Returns the first matching category with a confidence of 0.8, otherwise
     * falls back to "Other" with confidence 0.5.
     */
    public CategoryPredictionResponse predictCategory(String title, String description) {
        String lower = (title == null ? "" : title.toLowerCase()) + " " + (description == null ? "" : description.toLowerCase());
        for (Map.Entry<String, String> entry : KEYWORD_MAP.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return new CategoryPredictionResponse(entry.getValue(), 0.85);
            }
        }
        // No keyword match – return generic suggestion list based on simple heuristics
        String[] suggestions = KEYWORD_MAP.values().stream().distinct().toArray(String[]::new);
        return new CategoryPredictionResponse("Other", 0.5, suggestions);
    }
}
