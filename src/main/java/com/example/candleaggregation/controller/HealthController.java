package com.example.candleaggregation.controller;

import com.example.candleaggregation.repository.CandleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class HealthController {

    private final CandleRepository candleRepository;

    @GetMapping("/health/custom")
    public ResponseEntity<Map<String, Object>> customHealth() {

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "candle-aggregation-service");
        health.put("timestamp", System.currentTimeMillis());
        
        Map<String, Object> storage = new HashMap<>();
        storage.put("type", "in-memory");
        storage.put("stats", candleRepository.getStats());
        health.put("storage", storage);
        
        return ResponseEntity.ok(health);
    }
}