package com.example.candleaggregation.service;

import com.example.candleaggregation.model.BidAskEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Slf4j
@Service
public class MarketDataGenerator {

    private static final List<String> SYMBOLS = List.of("BTC-USD", "ETH-USD", "SOL-USD");
    private static final Random RANDOM = new Random();

    private final CandleAggregationService aggregationService;

    @Autowired
    public MarketDataGenerator(CandleAggregationService aggregationService) {
        this.aggregationService = aggregationService;
    }

    @Scheduled(fixedDelay = 100)
    public void generateMarketData() {

        for (String symbol : SYMBOLS) {

            double basePrice = getBasePrice(symbol);
            double spread = basePrice * 0.0001;
            double bid = basePrice + (RANDOM.nextDouble() - 0.5) * basePrice * 0.001;
            double ask = bid + spread;

            BidAskEvent event = new BidAskEvent(
                symbol,
                Math.round(bid * 100.0) / 100.0,
                Math.round(ask * 100.0) / 100.0,
                System.currentTimeMillis()
            );

            log.debug("Generated market data: {}", event);
            aggregationService.processEvent(event);
        }
    }

    private double getBasePrice(String symbol) {

        return switch (symbol) {

            case "BTC-USD" -> 50000 + RANDOM.nextDouble() * 5000;
            case "ETH-USD" -> 3000 + RANDOM.nextDouble() * 500;
            case "SOL-USD" -> 100 + RANDOM.nextDouble() * 20;
            default -> 100;
        };
    }
}