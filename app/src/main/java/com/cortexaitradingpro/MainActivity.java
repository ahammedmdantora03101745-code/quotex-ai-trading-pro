package com.cortexaitradingpro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import java.util.*;

public class MainActivity extends Activity {
    private final String[] pairs = {"EUR/USD","GBP/USD","USD/JPY","AUD/USD","USD/CAD","EUR/USD OTC","GBP/USD OTC","USD/JPY OTC","AUD/USD OTC","USD/CAD OTC"};
    private LinearLayout root, resultsBox;
    private TextView balanceView, summaryView, historyView;
    private EditText stakeInput;
    private double demoBalance = 100.0;
    private int trades = 0, wins = 0, losses = 0;
    private final ArrayList<String> history = new ArrayList<>();

    private android.content.SharedPreferences prefs() {
        return getSharedPreferences("cortex_demo_account", MODE_PRIVATE);
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        android.content.SharedPreferences p = prefs();
        demoBalance = Double.longBitsToDouble(p.getLong("balance_bits", Double.doubleToLongBits(100.0)));
        trades = p.getInt("trades", 0);
        wins = p.getInt("wins", 0);
        losses = p.getInt("losses", 0);
        String savedHistory = p.getString("history", "");
        if (!savedHistory.isEmpty()) history.addAll(Arrays.asList(savedHistory.split("\\n")));
        buildUi();
    }
    @Override protected void onPause() { save(); super.onPause(); }
    @Override protected void onStop() { save(); super.onStop(); }
    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density); }
    private TextView text(String s, int size, boolean bold, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, dp(5), 0, dp(5)); return t;
    }
    private void add(View v) { root.addView(v, new LinearLayout.LayoutParams(-1, -2)); }
    private Button btn(String s) { Button b = new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(s.startsWith("SCAN") ? Color.rgb(5,150,105) : Color.rgb(51,65,85))); return b; }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(16),dp(16),dp(16),dp(24));
        root.setBackgroundColor(Color.rgb(11,18,32)); scroll.addView(root); setContentView(scroll);
        add(text("CORTEX AI TRADING PRO",22,true,Color.rgb(235,243,255)));
        add(text("DEMO AUTO-TRADING TEST • 10 PAIRS",14,true,Color.rgb(52,211,153)));
        TextView warning = text("DEMO SIMULATOR ONLY: prices and trade outcomes are generated test data, not live Forex/Quotex prices. This tests app workflow only; it does not prove signal accuracy or profitability.",13,false,Color.rgb(253,224,71));
        warning.setPadding(dp(12),dp(12),dp(12),dp(12)); warning.setBackgroundColor(Color.rgb(30,41,59)); add(warning);
        balanceView = text("",18,true,Color.rgb(96,165,250)); add(balanceView);
        add(text("Demo stake per trade",14,true,Color.rgb(203,213,225)));
        stakeInput = new EditText(this); stakeInput.setSingleLine(true); stakeInput.setText("1.00"); stakeInput.setTextColor(Color.WHITE); stakeInput.setHintTextColor(Color.rgb(148,163,184)); stakeInput.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(96,165,250)));
        stakeInput.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        stakeInput.setHint("Stake amount"); add(stakeInput);
        Button scan = btn("SCAN 10 PAIRS • AUTO TRADE (DEMO)"); add(scan);
        Button reset = btn("RESET DEMO ACCOUNT"); add(reset);
        summaryView = text(history.isEmpty() ? "No scan run yet." : "Previous demo trade history restored. Press SCAN to run a new test.",14,false,Color.rgb(203,213,225)); add(summaryView);
        add(text("Scan results",17,true,Color.rgb(235,243,255)));
        resultsBox = new LinearLayout(this); resultsBox.setOrientation(1); add(resultsBox);
        add(text("Demo trade history",17,true,Color.rgb(147,197,253)));
        historyView = text("No demo trades yet.",13,false,Color.rgb(203,213,225)); add(historyView);
        scan.setOnClickListener(v -> runScan());
        reset.setOnClickListener(v -> { demoBalance=100; trades=0; wins=0; losses=0; history.clear(); save(); refresh(); resultsBox.removeAllViews(); summaryView.setText("Demo account reset. Press SCAN to test again."); });
        refresh();
    }
    private double ema(List<Double> a, int period) {
        double k=2.0/(period+1), value=a.get(0);
        for(int i=1;i<a.size();i++) value=a.get(i)*k+value*(1-k);
        return value;
    }
    private String signalFor(List<Double> c) {
        double e8=ema(c,8), e21=ema(c,21);
        double momentum=c.get(c.size()-1)-c.get(c.size()-5);
        if(e8>e21 && momentum>0) return "BUY";
        if(e8<e21 && momentum<0) return "SELL";
        return "WAIT";
    }
    private void runScan() {
        double stake;
        try { stake=Double.parseDouble(stakeInput.getText().toString().trim()); }
        catch(Exception e) { summaryView.setText("Enter a valid demo stake."); return; }
        if(stake<=0 || stake>demoBalance) { summaryView.setText("Stake must be above zero and no greater than the demo balance."); return; }
        resultsBox.removeAllViews();
        Random random = new Random(System.currentTimeMillis());
        int buy=0, sell=0, wait=0, executed=0, scanWins=0, scanLosses=0;
        for(String symbol:pairs) {
            ArrayList<Double> candles=new ArrayList<>();
            double price=100 + random.nextDouble()*50;
            double drift=(random.nextDouble()-0.5)*0.10;
            for(int i=0;i<35;i++) { price += drift + (random.nextDouble()-0.5)*0.22; candles.add(price); }
            String signal=signalFor(candles);
            String outcome="No trade";
            if(signal.equals("BUY") || signal.equals("SELL")) {
                if(stake>demoBalance) { outcome="Skipped • insufficient demo balance"; }
                else {
                    executed++; trades++;
                    double nextMove=(random.nextDouble()-0.5)*0.30;
                    boolean won=signal.equals("BUY") ? nextMove>0 : nextMove<0;
                    if(won) { demoBalance += stake*0.80; wins++; scanWins++; outcome="DEMO WIN  +"+String.format(Locale.US,"%.2f",stake*0.80); }
                    else { demoBalance -= stake; losses++; scanLosses++; outcome="DEMO LOSS  -"+String.format(Locale.US,"%.2f",stake); }
                    history.add(0, symbol+" | "+signal+" | "+outcome);
                }
                if(signal.equals("BUY")) buy++; else sell++;
            } else wait++;
            TextView row=text(symbol+"     "+signal+"\n"+outcome,14,true,signal.equals("BUY")?Color.rgb(20,125,75):signal.equals("SELL")?Color.rgb(180,55,55):Color.DKGRAY);
            row.setPadding(dp(10),dp(9),dp(10),dp(9)); row.setBackgroundColor(Color.rgb(23,35,56));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(5); resultsBox.addView(row,lp);
        }
        save(); refresh();
        summaryView.setText("Scanned: 10 pairs   •   BUY: "+buy+"   SELL: "+sell+"   WAIT: "+wait+
            "\nDemo trades: "+executed+"   •   Wins: "+scanWins+"   Losses: "+scanLosses+
            "\nA fresh simulated test run is generated each time you scan.");
    }
    private void refresh() {
        balanceView.setText(String.format(Locale.US,"DEMO BALANCE: %.2f",demoBalance));
        StringBuilder b=new StringBuilder();
        for(int i=0;i<Math.min(15,history.size());i++) b.append("• ").append(history.get(i)).append("\n");
        historyView.setTextColor(Color.rgb(203,213,225));
        historyView.setText(history.isEmpty()?"No demo trades yet.":b.toString());
    }
    private void save() {
        android.content.SharedPreferences.Editor editor = prefs().edit();
        editor.putLong("balance_bits", Double.doubleToLongBits(demoBalance));
        editor.putInt("trades", trades).putInt("wins", wins).putInt("losses", losses);
        StringBuilder b=new StringBuilder();
        for(int i=0;i<Math.min(50,history.size());i++) b.append(history.get(i)).append("\n");
        editor.putString("history", b.toString());
        editor.commit();
    }
}