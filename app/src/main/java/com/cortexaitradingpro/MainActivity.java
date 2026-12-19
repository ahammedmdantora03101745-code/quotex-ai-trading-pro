package com.cortexaitradingpro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import java.util.*;

public class MainActivity extends Activity {
    EditText closes, open, high, low, close, balance, risk;
    Spinner pair, timeframe;
    TextView result, history;
    LinearLayout root;
    String[] pairs = {"EUR/USD", "GBP/USD", "USD/JPY", "AUD/USD", "USD/CAD", "EUR/USD OTC", "GBP/USD OTC", "USD/JPY OTC", "AUD/USD OTC", "USD/CAD OTC"};
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        buildUi();
    }
    int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }
    TextView label(String s) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(14); t.setTextColor(Color.rgb(45,55,72));
        t.setPadding(0,dp(10),0,dp(4)); return t;
    }
    EditText field(String hint, String value, boolean decimal) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setTextSize(15); e.setHint(hint); e.setText(value);
        e.setInputType(decimal ? InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL|InputType.TYPE_NUMBER_FLAG_SIGNED : InputType.TYPE_CLASS_TEXT);
        e.setPadding(dp(12),dp(8),dp(12),dp(8)); e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.LTGRAY));
        return e;
    }
    void add(View v) { root.addView(v, new LinearLayout.LayoutParams(-1,-2)); }
    Button button(String text) {
        Button b = new Button(this); b.setText(text); b.setAllCaps(false); return b;
    }
    void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(18),dp(18),dp(18),dp(24));
        root.setBackgroundColor(Color.rgb(246,248,252)); scroll.addView(root); setContentView(scroll);
        TextView title = new TextView(this); title.setText("CORTEX AI TRADING PRO"); title.setTextSize(22); title.setTypeface(null,Typeface.BOLD); title.setTextColor(Color.rgb(20,45,80)); add(title);
        TextView sub = new TextView(this); sub.setText("Forex & Quotex OTC • Technical Analysis"); sub.setTextSize(13); sub.setTextColor(Color.GRAY); add(sub);
        TextView notice = new TextView(this); notice.setText("OFFLINE ANALYSIS MODE — no live market feed is connected. Enter candle data manually. Signals are educational estimates, not guaranteed predictions."); notice.setTextColor(Color.rgb(150,75,15)); notice.setTextSize(13); notice.setPadding(dp(12),dp(10),dp(12),dp(10)); notice.setBackgroundColor(Color.rgb(255,243,220)); add(notice);
        add(label("Currency pair")); pair = new Spinner(this); pair.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,pairs)); add(pair);
        add(label("Timeframe")); timeframe = new Spinner(this); timeframe.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"1 minute","5 minutes","15 minutes"})); add(timeframe);
        add(label("Recent candle closing prices (oldest to newest, comma separated; ideally 30+)"));
        closes = field("Example: 1.0821,1.0824,1.0822,...","",false); add(closes);
        add(label("Latest candle OHLC"));
        open=field("Open","",true); high=field("High","",true); low=field("Low","",true); close=field("Close","",true);
        add(open); add(high); add(low); add(close);
        Button analyze=button("ANALYZE MARKET"); add(analyze);
        result=new TextView(this); result.setText("WAIT — enter candle data, then analyze."); result.setTextSize(17); result.setTypeface(null,Typeface.BOLD); result.setTextColor(Color.rgb(30,60,100)); result.setPadding(dp(14),dp(14),dp(14),dp(14)); result.setBackgroundColor(Color.WHITE); add(result);
        analyze.setOnClickListener(v -> analyze());
        add(label("Risk calculator"));
        balance=field("Account balance","100",true); risk=field("Risk percentage","1",true); add(balance); add(risk);
        Button calc=button("CALCULATE RISK AMOUNT"); add(calc);
        TextView riskResult=new TextView(this); riskResult.setTextSize(15); add(riskResult);
        calc.setOnClickListener(v -> { try { double b=Double.parseDouble(balance.getText().toString()); double r=Double.parseDouble(risk.getText().toString()); if(b<=0||r<0||r>100) throw new Exception(); riskResult.setText(String.format(Locale.US,"Risk amount: %.2f",b*r/100)); } catch(Exception e){riskResult.setText("Enter a valid balance and risk percentage (0–100).");} });
        add(label("Recent signal history")); history=new TextView(this); history.setTextSize(13); history.setTextColor(Color.DKGRAY); add(history); refreshHistory();
    }
    double ema(List<Double> a, int period) {
        if(a.size()<period) return Double.NaN;
        double k=2.0/(period+1), x=a.get(0);
        for(int i=1;i<a.size();i++) x=a.get(i)*k+x*(1-k);
        return x;
    }
    double rsi(List<Double> a) {
        if(a.size()<15) return Double.NaN;
        double gain=0,loss=0;
        for(int i=a.size()-14;i<a.size();i++){double d=a.get(i)-a.get(i-1); if(d>0)gain+=d;else loss-=d;}
        if(loss==0)return 100;
        return 100-100/(1+gain/loss);
    }
    double[] macd(List<Double> a) {
        if(a.size()<27)return new double[]{Double.NaN,Double.NaN};
        double[] m=new double[a.size()];
        for(int i=0;i<a.size();i++){
            List<Double> part=a.subList(0,i+1);
            m[i]=ema(part,12)-ema(part,26);
        }
        List<Double> tail=new ArrayList<>(); for(double x:m) if(!Double.isNaN(x)) tail.add(x);
        if(tail.size()<9)return new double[]{m[m.length-1],Double.NaN};
        return new double[]{m[m.length-1],ema(tail,9)};
    }
    void analyze() {
        try {
            String[] parts=closes.getText().toString().trim().split("[,\\s]+");
            List<Double> a=new ArrayList<>();
            for(String p:parts) if(!p.isEmpty()) a.add(Double.parseDouble(p));
            if(a.size()<27) throw new Exception("Please enter at least 27 closing prices.");
            double o=Double.parseDouble(open.getText().toString()), h=Double.parseDouble(high.getText().toString());
            double l=Double.parseDouble(low.getText().toString()), c=Double.parseDouble(close.getText().toString());
            if(h<Math.max(o,c)||l>Math.min(o,c)||h<l) throw new Exception("OHLC values do not form a valid candle.");
            a.add(c);
            double e9=ema(a,9), e21=ema(a,21), rv=rsi(a); double[] m=macd(a);
            boolean bull=c>o, trendUp=e9>e21, macdUp=m[0]>m[1];
            int score=(bull?1:-1)+(trendUp?1:-1)+(macdUp?1:-1)+(rv>50&&rv<70?1:(rv<50&&rv>30?-1:0));
            String signal=score>=3?"BUY":score<=-3?"SELL":"WAIT";
            String details=String.format(Locale.US,"%s\n%s • %s\nEMA 9: %.6f | EMA 21: %.6f\nRSI 14: %.1f\nMACD: %.6f / Signal: %.6f\nCandle: %s\nSetup agreement: %d/4\n\nThis is a rule-based estimate, not a verified accuracy rate.",signal,pair.getSelectedItem(),timeframe.getSelectedItem(),e9,e21,rv,m[0],m[1],bull?"Bullish":"Bearish",Math.abs(score));
            result.setText(details);
            String entry=signal+" | "+pair.getSelectedItem()+" | "+timeframe.getSelectedItem()+" | "+new java.text.SimpleDateFormat("MM-dd HH:mm",Locale.getDefault()).format(new Date());
            android.content.SharedPreferences sp=getSharedPreferences("cortex",0);
            String old=sp.getString("history","");
            sp.edit().putString("history",entry+"\n"+old).apply(); refreshHistory();
        } catch(Exception ex) { result.setText("WAIT — "+(ex.getMessage()==null?"Please check your inputs.":ex.getMessage())); }
    }
    void refreshHistory() {
        if(history==null)return;
        String h=getSharedPreferences("cortex",0).getString("history","No analyses yet.");
        String[] lines=h.split("\n"); StringBuilder b=new StringBuilder();
        for(int i=0;i<Math.min(10,lines.length);i++) if(!lines[i].isEmpty())b.append("• ").append(lines[i]).append("\n");
        history.setText(b.toString());
    }
}
