package com.example.candleaggregation.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record CandleHistoryResponse(
    @JsonProperty("s") String status,
    @JsonProperty("t") List<Long> times,
    @JsonProperty("o") List<Double> opens,
    @JsonProperty("h") List<Double> highs,
    @JsonProperty("l") List<Double> lows,
    @JsonProperty("c") List<Double> closes,
    @JsonProperty("v") List<Long> volumes
) {}