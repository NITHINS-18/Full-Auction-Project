package com.auction.controller;

import com.auction.dto.PriceSuggestionResponse;
import com.auction.dto.CategoryPredictionResponse;
import com.auction.service.PriceSuggestionService;
import com.auction.service.CategoryPredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class AIHelperController {

    @Autowired
    private PriceSuggestionService priceSuggestionService;

    @Autowired
    private CategoryPredictionService categoryPredictionService;

    /**
     * Endpoint to get a suggested starting price for a given category.
     * Example: GET /api/price-suggestion?category=Electronics
     */
    @GetMapping("/price-suggestion")
    public ResponseEntity<PriceSuggestionResponse> getPriceSuggestion(@RequestParam String category) {
        try {
            PriceSuggestionResponse response = priceSuggestionService.suggestStartingPrice(category);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new PriceSuggestionResponse(null, e.getMessage()));
        }
    }

    /**
     * Endpoint to predict the category of a new listing.
     * Example: POST /api/category-predict with JSON {"title":"...","description":"..."}
     */
    public static class CategoryRequest {
        public String title;
        public String description;
    }

    @PostMapping("/category-predict")
    public ResponseEntity<CategoryPredictionResponse> predictCategory(@RequestBody CategoryRequest request) {
        try {
            CategoryPredictionResponse response = categoryPredictionService.predictCategory(request.title, request.description);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new CategoryPredictionResponse("Error", 0.0));
        }
    }
}
