package com.example.candleaggregation.service;

import com.example.candleaggregation.model.BidAskEvent;
import com.example.candleaggregation.model.Candle;
import com.example.candleaggregation.model.CandleInterval;
import com.example.candleaggregation.repository.CandleRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
@Service
@RequiredArgsConstructor
public class CandleAggregationService {

    private final CandleRepository candleRepository;
    private final ConcurrentHashMap<String, CandleBuilder> activeCandles = new ConcurrentHashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    public void processEvent(BidAskEvent event) {

        double price = (event.bid() + event.ask()) / 2.0;

        for (CandleInterval interval : CandleInterval.values()) {

            String key = generateKey(event.symbol(), interval, event.timestamp());
            
            lock.lock();
            try {

                activeCandles.compute(key, (k, builder) -> {

                    if (builder == null) {

                        long candleTime = calculateCandleTime(event.timestamp(), interval);
                        builder = new CandleBuilder(event.symbol(), interval, candleTime);
                    }

                    builder.addPrice(price);
                    return builder;
                });

            } finally {

                lock.unlock();
            }
        }

        closeExpiredCandles(event.timestamp());
    }

    private void closeExpiredCandles(long currentTime) {

        lock.lock();
        try {

            activeCandles.entrySet().removeIf(entry -> {

                CandleBuilder builder = entry.getValue();
                long candleEndTime = builder.getTime() + builder.getInterval().toSeconds() * 1000;
                
                if (currentTime >= candleEndTime) {

                    Candle candle = builder.build();
                    candleRepository.save(builder.getSymbol(), builder.getInterval(), candle);
                    log.debug("Closed candle: {} {} @ {}", builder.getSymbol(), 
                            builder.getInterval().getCode(), builder.getTime());
                    return true;
                }

                return false;
            });

        } finally {

            lock.unlock();
        }
    }

    private String generateKey(String symbol, CandleInterval interval, long timestamp) {

        long candleTime = calculateCandleTime(timestamp, interval);
        return String.format("%s-%s-%d", symbol, interval.getCode(), candleTime);
    }

    private long calculateCandleTime(long timestamp, CandleInterval interval) {

        long intervalMillis = interval.toSeconds() * 1000;
        return (timestamp / intervalMillis) * intervalMillis;
    }

    private static class CandleBuilder {

        @Getter
        private final String symbol;
        @Getter
        private final CandleInterval interval;
        @Getter
        private final long time;

        private Double open;
        private Double high;
        private Double low;
        private Double close;
        private long volume = 0;

        public CandleBuilder(String symbol, CandleInterval interval, long time) {
            this.symbol = symbol;
            this.interval = interval;
            this.time = time;
        }

        public synchronized void addPrice(double price) {
            if (open == null) {
                open = high = low = close = price;
            } else {
                high = Math.max(high, price);
                low = Math.min(low, price);
                close = price;
            }
            volume++;
        }

        public Candle build() {
            return new Candle(time, open, high, low, close, volume);
        }

    }
}