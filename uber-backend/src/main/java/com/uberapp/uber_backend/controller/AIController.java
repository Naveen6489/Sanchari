package com.uberapp.uber_backend.controller;

import com.uberapp.uber_backend.service.GeminiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AIController {

    private final GeminiService geminiService;

    @PostMapping("/fare-estimate")
    public ResponseEntity<?> estimateFare(@RequestBody Map<String, Object> request) {
        try {
            double distanceKm = Double.parseDouble(request.get("distanceKm").toString());
            String pickupAddress = request.get("pickupAddress").toString();
            String dropoffAddress = request.get("dropoffAddress").toString();
            String timeOfDay = request.get("timeOfDay").toString();

            String estimate = geminiService.estimateFare(
                    distanceKm, pickupAddress, dropoffAddress, timeOfDay);

            return ResponseEntity.ok(Map.of(
                    "estimate", estimate,
                    "distanceKm", distanceKm
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/recommendation")
    public ResponseEntity<?> getRideRecommendation(
            @RequestBody Map<String, String> request) {
        try {
            String recommendation = geminiService.getRideRecommendation(
                    request.get("pickupAddress"),
                    request.get("dropoffAddress")
            );
            return ResponseEntity.ok(Map.of("recommendation", recommendation));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/support")
    public ResponseEntity<?> customerSupport(
            @RequestBody Map<String, String> request) {
        try {
            String response = geminiService.handleCustomerQuery(
                    request.get("query")
            );
            return ResponseEntity.ok(Map.of("response", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
