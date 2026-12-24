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
                pairTitle.setText(otcPairs[position]);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        add(label("TIMEFRAME", 13, Color.rgb(203,213,225), true));
        timeframeSpinner = new Spinner(this);
        ArrayAdapter<String> tfAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, timeframes);
        timeframeSpinner.setAdapter(tfAdapter);
        timeframeSpinner.setBackground(panel(Color.rgb(30,41,59), 8));
        add(timeframeSpinner);

        add(label("LIVE OTC CANDLE CHART", 17, Color.rgb(239,246,255), true));
        OtcChartPlaceholder chart = new OtcChartPlaceholder();
        LinearLayout.LayoutParams chartParams = new LinearLayout.LayoutParams(-1, dp(230));
        chartParams.bottomMargin = dp(12);
        root.addView(chart, chartParams);

        feedStatus = label("FEED STATUS: WAITING FOR SECURE OTC DATA CONNECTION", 12, Color.rgb(251,191,36), true);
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
        modeStatus.setText(demo
            ? "Mode: DEMO • Virtual trading will use real OTC data after connection."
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
            paint.setColor(Color.rgb(148,163,184));
            paint.setTextSize(dp(13));
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Waiting for real OTC candles", w / 2f, h / 2f - dp(5), paint);
            paint.setTextSize(dp(11));
            canvas.drawText("Chart will populate after secure feed setup", w / 2f, h / 2f + dp(18), paint);
        }
    }
}
