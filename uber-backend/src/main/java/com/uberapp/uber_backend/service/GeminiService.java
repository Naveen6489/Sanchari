package com.uberapp.uber_backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Map;
import java.util.List;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final WebClient webClient;

    public GeminiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public String askGemini(String prompt) {
        try {
            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(
                                    Map.of("text", prompt)
                            ))
                    )
            );

            Map response = webClient.post()
                    .uri(apiUrl + "?key=" + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            // Extract text from response
            List candidates = (List) response.get("candidates");
            Map candidate = (Map) candidates.get(0);
            Map content = (Map) candidate.get("content");
            List parts = (List) content.get("parts");
            Map part = (Map) parts.get(0);
            return part.get("text").toString();

        } catch (Exception e) {
            return "AI service unavailable: " + e.getMessage();
        }
    }

    public String estimateFare(double distanceKm, String pickupAddress,
                               String dropoffAddress, String timeOfDay) {
        String prompt = String.format(
                "You are an Uber fare estimator for Hyderabad, India. " +
                        "Estimate the fare for a ride with these details:\n" +
                        "- Pickup: %s\n" +
                        "- Dropoff: %s\n" +
                        "- Distance: %.2f km\n" +
                        "- Time of day: %s\n" +
                        "Consider traffic, surge pricing, and local rates. " +
                        "Give a fare range in Indian Rupees and brief explanation. " +
                        "Keep response under 100 words.",
                pickupAddress, dropoffAddress, distanceKm, timeOfDay
        );
        return askGemini(prompt);
    }

    public String getRideRecommendation(String pickupAddress,
                                        String dropoffAddress) {
        String prompt = String.format(
                "You are an Uber assistant for Hyderabad, India. " +
                        "A rider wants to go from %s to %s. " +
                        "Give a brief recommendation about: " +
                        "1. Best time to travel " +
                        "2. Expected traffic " +
                        "3. Estimated duration " +
                        "Keep response under 100 words.",
                pickupAddress, dropoffAddress
        );
        return askGemini(prompt);
    }

    public String handleCustomerQuery(String query) {
        String prompt = String.format(
                "You are a helpful Uber customer support assistant in Hyderabad, India. " +
                        "Answer this customer query briefly and helpfully: %s " +
                        "Keep response under 100 words.",
                query
        );
        return askGemini(prompt);
    }
}
