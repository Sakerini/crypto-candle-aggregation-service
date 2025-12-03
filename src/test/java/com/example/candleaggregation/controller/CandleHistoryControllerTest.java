package com.example.candleaggregation.controller;

import com.example.candleaggregation.model.Candle;
import com.example.candleaggregation.model.CandleInterval;
import com.example.candleaggregation.repository.CandleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CandleHistoryControllerTest {

    @Autowired
    private MockMvc api;

    @Autowired
    private CandleRepository repo;

    @Test
    void shouldReturnCandleHistoryInCorrectFormat() throws Exception {
        repo.save("BTC-USD", CandleInterval.ONE_MINUTE,
                new Candle(1620000000000L, 50000, 50100, 49900, 50050, 10));
        repo.save("BTC-USD", CandleInterval.ONE_MINUTE,
                new Candle(1620000060000L, 50050, 50150, 49950, 50100, 15));

        api.perform(get("/history")
                .param("symbol", "BTC-USD")
                .param("interval", "1m") 
                .param("from", "1620000000")
                .param("to", "1620000120"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.s").value("ok"))
            .andExpect(jsonPath("$.t[0]").value(1620000000))
            .andExpect(jsonPath("$.o[0]").value(50000.0))
            .andExpect(jsonPath("$.h[0]").value(50100.0))
            .andExpect(jsonPath("$.l[0]").value(49900.0))
            .andExpect(jsonPath("$.c[0]").value(50050.0))
            .andExpect(jsonPath("$.v[0]").value(10));
    }

    @Test
    void shouldHandleDifferentTimeframes() throws Exception {

        repo.save("BTC-USD", CandleInterval.ONE_MINUTE,
                new Candle(1620000000000L, 50000, 50100, 49900, 50050, 10));
        repo.save("BTC-USD", CandleInterval.ONE_HOUR, 
                new Candle(1620000000000L, 50000, 50500, 49500, 50300, 100));

        api.perform(get("/history")
                .param("symbol", "BTC-USD")
                .param("interval", "1m")
                .param("from", "1620000000")
                .param("to", "1620000120"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.h[0]").value(50100.0));  // minute high

        api.perform(get("/history")
                .param("symbol", "BTC-USD")
                .param("interval", "1h")
                .param("from", "1620000000")
                .param("to", "1620003600"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.h[0]").value(50500.0));  // hour high
    }
}