package com.mano.json;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0A1220"), CARD = Color.parseColor("#14233D"), YL = Color.parseColor("#FACC15"), TXT = Color.parseColor("#EAF1FF"), SUB = Color.parseColor("#8DA2C4"), GRN = Color.parseColor("#4ADE80"), RED = Color.parseColor("#F87171");
    EditText in; TextView info; ClipboardManager cb;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); cb = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("{ } منسّق JSON", 28, YL, true)); c.addView(tv("الصق JSON ونسّقه أو تحقق منه أو اضغطه", 14, SUB, false));
        in = new EditText(this); in.setHint("{\"name\": \"mano\"}"); in.setHintTextColor(SUB); in.setTextColor(TXT); in.setTypeface(Typeface.MONOSPACE); in.setTextSize(13); in.setMinLines(10); in.setGravity(Gravity.START | Gravity.TOP);
        in.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); in.setBackground(bg(CARD, 14)); in.setPadding(dp(12), dp(12), dp(12), dp(12)); in.setHorizontallyScrolling(false); c.addView(in, lp(14));
        HorizontalScrollView hs = new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false); LinearLayout r = new LinearLayout(this); hs.addView(r);
        String[] n = {"✨ نسّق", "📦 اضغط", "🔤 رتّب المفاتيح", "✔️ تحقق", "📋 الصق", "📄 انسخ", "🗑️ مسح"};
        for (int i = 0; i < n.length; i++) { final int k = i; TextView t = tv(n[i], 14, k == 0 ? Color.BLACK : TXT, true); t.setSingleLine(true); t.setPadding(dp(16), dp(10), dp(16), dp(10)); t.setBackground(bg(k == 0 ? YL : CARD, 14)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(8)); t.setOnClickListener(v -> act(k)); r.addView(t, p); }
        c.addView(hs, lp(10)); info = tv("", 14, SUB, true); c.addView(info, lp(12)); setContentView(sv);
    }

    Object parse(String s) throws JSONException { s = s.trim(); if (s.isEmpty()) throw new JSONException("النص فارغ"); Object o = new JSONTokener(s).nextValue(); JSONTokener t = new JSONTokener(s); t.nextValue(); if (t.more() && t.nextClean() != 0) throw new JSONException("نص زائد بعد نهاية JSON"); return o; }
    Object sort(Object o) throws JSONException {
        if (o instanceof JSONObject) { JSONObject j = (JSONObject) o, out = new JSONObject(); List<String> ks = new ArrayList<>(); for (Iterator<String> it = j.keys(); it.hasNext();) ks.add(it.next()); Collections.sort(ks); for (String k : ks) out.put(k, sort(j.get(k))); return out; }
        if (o instanceof JSONArray) { JSONArray a = (JSONArray) o, out = new JSONArray(); for (int i = 0; i < a.length(); i++) out.put(sort(a.get(i))); return out; } return o;
    }
    int[] stats(Object o) { int[] s = {0, 0}; walk(o, 1, s); return s; }
    void walk(Object o, int d, int[] s) { s[1] = Math.max(s[1], d);
        if (o instanceof JSONObject) { JSONObject j = (JSONObject) o; s[0] += j.length(); for (Iterator<String> it = j.keys(); it.hasNext();) walk(j.opt(it.next()), d + 1, s); }
        else if (o instanceof JSONArray) { JSONArray a = (JSONArray) o; for (int i = 0; i < a.length(); i++) walk(a.opt(i), d + 1, s); } }
    String str(Object o, int ind) throws JSONException { return o instanceof JSONObject ? (ind > 0 ? ((JSONObject) o).toString(ind) : o.toString()) : o instanceof JSONArray ? (ind > 0 ? ((JSONArray) o).toString(ind) : o.toString()) : String.valueOf(o); }
    void ok(String m) { info.setTextColor(GRN); info.setText(m); }
    void err(String m) { info.setTextColor(RED); info.setText("⚠️ " + m); }

    void act(int k) {
        try {
            String s = in.getText().toString();
            if (k == 4) { ClipData d = cb.getPrimaryClip(); if (d != null && d.getItemCount() > 0 && d.getItemAt(0).getText() != null) { in.setText(d.getItemAt(0).getText()); ok("تم اللصق"); } else err("الحافظة فاضية"); return; }
            if (k == 5) { cb.setPrimaryClip(ClipData.newPlainText("json", s)); ok("تم النسخ"); return; }
            if (k == 6) { in.setText(""); info.setText(""); return; }
            Object o = parse(s); int[] st = stats(o); String meta = "✅ JSON سليم  •  " + st[0] + " مفتاح  •  عمق " + st[1] + "  •  " + s.length() + " حرف";
            if (k == 0) { in.setText(str(o, 2)); ok(meta); } else if (k == 1) { in.setText(str(o, 0)); ok(meta); } else if (k == 2) { in.setText(str(sort(o), 2)); ok(meta + "  •  رُتّبت المفاتيح"); } else ok(meta);
        } catch (JSONException e) { err("JSON غير صحيح: " + e.getMessage()); }
    }
}
