# Cortex AI Trading Pro

Android technical-analysis companion for Forex and Quotex OTC chart review.

## Current build
- Manual candle input and rule-based BUY / SELL / WAIT estimate.
- EMA 9 / EMA 21, RSI 14, MACD and latest-candle direction.
- Pair and timeframe selectors.
- Risk amount calculator and local signal history.
- No automatic trading.

## Important limitations
This version does not connect to a live Forex or Quotex OTC feed. Candle values must be entered manually. Signals are educational technical-analysis estimates, not validated predictions. No accuracy, profit, or number of daily signals is guaranteed.

## Build
Run `gradle assembleDebug` with Android SDK installed, or use the GitHub Actions workflow.
