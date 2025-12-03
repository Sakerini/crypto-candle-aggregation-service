package com.example.candleaggregation.service;

import com.example.candleaggregation.model.BidAskEvent;
import com.example.candleaggregation.model.Candle;
import com.example.candleaggregation.model.CandleInterval;
import com.example.candleaggregation.repository.CandleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandleAggregationServiceTest {

    @Mock
    private CandleRepository repository;
    
    private CandleAggregationService service;

    @BeforeEach
    void setup() {
        service = new CandleAggregationService(repository);
    }

    @Test
    void shouldCreateCandleWithCorrectOHLC() {

        long now = System.currentTimeMillis();
        service.processEvent(new BidAskEvent("BTC-USD", 50000, 50010, now));
        service.processEvent(new BidAskEvent("BTC-USD", 50100, 50110, now + 200));
        service.processEvent(new BidAskEvent("BTC-USD", 49900, 49910, now + 800));
        
        service.processEvent(new BidAskEvent("BTC-USD", 50000, 50010, now + 1100));

        ArgumentCaptor<Candle> candleCaptor = ArgumentCaptor.forClass(Candle.class);
        verify(repository, atLeastOnce()).save(eq("BTC-USD"), eq(CandleInterval.ONE_SECOND), candleCaptor.capture());
        
        Candle candle = candleCaptor.getValue();
        assertEquals(50005, candle.open());
        assertEquals(50105, candle.high());
        assertEquals(49905, candle.low());
        assertEquals(49905, candle.close());
    }

    @Test 
    void shouldCountVolume() {
        long now = System.currentTimeMillis();

        service.processEvent(new BidAskEvent("BTC-USD", 50000, 50010, now));
        service.processEvent(new BidAskEvent("BTC-USD", 50010, 50020, now + 100));
        service.processEvent(new BidAskEvent("BTC-USD", 50020, 50030, now + 200));
        
        service.processEvent(new BidAskEvent("BTC-USD", 50000, 50010, now + 1100));

        ArgumentCaptor<Candle> candleCaptor = ArgumentCaptor.forClass(Candle.class);
        verify(repository, atLeastOnce()).save(any(), any(), candleCaptor.capture());
        
        assertEquals(3, candleCaptor.getValue().volume());
    }
}