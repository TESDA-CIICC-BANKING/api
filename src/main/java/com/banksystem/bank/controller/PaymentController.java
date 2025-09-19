package com.banksystem.bank.controller;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    @Value("${paymongo.secret.key}")
    private String paymongoSecretKey;

    @PostMapping("/create-checkout")
    public ResponseEntity<Map<String, Object>> createCheckout(@RequestBody Map<String, Object> payload) {
        try {
            Integer amount = (Integer) payload.get("transfer_amount");

            // Build line item
            Map<String, Object> item = new HashMap<>();
            item.put("currency", "PHP");
            item.put("amount", amount * 100); 
            item.put("description", "Wallet Deposit");
            item.put("name", "Bank Transfer"); 
            item.put("quantity", 1);

            List<Map<String, Object>> lineItems = new ArrayList<>();
            lineItems.add(item);

            // Attributes
            Map<String, Object> attributes = new HashMap<>();
            attributes.put("line_items", lineItems);
            attributes.put("payment_method_types", Arrays.asList("gcash", "paymaya", "card", "dob", "billease"));
            attributes.put("success_url", "http://localhost:4200/profile");
            attributes.put("cancel_url", "http://localhost:4200/profile");

            // Data wrapper
            Map<String, Object> data = new HashMap<>();
            data.put("attributes", attributes);

            Map<String, Object> wrapper = new HashMap<>();
            wrapper.put("data", data);

            // Send to PayMongo
            HttpClient client = HttpClient.newHttpClient();
            ObjectMapper mapper = new ObjectMapper();

            String requestBody = mapper.writeValueAsString(wrapper);
            System.out.println("📤 Sending to PayMongo: " + requestBody); // DEBUG LOG

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.paymongo.com/v1/checkout_sessions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Basic " +
                            Base64.getEncoder().encodeToString((paymongoSecretKey + ":").getBytes()))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("📥 Response from PayMongo: " + response.body()); // DEBUG LOG

            return ResponseEntity.ok(mapper.readValue(response.body(), Map.class));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

}
