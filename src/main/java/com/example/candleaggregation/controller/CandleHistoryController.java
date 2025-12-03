package com.example.candleaggregation.controller;

import com.example.candleaggregation.model.Candle;
import com.example.candleaggregation.model.CandleHistoryResponse;
import com.example.candleaggregation.model.CandleInterval;
import com.example.candleaggregation.repository.CandleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
public class CandleHistoryController {

    private final CandleRepository candleRepository;

    @GetMapping
    public ResponseEntity<CandleHistoryResponse> getCandleHistory(
            @RequestParam String symbol,
            @RequestParam String interval,
            @RequestParam long from,
            @RequestParam long to) {
        
        log.info("Fetching candle history for {} with interval {} from {} to {}", 
                symbol, interval, from, to);

        try {

            CandleInterval candleInterval = CandleInterval.fromCode(interval);

            List<Candle> candles = candleRepository.findBySymbolAndIntervalAndTimeRange(
                    symbol, candleInterval, from, to);

            CandleHistoryResponse response = buildResponse(candles);
            
            log.info("Returning {} candles for {} {}", candles.size(), symbol, interval);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {

            log.error("Invalid interval: {}", interval);
            return ResponseEntity.badRequest()
                    .body(new CandleHistoryResponse("error", List.of(), List.of(), 
                            List.of(), List.of(), List.of(), List.of()));
        } catch (Exception e) {

            log.error("Error fetching candle history", e);
            return ResponseEntity.internalServerError()
                    .body(new CandleHistoryResponse("error", List.of(), List.of(), 
                            List.of(), List.of(), List.of(), List.of()));
        }
    }

    private CandleHistoryResponse buildResponse(List<Candle> candles) {

        if (candles.isEmpty()) {

            return new CandleHistoryResponse("ok", List.of(), List.of(), 
                    List.of(), List.of(), List.of(), List.of());
        }

        List<Long> times = new ArrayList<>();
        List<Double> opens = new ArrayList<>();
        List<Double> highs = new ArrayList<>();
        List<Double> lows = new ArrayList<>();
        List<Double> closes = new ArrayList<>();
        List<Long> volumes = new ArrayList<>();

        for (Candle candle : candles) {

            times.add(candle.time() / 1000);
            opens.add(candle.open());
            highs.add(candle.high());
            lows.add(candle.low());
            closes.add(candle.close());
            volumes.add(candle.volume());
        }

        return new CandleHistoryResponse("ok", times, opens, highs, lows, closes, volumes);
    }
}