package com.auction.controller;

import com.auction.service.PricePredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:3000")
public class PricePredictionController {

    @Autowired
    private PricePredictionService pricePredictionService;

    /**
     * Endpoint to predict the final selling price of an auction.
     * Example: GET /api/ai/predict-final-price/1
     */
    @GetMapping("/predict-final-price/{auctionId}")
    public ResponseEntity<?> predictFinalPrice(@PathVariable Long auctionId) {
        try {
            PricePredictionService.PredictionResult result = pricePredictionService.predictForAuction(auctionId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
