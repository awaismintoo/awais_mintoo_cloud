package com.mintoosuite.terminal;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.app.NotificationCompat;

/* pump / dump alert that reaches the owner with the app closed and the phone locked.
 - A full-screen card (green = pumping, red = dumping) over the lock screen when Android allows it (full-screen intent),
 otherwise a high-priority notification that pops on top.
 - Optional loud alarm-stream beep that repeats until Dismiss is tapped, or until the move is over, or 10 minutes pass.
 - Settings come from the app's Alert centre (SharedPreferences "mw_pump545"). */
public class PumpAlert extends BroadcastReceiver {
    static final String P = "mw_pump545", CH = "mw_pump545", STOP = "com.mintoosuite.terminal.PUMP_STOP";
    private static MediaPlayer mp;
    private static android.media.ToneGenerator tg;
    private static Runnable beepTask;
    private static String ringKey = "";
    private static final Handler H = new Handler(Looper.getMainLooper());

    static SharedPreferences sp(Context c) { return c.getApplicationContext().getSharedPreferences(P, Context.MODE_PRIVATE); }

    static void channel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CH, "Pump & dump alerts", NotificationManager.IMPORTANCE_HIGH);
            ch.setSound(null, null); ch.enableVibration(true); ch.setLockscreenVisibility(android.app.Notification.VISIBILITY_PUBLIC);
            ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
    }

    static int fl() { int f = PendingIntent.FLAG_UPDATE_CURRENT; if (Build.VERSION.SDK_INT >= 23) { f |= PendingIntent.FLAG_IMMUTABLE; } return f; }

    /* up = pump, key = "MEXC:ROG" */
    static final java.util.HashMap<String, Long> SEEN626 = new java.util.HashMap<>();
    static volatile String onChart626 = "";
    /* 3.4.2 owner: with real money on, alerts only from the exchanges ticked under Real exchanges › Alerts ("" = all 5) */
    static boolean exOk(Context c, String exName) {
        try { String al = sp(c).getString("alx342", ""); if (al == null || al.isEmpty() || exName == null) { return true; }
            String e = exName.toLowerCase(java.util.Locale.US); String k = e.contains("mexc") ? "mexc" : e.contains("bitget") ? "bitget" : e.contains("bybit") ? "bybit" : e.contains("okx") ? "okx" : e.contains("binance") || e.startsWith("bn") ? "binance" : "";
            return k.isEmpty() || ("," + al + ",").contains("," + k + ","); } catch (Throwable t) { return true; }
    }
    static void fire(Context c0, boolean up, String key, String title, String body) {
        try { if (key != null && key.indexOf(':') > 0 && !key.startsWith("TEST:") && !key.startsWith("JS:") && !exOk(c0, key.substring(0, key.indexOf(':')))) { return; } } catch (Throwable ignored) { }
        Context c = c0.getApplicationContext();
        /* the same coin came three times (Binance, Bitget, Bybit) and alerts came for the coin already open on screen */
        try { String base = key == null ? "" : (key.indexOf(':') >= 0 ? key.substring(key.indexOf(':') + 1) : key).toUpperCase().replace("USDT", "");
            if (WebHolder.isFg() && base.length() > 0 && base.equals(onChart626)) { return; }
            long now = System.currentTimeMillis(); String sk = base + (up ? "+" : "-"); synchronized (SEEN626) { Long last = SEEN626.get(sk); if (last != null && now - last < 180000L) { return; } SEEN626.put(sk, now); } } catch (Throwable ignored) { }
        try {
            channel(c);
            int id = 7000 + (key.hashCode() & 0x3ff);
            Intent card = new Intent(c, PumpActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_USER_ACTION)
                    .putExtra("up", up).putExtra("k", key).putExtra("t", title).putExtra("b", body);
            PendingIntent full = PendingIntent.getActivity(c, id, card, fl());
            Intent stop = new Intent(c, PumpAlert.class).setAction(STOP).putExtra("k", key);
            PendingIntent ps = PendingIntent.getBroadcast(c, id + 1, stop, fl());
            Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra("mw_t", title).putExtra("mw_b", body).putExtra("mw_k", key);
            PendingIntent po = PendingIntent.getActivity(c, id + 2, open, fl());
            NotificationCompat.Builder b = new NotificationCompat.Builder(c, CH).setSmallIcon(R.drawable.ic_stat).setContentTitle(title).setContentText(body)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(body)).setPriority(NotificationCompat.PRIORITY_MAX).setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setColor(up ? 0xFF16A34A : 0xFFDC2626).setColorized(true).setVisibility(NotificationCompat.VISIBILITY_PUBLIC).setAutoCancel(true)
                    .setContentIntent(po).addAction(0, "Dismiss", ps).addAction(0, "Open chart", po).setDeleteIntent(ps).addExtras(keyOf(key)).setTimeoutAfter(60L * 60000L).setOnlyAlertOnce(true);
            if (sp(c).getBoolean("full", true)) { b.setFullScreenIntent(full, true); }
            ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).notify("pump545", id, b.build());
            /* lock screen gave only the beep: when the phone is locked or the screen is off, open the big card directly (allowed when "Display over other apps" is on) */
            try { if (sp(c).getBoolean("full", true)) { android.app.KeyguardManager km = (android.app.KeyguardManager) c.getSystemService(Context.KEYGUARD_SERVICE); android.os.PowerManager pm = (android.os.PowerManager) c.getSystemService(Context.POWER_SERVICE);
                boolean locked = (km != null && km.isKeyguardLocked()) || (pm != null && !pm.isInteractive());
                boolean may = Build.VERSION.SDK_INT < 23 || android.provider.Settings.canDrawOverlays(c);
                String res = "skipped"; if (locked && may) { try { c.startActivity(card); res = "opened"; } catch (Throwable e) { res = "error " + e.getClass().getSimpleName(); } }
                boolean fsOk = true; try { if (Build.VERSION.SDK_INT >= 34) { fsOk = ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).canUseFullScreenIntent(); } } catch (Throwable ignored) { }
                diag(c, "locked=" + locked + " overlay=" + may + " fullscreen=" + fsOk + " card=" + res); } else { diag(c, "card off: Full-screen alarm is switched off in Settings"); } } catch (Throwable e) { diag(c, "card error " + e.getClass().getSimpleName()); }
            /* beeps with nothing on screen: never beep when the phone blocks the notification (then there is nothing to tap to stop it) */
            boolean shown678 = true; try { shown678 = androidx.core.app.NotificationManagerCompat.from(c).areNotificationsEnabled(); if (shown678 && Build.VERSION.SDK_INT >= 26) { android.app.NotificationChannel ch = ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).getNotificationChannel(CH); if (ch != null && ch.getImportance() == NotificationManager.IMPORTANCE_NONE) { shown678 = false; } } } catch (Throwable ignored) { }
            sp(c).edit().putBoolean("blocked678", !shown678).apply();
            if (shown678 && sp(c).getBoolean("beep", true)) { ring(c, key); }
        } catch (Throwable ignored) { }
    }

    static Bundle keyOf(String k) { Bundle b = new Bundle(); b.putString("mwk", k); return b; }
    /* 3.10: puts a shown alert right: same place, no sound; its own beep stops. When he already swiped it away nothing appears again */
    static void correct(Context c0, boolean up, final String key, String title, String body) {
        try { Context c = c0.getApplicationContext(); int id = 7000 + (key.hashCode() & 0x3ff); if (key.equals(ringKey)) { stopRing(); }
            H.post(new Runnable() { @Override public void run() { try { PumpActivity a = PumpActivity.card == null ? null : PumpActivity.card.get(); if (a != null && key.equals(a.key)) { a.finish(); } } catch (Throwable ignored) { } } }); /* the big card on the lock screen goes too */
            if (Build.VERSION.SDK_INT < 23) { return; } NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE); boolean here = false;
            for (android.service.notification.StatusBarNotification n : nm.getActiveNotifications()) { if ("pump545".equals(n.getTag()) && n.getId() == id && key.equals(n.getNotification().extras.getString("mwk"))) { here = true; } } if (!here) { return; }
            Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("mw_t", title).putExtra("mw_b", body).putExtra("mw_k", key);
            nm.notify("pump545", id, new NotificationCompat.Builder(c, CH).setSmallIcon(R.drawable.ic_stat).setContentTitle(title).setContentText(body).setStyle(new NotificationCompat.BigTextStyle().bigText(body)).setPriority(NotificationCompat.PRIORITY_MAX)
                    .setColor(0xFF64748B).setAutoCancel(true).setOnlyAlertOnce(true).addExtras(keyOf(key)).setContentIntent(PendingIntent.getActivity(c, id + 2, open, fl())).setTimeoutAfter(20L * 60000L).build());
        } catch (Throwable ignored) { }
    }

    /* Diagnostics for the lock-screen card: the last attempts, shown in the error report */
    static void diag(Context c, String line) {
        try { SharedPreferences p = sp(c); String v = new java.text.SimpleDateFormat("MM-dd HH:mm:ss", java.util.Locale.US).format(new java.util.Date()) + " " + line + "\n" + p.getString("diag", ""); if (v.length() > 1500) { v = v.substring(0, 1500); } p.edit().putString("diag", v).apply(); } catch (Throwable ignored) { }
    }
    static Runnable watch691 = null;
    static boolean anyLeft(Context c) {
        try { if (Build.VERSION.SDK_INT < 23) { return true; } for (android.service.notification.StatusBarNotification n : ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).getActiveNotifications()) { if ("pump545".equals(n.getTag())) { return true; } } return false; } catch (Throwable e) { return true; }
    }
    /* the beep went on after the notification was swiped away: while ringing, check every second that the notification is still there */
    static void watch(final Context c, final String key) {
        try {
            if (key == null || "fg".equals(key) || Build.VERSION.SDK_INT < 23) { return; }
            final int id = 7000 + (key.hashCode() & 0x3ff);
            if (watch691 != null) { H.removeCallbacks(watch691); }
            watch691 = new Runnable() { @Override public void run() {
                try {
                    if (mp == null && tg == null) { return; }
                    if (!anyLeft(c)) { stopRing(); return; } /* the beep stops only when no pump / dump notification is left (swiped one by one or Clear all) */
                } catch (Throwable ignored) { }
                H.postDelayed(this, 1000);
            } };
            H.postDelayed(watch691, 1500);
        } catch (Throwable ignored) { }
    }

    static synchronized void ring(final Context c, String key) {
        try {
            ringKey = key;
            if (mp != null || tg != null) { watch(c, key); return; }
            watch(c, key);
            String tone = sp(c).getString("tone", "beep");
            if ("beep".equals(tone) || "siren".equals(tone)) {
                /* a real loud beep (or siren) on the alarm volume, repeating, instead of a ringtone */
                final boolean siren = "siren".equals(tone);
                tg = new android.media.ToneGenerator(sp(c).getBoolean("loud", true) ? android.media.AudioManager.STREAM_ALARM : android.media.AudioManager.STREAM_NOTIFICATION, 100);
                final boolean loop = true; /* repeat until swiped / dismissed (90 s max) */ /*beep no longer rings on and on by default */
                beepTask = new Runnable() { int n = 0; @Override public void run() { try { if (tg == null) { return; } tg.startTone(siren ? android.media.ToneGenerator.TONE_CDMA_HIGH_L : android.media.ToneGenerator.TONE_PROP_BEEP2, siren ? 900 : 400); n++; if (loop || n < 3) { H.postDelayed(this, siren ? 1100 : 900); } else { stopRing(); } } catch (Throwable e) { } } };
                H.post(beepTask);
                H.postDelayed(new Runnable() { @Override public void run() { stopRing(); } }, 1800000L); /* beep until the notification is swiped away or the move dies down (safety cap 10 min) */ /* beep went on for minutes; it now stops after 20 s at most */
                return;
            }
            Uri u = RingtoneManager.getDefaultUri("notif".equals(sp(c).getString("tone", "beep")) ? RingtoneManager.TYPE_NOTIFICATION : RingtoneManager.TYPE_ALARM);
            if (u == null) { u = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION); }
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(sp(c).getBoolean("loud", true) ? AudioAttributes.USAGE_ALARM : AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
            mp.setDataSource(c, u);
            mp.setLooping(true);
            mp.prepare(); mp.start();
            H.postDelayed(new Runnable() { @Override public void run() { stopRing(); } }, 1800000L); /* beep until the notification is swiped away or the move dies down (safety cap 10 min) */ /* beep went on for minutes; it now stops after 20 s at most */
        } catch (Throwable e) { stopRing(); }
    }

    static synchronized void stopRing() {
        try { if (mp != null) { mp.stop(); mp.release(); } } catch (Throwable ignored) { }
        try { if (beepTask != null) { H.removeCallbacks(beepTask); } if (tg != null) { tg.stopTone(); tg.release(); } } catch (Throwable ignored) { }
        mp = null; tg = null; beepTask = null; ringKey = ""; try { if (watch691 != null) { H.removeCallbacks(watch691); watch691 = null; } } catch (Throwable ignored) { }
    }

    /* the scanner calls this when a coin's move has faded, so the beep stops by itself */
    static void moveOver(String key) { if (key != null && key.equals(ringKey)) { stopRing(); } }

    @Override
    public void onReceive(Context c, Intent in) {
        if (in != null && STOP.equals(in.getAction())) {
            try { String k = in.getStringExtra("k"); ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel("pump545", 7000 + ((k == null ? "" : k).hashCode() & 0x3ff)); } catch (Throwable ignored) { }
            final Context cc = c.getApplicationContext(); /* one swipe of several keeps the beep; it stops when none is left */
            H.postDelayed(new Runnable() { @Override public void run() { if (!anyLeft(cc)) { stopRing(); } } }, 400);
        }
    }

    /* full-screen card over the lock screen */
    public static class PumpActivity extends Activity {
        static java.lang.ref.WeakReference<PumpActivity> card = null; String key = "";
        @Override
        protected void onCreate(Bundle s) {
            super.onCreate(s);
            if (Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(true); }
            else { getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON); }
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            final Intent in = getIntent(); final boolean up = in.getBooleanExtra("up", true); final String k = in.getStringExtra("k"); key = k == null ? "" : k; card = new java.lang.ref.WeakReference<PumpActivity>(this);
            String t = in.getStringExtra("t"), b = in.getStringExtra("b");
            float d = getResources().getDisplayMetrics().density;
            LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setGravity(Gravity.CENTER); root.setBackgroundColor(0xF0101418);
            int pad = (int) (22 * d); root.setPadding(pad, pad, pad, pad);
            LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(pad, pad, pad, pad);
            GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, up ? new int[]{0xFF14532D, 0xFF16A34A} : new int[]{0xFF7F1D1D, 0xFFDC2626});
            g.setCornerRadius(28 * d); g.setStroke((int) (2 * d), up ? 0xFF86EFAC : 0xFFFCA5A5); box.setBackground(g);
            TextView tag = tv(up ? "▲ PUMPING" : "▼ DUMPING", 15, true, up ? 0xFFBBF7D0 : 0xFFFECACA);
            TextView tt = tv(t == null ? "" : t, 26, true, Color.WHITE);
            TextView bb = tv(b == null ? "" : b, 16, false, 0xF2FFFFFF);
            box.addView(tag); box.addView(tt); box.addView(bb);
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setPadding(0, (int) (18 * d), 0, 0);
            TextView dis = btn("Dismiss", 0xFFFFFFFF, up ? 0xFF14532D : 0xFF7F1D1D, d), op = btn("Open chart", 0x33FFFFFF, Color.WHITE, d);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, (int) (54 * d), 1f); lp.setMarginEnd((int) (10 * d));
            row.addView(dis, lp); row.addView(op, new LinearLayout.LayoutParams(0, (int) (54 * d), 1f)); box.addView(row);
            root.addView(box, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            setContentView(root);
            root.postDelayed(() -> { try { stopRing(); finish(); } catch (Throwable ignored) { } }, 1800000L); /* lock-screen card stays 10 min (move still running), notification stays up to 60 min or until tapped; the lock-screen card stayed until dismissed; it now goes by itself after 45 s (the notification stays in the panel) */
            dis.setOnClickListener(v -> { stopRing(); cancel(k); finish(); });
            op.setOnClickListener(v -> { stopRing(); cancel(k); Intent o = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("mw_t", in.getStringExtra("t")).putExtra("mw_b", in.getStringExtra("b")).putExtra("mw_k", in.getStringExtra("k")); startActivity(o); finish(); });
        }
        void cancel(String k) { try { ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).cancel("pump545", 7000 + ((k == null ? "" : k).hashCode() & 0x3ff)); } catch (Throwable ignored) { } }
        TextView tv(String s, int sz, boolean bold, int col) { TextView v = new TextView(this); v.setText(s); v.setTextSize(sz); v.setTextColor(col); if (bold) { v.setTypeface(Typeface.DEFAULT_BOLD); } v.setPadding(0, 6, 0, 6); return v; }
        TextView btn(String s, int bg, int fg, float d) { TextView v = tv(s, 17, true, fg); v.setGravity(Gravity.CENTER); GradientDrawable g = new GradientDrawable(); g.setColor(bg); g.setCornerRadius(18 * d); v.setBackground(g); return v; }
    }
}
