package com.cortexaitradingpro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.Locale;

public class MainActivity extends Activity {
    private final String[] otcPairs = {
        "EUR/USD OTC", "GBP/USD OTC", "USD/JPY OTC",
        "AUD/USD OTC", "USD/CAD OTC"
    };
    private final String[] timeframes = {"1 minute", "5 minutes", "15 minutes"};
    private LinearLayout root;
    private TextView feedStatus, signalStatus, modeStatus, pairTitle;
    private Spinner pairSpinner, timeframeSpinner;
    private boolean demoMode = true;
    private OtcChartPlaceholder chart;
    private int pairIndex = 0, tfIndex = 0, demoOffset = 0;

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable panel(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, dp(5), 0, dp(5));
        return t;
    }

    private void add(View view) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(10);
        root.addView(view, p);
    }

    private Button button(String title, int color) {
        Button b = new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        return b;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(18), dp(16), dp(24));
        root.setBackgroundColor(Color.rgb(8, 15, 29));
        scroll.addView(root);
        setContentView(scroll);

        add(label("CORTEX AI TRADING PRO", 22, Color.rgb(239,246,255), true));
        add(label("QUOTEX OTC MARKET • OTC ONLY", 13, Color.rgb(52,211,153), true));

        TextView disclaimer = label(
            "OTC DATA NOT CONNECTED YET. No candles, prices or trading signals will be fabricated. Connect the secure data service to enable live chart and scanning.",
            13, Color.rgb(253,230,138), false);
        disclaimer.setPadding(dp(12), dp(12), dp(12), dp(12));
        disclaimer.setBackground(panel(Color.rgb(45,38,20), 10));
        add(disclaimer);

        LinearLayout modeRow = new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        Button demo = button("DEMO MODE", Color.rgb(5,150,105));
        Button live = button("LIVE ANALYSIS", Color.rgb(51,65,85));
        modeRow.addView(demo, new LinearLayout.LayoutParams(0, -2, 1));
        modeRow.addView(live, new LinearLayout.LayoutParams(0, -2, 1));
        add(modeRow);
        modeStatus = label("Mode: DEMO • Simulated trades are paused until real OTC data is connected.", 12, Color.rgb(148,163,184), false);
        add(modeStatus);
        demo.setOnClickListener(v -> setMode(true));
        live.setOnClickListener(v -> setMode(false));

        add(label("OTC PAIR", 13, Color.rgb(203,213,225), true));
        pairSpinner = new Spinner(this);
        ArrayAdapter<String> pairAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, otcPairs);
        pairSpinner.setAdapter(pairAdapter);
        pairSpinner.setBackground(panel(Color.rgb(30,41,59), 8));
        add(pairSpinner);
        pairTitle = label("EUR/USD OTC", 18, Color.WHITE, true);
        add(pairTitle);
        pairSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                pairIndex = position;
                pairTitle.setText(otcPairs[position]);
                if (chart != null) chart.invalidate();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        add(label("TIMEFRAME", 13, Color.rgb(203,213,225), true));
        timeframeSpinner = new Spinner(this);
        ArrayAdapter<String> tfAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, timeframes);
        timeframeSpinner.setAdapter(tfAdapter);
        timeframeSpinner.setBackground(panel(Color.rgb(30,41,59), 8));
        add(timeframeSpinner);
        timeframeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { tfIndex = pos; if (chart != null) chart.invalidate(); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        add(label("LIVE OTC CANDLE CHART", 17, Color.rgb(239,246,255), true));
        chart = new OtcChartPlaceholder();
        LinearLayout.LayoutParams chartParams = new LinearLayout.LayoutParams(-1, dp(230));
        chartParams.bottomMargin = dp(12);
        root.addView(chart, chartParams);

        Button next = button("NEXT SIMULATED CANDLE", Color.rgb(37,99,235));
        add(next);
        next.setOnClickListener(v -> { if (demoMode) { demoOffset++; chart.invalidate(); } else { Toast.makeText(this, "Simulation is available only in Demo mode.", Toast.LENGTH_SHORT).show(); } });

        feedStatus = label("FEED STATUS: DEMO SIMULATION — NOT REAL OTC DATA", 12, Color.rgb(251,191,36), true);
        add(feedStatus);

        Button scan = button("SCAN OTC MARKET", Color.rgb(5,150,105));
        add(scan);
        signalStatus = label("SIGNAL: NOT AVAILABLE\nConnect real Quotex OTC candles before scanning.", 16, Color.rgb(226,232,240), true);
        signalStatus.setPadding(dp(12), dp(14), dp(12), dp(14));
        signalStatus.setBackground(panel(Color.rgb(23,35,56), 10));
        add(signalStatus);
        scan.setOnClickListener(v -> {
            signalStatus.setText("SIGNAL: WAITING\nNo scan was run because live OTC candle data is not connected. This prevents false BUY/SELL signals.");
            Toast.makeText(this, "Secure OTC data connection is required before scanning.", Toast.LENGTH_LONG).show();
        });

        add(label("NEXT: SECURE API CONNECTION", 14, Color.rgb(96,165,250), true));
        add(label("The OTCharts API key will stay on a secure server, never inside this Android app. After the server is configured, real OTC candles and AI analysis can be enabled.", 12, Color.rgb(148,163,184), false));
    }

    private void setMode(boolean demo) {
        demoMode = demo;
        if (chart != null) chart.invalidate();
        feedStatus.setText(demo ? "FEED STATUS: DEMO SIMULATION — NOT REAL OTC DATA" : "FEED STATUS: NO LIVE CONNECTION");
        modeStatus.setText(demo
            ? "Mode: DEMO • Synthetic candles for interface testing only."
            : "Mode: LIVE ANALYSIS • Signals only; you place any trade manually in Quotex.");
    }

    private class OtcChartPlaceholder extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        OtcChartPlaceholder() { super(MainActivity.this); setBackground(panel(Color.rgb(13,24,42), 12)); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            paint.setColor(Color.rgb(35,50,70));
            paint.setStrokeWidth(dp(1));
            for (int i = 1; i < 5; i++) {
                float y = h * i / 5f;
                canvas.drawLine(dp(10), y, w - dp(10), y, paint);
            }
            for (int i = 1; i < 7; i++) {
                float x = w * i / 7f;
                canvas.drawLine(x, dp(10), x, h - dp(10), paint);
            }
            if (!demoMode) {
                paint.setColor(Color.rgb(148,163,184));
                paint.setTextSize(dp(13));
                paint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText("Waiting for real OTC candles", w / 2f, h / 2f, paint);
                return;
            }
            float prev = 0f;
            for (int i = 0; i < 35; i++) {
                int k = i + demoOffset;
                float open = 0.5f + 0.13f * (float)Math.sin((k + pairIndex * 3) * 0.31f / (tfIndex + 1)) + 0.04f * (float)Math.sin(k * 1.3);
                if (i > 0) open = prev;
                float close = open + 0.07f * (float)Math.sin((k + pairIndex) * 1.7 / (tfIndex + 1));
                float high = Math.max(open, close) + 0.025f;
                float low = Math.min(open, close) - 0.025f;
                float x = dp(14) + i * (w - dp(28)) / 34f;
                float scale = h - dp(55);
                float yO = dp(10) + (1f - open) * scale;
                float yC = dp(10) + (1f - close) * scale;
                paint.setColor(close >= open ? Color.rgb(52,211,153) : Color.rgb(248,113,113));
                paint.setStrokeWidth(dp(1));
                canvas.drawLine(x, dp(10)+(1-high)*scale, x, dp(10)+(1-low)*scale, paint);
                canvas.drawRect(x-dp(3), Math.min(yO,yC), x+dp(3), Math.max(Math.max(yO,yC),Math.min(yO,yC)+dp(2)), paint);
                prev = close;
            }
            paint.setColor(Color.rgb(251,191,36));
            paint.setTextSize(dp(11));
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("SIMULATED • NOT MARKET DATA • " + timeframes[tfIndex], w/2f, h-dp(12), paint);
        }
    }
}
