package com.example.candleaggregation.repository;

import com.example.candleaggregation.model.Candle;
import com.example.candleaggregation.model.CandleInterval;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class CandleRepository {

    private final ConcurrentHashMap<String, ConcurrentSkipListMap<Long, Candle>> storage = new ConcurrentHashMap<>();

    public void save(String symbol, CandleInterval interval, Candle candle) {

        String key = generateKey(symbol, interval);

        storage.computeIfAbsent(key, k -> new ConcurrentSkipListMap<>())
               .put(candle.time(), candle);
        
        log.debug("Saved candle for {} {} at time {}", symbol, interval.getCode(), candle.time());
    }

    public List<Candle> findBySymbolAndIntervalAndTimeRange(String symbol, CandleInterval interval, 
                                                           long fromTime, long toTime) {

        String key = generateKey(symbol, interval);
        ConcurrentSkipListMap<Long, Candle> candleMap = storage.get(key);
        
        if (candleMap == null) {

            return Collections.emptyList();
        }

        return new ArrayList<>(candleMap.subMap(fromTime, true, toTime, true).values());
    }

    //for debug purposes
    public Map<String, Integer> getStats() {

        return storage.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().size()
            ));
    }

    private String generateKey(String symbol, CandleInterval interval) {

        return String.format("%s:%s", symbol, interval.getCode());
    }
}