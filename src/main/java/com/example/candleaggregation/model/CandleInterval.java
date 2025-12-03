package com.example.candleaggregation.model;

import java.time.Duration;
import lombok.Getter;

public enum CandleInterval {

    ONE_SECOND("1s", Duration.ofSeconds(1)),
    FIVE_SECONDS("5s", Duration.ofSeconds(5)),
    ONE_MINUTE("1m", Duration.ofMinutes(1)),
    FIFTEEN_MINUTES("15m", Duration.ofMinutes(15)),
    ONE_HOUR("1h", Duration.ofHours(1));

    @Getter
    private final String code;
    @Getter
    private final Duration duration;

    CandleInterval(String code, Duration duration) {

        this.code = code;
        this.duration = duration;
    }


  public long toSeconds() {
        return duration.getSeconds();
    }

    public static CandleInterval fromCode(String code) {

        for (CandleInterval interval : values()) {

            if (interval.code.equalsIgnoreCase(code)) {

                return interval;
            }
        }

        throw new IllegalArgumentException("Invalid interval code: " + code);
    }
}