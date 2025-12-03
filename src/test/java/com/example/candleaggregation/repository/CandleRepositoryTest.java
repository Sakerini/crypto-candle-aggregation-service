package com.example.candleaggregation.repository;

import com.example.candleaggregation.model.Candle;
import com.example.candleaggregation.model.CandleInterval;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CandleRepositoryTest {

    private CandleRepository repo;

    @BeforeEach
    void setup() {
        repo = new CandleRepository();
    }

    @Test
    void shouldStoreAndFindCandles() {
        Candle btcCandle = new Candle(1620000000000L, 50000, 50100, 49900, 50050, 10);
        
        repo.save("BTC-USD", CandleInterval.ONE_MINUTE, btcCandle);
        
        List<Candle> found = repo.findBySymbolAndIntervalAndTimeRange(
                "BTC-USD", CandleInterval.ONE_MINUTE, 1620000000000L, 1620000060000L);

        assertEquals(1, found.size());
        assertEquals(btcCandle, found.get(0));
    }

    @Test
    void shouldReturnCandlesInTimeOrder() {

        repo.save("BTC-USD", CandleInterval.ONE_MINUTE,
                new Candle(1620000120000L, 50100, 50200, 50000, 50150, 20));
        repo.save("BTC-USD", CandleInterval.ONE_MINUTE,
                new Candle(1620000000000L, 50000, 50100, 49900, 50050, 10));
        repo.save("BTC-USD", CandleInterval.ONE_MINUTE,
                new Candle(1620000060000L, 50050, 50150, 49950, 50100, 15));

        List<Candle> candles = repo.findBySymbolAndIntervalAndTimeRange(
                "BTC-USD", CandleInterval.ONE_MINUTE, 1620000000000L, 1620000180000L);

        assertEquals(3, candles.size());
        assertEquals(1620000000000L, candles.get(0).time());
        assertEquals(1620000060000L, candles.get(1).time());
        assertEquals(1620000120000L, candles.get(2).time());
    }

    @Test
    void shouldFilterByTimeRange() {

        repo.save("BTC-USD", CandleInterval.ONE_MINUTE,
                new Candle(1620000000000L, 50000, 50100, 49900, 50050, 10));
        repo.save("BTC-USD", CandleInterval.ONE_MINUTE,
                new Candle(1620000060000L, 50050, 50150, 49950, 50100, 15));
        repo.save("BTC-USD", CandleInterval.ONE_MINUTE,
                new Candle(1620000120000L, 50100, 50200, 50000, 50150, 20));

        List<Candle> filtered = repo.findBySymbolAndIntervalAndTimeRange(
                "BTC-USD", CandleInterval.ONE_MINUTE, 1620000060000L, 1620000060000L);

        assertEquals(1, filtered.size());
        assertEquals(1620000060000L, filtered.get(0).time());
    }
}