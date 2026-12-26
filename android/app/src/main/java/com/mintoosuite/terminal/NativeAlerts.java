package com.mintoosuite.terminal;

import android.Manifest;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import androidx.core.app.NotificationCompat;
import org.json.JSONArray;
import org.json.JSONObject;

/* Background alerts: runs inside BotService, so they work even if the web page is asleep. */
final class NativeAlerts {
    private static HandlerThread th;
    private static volatile Handler h;
    private static volatile boolean running;
    private static final String SP = "mw_nal";

    static SharedPreferences sp(Context c) { return c.getApplicationContext().getSharedPreferences(SP, Context.MODE_PRIVATE); }

    static void setCfg(Context c, boolean on, boolean hi) { sp(c).edit().putBoolean("on", on).putBoolean("hi", hi).apply(); }

    /* base coin name taken from an alert title such as "🚀 ESPORTS is pumping on Binance" */
    static String key(String title) {
        if (title == null) { return ""; }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("([A-Z0-9]{2,15})(?:USDT)?\\s+(?:is|:)|COIN on [A-Za-z ]+:\\s*([A-Z0-9]{2,15})").matcher(title);
        if (m.find()) { String a = m.group(1) != null ? m.group(1) : m.group(2); return a == null ? "" : a; }
        return "";
    }

    static void jsNotified(Context c, String title) {
        String k = key(title); if (k.isEmpty()) { return; }
        sp(c).edit().putLong("js_" + k, System.currentTimeMillis()).apply();
    }

    static boolean seenRecently(Context c, String title, String who) {
        String k = key(title); if (k.isEmpty()) { return false; }
        return System.currentTimeMillis() - sp(c).getLong(who + "_" + k, 0) < 60 * 60000L;
    }

    /* 3.5: the scanner is LiveFeed (own streams for all five exchanges). This class only starts it, gives it the owner's
 settings and turns its findings into notifications and into signals for MSAATB. Every alert is delivered; there is no "best three" cut any more. */
    static volatile LiveFeed feed;

    static synchronized void start(final Context c0) {
        if (running) { return; }
        running = true;
        final Context c = c0.getApplicationContext();
        final LiveFeed f = new LiveFeed(new LiveFeed.Out() {
            @Override public void alert(boolean up, String ex, String coin, String why, double px, double vol, double mv, char kind, int conf, boolean low, long started, String info) { try { found(c, up, ex, coin, why, px, vol, mv, kind, conf, low, started, info); } catch (Throwable e) { note(c, String.valueOf(e)); } }
            @Override public void back(boolean up, String ex, String coin, double px, double from, int sec) { try { gone(c, up, ex, coin, px, from, sec); } catch (Throwable e) { note(c, String.valueOf(e)); } }
            @Override public void watched(String line) { WebHolder.jsLive("window.__n350&&window.__n350(" + org.json.JSONObject.quote(line) + ")"); }
            @Override public void log(String m) { note(c, m); }
        });
        feed = f; settings(c, f); f.start();
        th = new HandlerThread("mw-nal"); th.start(); final Handler hh = new Handler(th.getLooper()); h = hh;
        hh.postDelayed(new Runnable() { @Override public void run() { try { settings(c, f); } catch (Throwable ignored) { } if (running && hh == h) { hh.postDelayed(this, 5000L); } } }, 5000L);
    }

    static synchronized void stop() {
        running = false;
        try { if (feed != null) { feed.stop(); feed = null; } } catch (Throwable ignored) { }
        try { if (h != null) { h.removeCallbacksAndMessages(null); } if (th != null) { th.quitSafely(); } } catch (Exception ignored) { }
        h = null; th = null;
    }

    static void note(Context c, String m) { try { sp(c).edit().putString("err", m).apply(); } catch (Throwable ignored) { } }

    /* reopen streams that went quiet (phone woke up, network changed, app opened) */
    static void kick() { LiveFeed f = feed; if (f != null) { try { f.kick(4000); } catch (Throwable ignored) { } } }

    private static void settings(Context c, LiveFeed f) {
        SharedPreferences ps = PumpAlert.sp(c); LiveFeed.Cfg g = new LiveFeed.Cfg();
        g.t1 = Math.max(4.0, ps.getFloat("p1", 4f)); g.t3 = Math.max(7.0, ps.getFloat("p3", 7f)); g.t5 = Math.max(10.0, ps.getFloat("p5", 10f)); /* the agreed rule: 4% in 1 min, 7% in 3 min, 10% in 5 min */
        g.floor = ps.getFloat("minVol", 2.5e5f); g.ex = ps.getString("ex", "bmygo");
        /* streams on Wi-Fi; on mobile data the light price list every 5 s, unless the owner chose "always" */
        String m = sp(c).getString("stream", "wifi"); boolean metered = true;
        try { android.net.ConnectivityManager cm = (android.net.ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE); metered = cm == null || cm.isActiveNetworkMetered(); } catch (Throwable ignored) { }
        g.streams = "always".equals(m) || "wifi".equals(m) && !metered;
        f.restMs = g.streams ? 4000 : 5000; f.cfg = g;
    }

    private static void found(Context c, boolean up, String ex, String coin, String why, double px, double vol, double mv, char kind, int conf, boolean low, long started, String info) {
        SharedPreferences ps = PumpAlert.sp(c); long now = System.currentTimeMillis();
        if (c.getSharedPreferences("mw_mode538", Context.MODE_PRIVATE).getBoolean("tradeOff", false)) { return; }
        if (kind != 'E') { synchronized (NativeAlerts.class) { try { JSONArray lg = new JSONArray(ps.getString("log563", "[]")); lg.put(new JSONObject().put("s", coin).put("u", up ? 1 : 0).put("t", now).put("p", px).put("x", ex).put("v", vol).put("lc", low ? 1 : 0).put("cf", conf).put("w", why).put("d", Math.max(0, now - started)).put("k", String.valueOf(kind))); while (lg.length() > 400) { lg.remove(0); } ps.edit().putString("log563", lg.toString()).apply(); } catch (Exception ignore) { } } }
        String arr = new JSONArray(java.util.Arrays.asList(up ? "1" : "0", ex, coin, why, LiveFeed.num(px), String.valueOf(Math.round(vol)), String.valueOf(mv))).toString();
        boolean ring = kind == 'P' && ps.getBoolean("on", true) && (up ? ps.getBoolean("pump", true) : ps.getBoolean("dump", true)) && !quiet(c), fg = WebHolder.isFg();
        /* MSAATB always gets the signal, also with notifications off, in quiet hours and in the background */
        String js = "window.__sig350&&window.__sig350(" + arr + ",'" + kind + "'," + (ring && fg ? 1 : 0) + "," + Math.max(0, now - started) + "," + org.json.JSONObject.quote(info) + ");";
        if (WebHolder.alive()) { WebHolder.js(js); }
        if (!ring || fg) { return; }
        String title = (up ? "🟢 " : "🔴 ") + ex.toUpperCase(java.util.Locale.US) + " · " + coin + (up ? " pumping" : " dumping");
        String body = why + " · now " + LiveFeed.num(px) + " · caught " + Math.max(1, Math.round((now - started) / 1000.0)) + " s after it began · 24h volume $" + String.format(java.util.Locale.US, "%,d", Math.round(vol)) + ". Fast moves reverse fast: use a stop.";
        PumpAlert.fire(c, up, ex + ":" + coin, title, body);
    }
    /* 3.10: the move came back: the same notification says so, without a sound, and the app marks it */
    private static void gone(Context c, boolean up, String ex, String coin, double px, double from, int sec) {
        if (WebHolder.alive()) { WebHolder.js("window.__back310&&window.__back310(" + new JSONArray(java.util.Arrays.asList(up ? "1" : "0", ex, coin, LiveFeed.num(px), String.valueOf(sec))) + ");"); }
        PumpAlert.correct(c, up, ex + ":" + coin, "↩️ " + ex.toUpperCase(java.util.Locale.US) + " · " + coin + (up ? ": the pump came back" : ": the dump came back"), "It rang at " + LiveFeed.num(from) + " and is at " + LiveFeed.num(px) + " after " + sec + " s: a false start. Leave it alone.");
    }
    private static boolean quiet(Context c) {
        SharedPreferences ps = PumpAlert.sp(c); int a = ps.getInt("qs", -1), b = ps.getInt("qe", -1); if (a < 0 || b < 0 || a == b) { return false; }
        java.util.Calendar k = java.util.Calendar.getInstance(); int m = k.get(java.util.Calendar.HOUR_OF_DAY) * 60 + k.get(java.util.Calendar.MINUTE);
        return a < b ? (m >= a && m < b) : (m >= a || m < b);
    }
    static String trim(double p) { return p >= 1 ? String.format(java.util.Locale.US, "%.4f", p) : String.format(java.util.Locale.US, "%.6f", p); }

    private static boolean post(Context c, String base, String title, String body) {
        if (!PumpAlert.exOk(c, "binance")) { return false; } /* 3.4.2: these alerts come from Binance */
        if (c.getSharedPreferences("mw_mode538", Context.MODE_PRIVATE).getBoolean("tradeOff", false)) { return false; } /* mode without trading */
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) { return false; }
        MainActivity.alertChannel(c);
        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        open.putExtra("mw_t", title == null ? "" : title).putExtra("mw_b", body == null ? "" : body).putExtra("mw_k", "BINANCE:" + base);
        PendingIntent pi = PendingIntent.getActivity(c, 3000 + (base.hashCode() & 0x3ff), open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, MainActivity.CHANNEL).setSmallIcon(R.drawable.ic_stat).setContentTitle(title).setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body)).setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).setGroup("mw_alerts").setShowWhen(true).setWhen(System.currentTimeMillis()).setTimeoutAfter(60L * 60L * 1000L).setContentIntent(pi);
        ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).notify("nal_" + base, 500, b.build());
        try { Overlay.show(c, title, body); } catch (Exception ignored) { }
        return true;
    }
}
