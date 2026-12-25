package com.cortexaitradingpro;

/** A real candle returned by the configured OTC data service. */
public final class OtcCandle {
    public final long timestampMillis;
    public final double open, high, low, close;

    public OtcCandle(long timestampMillis, double open, double high,
                     double low, double close) {
        if (timestampMillis <= 0 ||
            !Double.isFinite(open) || !Double.isFinite(high) ||
            !Double.isFinite(low) || !Double.isFinite(close) ||
            open <= 0 || low <= 0 || high < Math.max(open, close) ||
            low > Math.min(open, close)) {
            throw new IllegalArgumentException("Invalid OTC candle");
        }
        this.timestampMillis = timestampMillis;
        this.open = open;
        this.high = high;
        this.low = low;
        this.close = close;
    }
}
