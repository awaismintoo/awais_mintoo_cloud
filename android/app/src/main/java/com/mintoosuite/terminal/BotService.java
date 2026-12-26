package com.mintoosuite.terminal;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

/* foreground service. Keeps the app process (and its live prices, alerts and bot) alive with a permanent notification.
 Swiping the notification away re-posts it. The only ways to stop it are the Stop button, the switch inside the app, or Force stop in Android settings. */
public class BotService extends Service {
    static final String CH = "mintoo_bg";
    static final int NID = 7001;
    static final String A_REPOST = "com.mintoosuite.terminal.REPOST";
    static final String A_PAUSE = "com.mintoosuite.terminal.PAUSE";
    static final String A_STOP = "com.mintoosuite.terminal.STOP";
    private PowerManager.WakeLock wl;
    private android.net.wifi.WifiManager.WifiLock wfl; /* 3.3.6: keeps Wi-Fi awake while live, so the price feed is not dropped when the screen is off */
    private final android.os.Handler beat = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable secRun = new Runnable() { @Override public void run() { try { if (keep(BotService.this)) { WebHolder.beat(); } } catch (Throwable ignored) { } beat.postDelayed(this, 1000L); } }; /* 3.8.3: the page's clock in the background */
    private final Runnable beatRun = new Runnable() {
        @Override
        public void run() {
            try { if (keep(BotService.this)) { WebHolder.keepAlive(); } } catch (Exception ignored) { } /*alerts-only mode does not wake the page, so no bot trades while bots are stopped */
            try { if (wl != null && wl.isHeld()) { wl.acquire(30L * 60L * 1000L); } } catch (Exception ignored) { }
            beat.postDelayed(this, live(BotService.this) ? 15000L : 45000L);
        }
    };


    static void wd804(Context c) { wdAt(c, 240000L); }

    static void wdAt(Context c, long in) {
        android.app.AlarmManager am = (android.app.AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) { return; }
        Intent i = new Intent(c, BotService.class).setAction("com.mintoosuite.terminal.WD");
        int fl = android.app.PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? android.app.PendingIntent.FLAG_IMMUTABLE : 0);
        android.app.PendingIntent pi = Build.VERSION.SDK_INT >= 26 ? android.app.PendingIntent.getForegroundService(c, 804, i, fl) : android.app.PendingIntent.getService(c, 804, i, fl);
        long at = System.currentTimeMillis() + in;
        boolean exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
        if (Build.VERSION.SDK_INT >= 23) {
            if (exact) { am.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, at, pi); } else { am.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, at, pi); }
        } else { am.set(android.app.AlarmManager.RTC_WAKEUP, at, pi); }
    }

    /* 3.5: during an update nothing may wake the app; this alarm restarted the service while Android was installing, and the install hung */
    static void wdOff(Context c) {
        try {
            android.app.AlarmManager am = (android.app.AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            Intent i = new Intent(c, BotService.class).setAction("com.mintoosuite.terminal.WD");
            int fl = android.app.PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? android.app.PendingIntent.FLAG_IMMUTABLE : 0);
            android.app.PendingIntent pi = Build.VERSION.SDK_INT >= 26 ? android.app.PendingIntent.getForegroundService(c, 804, i, fl) : android.app.PendingIntent.getService(c, 804, i, fl);
            if (am != null) { am.cancel(pi); } pi.cancel();
        } catch (Throwable ignored) { }
    }

    static SharedPreferences sp(Context c) { return c.getApplicationContext().getSharedPreferences("mw_svc", Context.MODE_PRIVATE); }

    static boolean isOn(Context c) { return sp(c).getBoolean("on", false); }
    /* 2.7.1: "keep prices live in background" keeps the page and its price feed running while the app is minimised (needs this notice; uses some battery) */
    static boolean live(Context c) { return sp(c).getBoolean("live", true); } /* 3.3.6: always connected by default (live prices + MSAATB keep running when minimised or swiped away) */
    static boolean keep(Context c) { return isOn(c) || live(c); }
    static void setLive(Context c, boolean on) {
        sp(c).edit().putBoolean("live", on).apply();
        if (on) { Intent i = new Intent(c, BotService.class); if (Build.VERSION.SDK_INT >= 26) { c.startForegroundService(i); } else { c.startService(i); } }
    }

    static void start(Context c) {
        sp(c).edit().putBoolean("on", true).putBoolean("wasOn", true).apply();
        Intent i = new Intent(c, BotService.class);
        if (Build.VERSION.SDK_INT >= 26) { c.startForegroundService(i); } else { c.startService(i); }
    }

    static void stop(Context c) {
        sp(c).edit().putBoolean("on", false).apply();
        /* 3.10: "Prices live in the background" is a switch of its own: the service stays for it */
        if (live(c)) { try { ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(NID, build(c)); } catch (Throwable ignored) { } return; }
        c.stopService(new Intent(c, BotService.class));
    }

    static void update(Context c, String title, String text, boolean paused, boolean wake) {
        sp(c).edit().putString("title", title).putString("text", text).putBoolean("paused", paused).putBoolean("wake", wake).apply();
        if (isOn(c)) {
            try {
                NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
                nm.notify(NID, build(c));
            } catch (Exception ignored) { }
        }
    }

    static void ensureChannel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel(CH, "Background run (always on)", NotificationManager.IMPORTANCE_LOW);
            ch.setDescription("Shows that MintooSuite is running in the background: live prices, alerts and the bot.");
            ch.setShowBadge(false);
            nm.createNotificationChannel(ch);
        }
    }

    static Notification build(Context c) {
        SharedPreferences p = sp(c);
        String title = p.getString("title", "MintooSuite is running");
        String text = p.getString("text", "Live prices and alerts are active");
        boolean paused = p.getBoolean("paused", false);
        boolean quiet = !isOn(c); /* bots off, only pump / dump alerts running: a silent, minimized notice (no status-bar icon); Android needs one to keep alerts running */
        if (quiet && Build.VERSION.SDK_INT >= 26) { try { NotificationManager nm0 = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE); if (nm0.getNotificationChannel("mw_quiet692") == null) { android.app.NotificationChannel q = new android.app.NotificationChannel("mw_quiet692", "Alerts running (silent)", NotificationManager.IMPORTANCE_MIN); q.setShowBadge(false); q.setSound(null, null); nm0.createNotificationChannel(q); } } catch (Throwable ignored) { } }
        if (quiet) { title = "MintooSuite"; text = live(c) ? "Prices live in background · tap to open" : "Tap to open"; } /* neutral notice; the explanation lives in help, the start guide and the AI helper */
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, quiet ? "mw_quiet692" : CH) : new Notification.Builder(c);
        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(c, 10, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent repostPi = PendingIntent.getService(c, 11, new Intent(c, BotService.class).setAction(A_REPOST), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent pausePi = PendingIntent.getService(c, 12, new Intent(c, BotService.class).setAction(A_PAUSE), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent stopPi = PendingIntent.getService(c, 13, new Intent(c, BotService.class).setAction(A_STOP), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        b.setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setOngoing(true)
                .setGroup("mw_running") /* own group, so Android never folds the alerts under this fixed notice (that greyed out "Clear") */
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setCategory(Notification.CATEGORY_SERVICE)
                .setContentIntent(openPi)
                .setDeleteIntent(repostPi)
                ;
        if (!quiet) { b.addAction(R.drawable.ic_stat, paused ? "Resume bot" : "Pause bot", pausePi).addAction(R.drawable.ic_stat, "Stop bots", stopPi); }
        if (Build.VERSION.SDK_INT < 26) { b.setPriority(Notification.PRIORITY_LOW); }
        return b.build();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ensureChannel(this);
        MainActivity.alertChannel(this);
        try { show(); } catch (Exception ignored) { }
        try { if (keep(this)) { WebHolder.get(this); } } catch (Exception ignored) { } /*alerts-only mode never starts the page (no bot trades while bots are off) */
    }

    private void show() {
        Notification n = build(this);
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NID, n);
        }
    }

    private void wake(boolean on) {
        try {
            if (on) {
                if (wl == null) {
                    PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                    wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MintooSuite:bot");
                    wl.setReferenceCounted(false);
                }
                wl.acquire(30L * 60L * 1000L);
                try { if (wfl == null) { android.net.wifi.WifiManager wm = (android.net.wifi.WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE); if (wm != null) { wfl = wm.createWifiLock(Build.VERSION.SDK_INT >= 34 ? android.net.wifi.WifiManager.WIFI_MODE_FULL_LOW_LATENCY : android.net.wifi.WifiManager.WIFI_MODE_FULL_HIGH_PERF, "MintooSuite:live"); wfl.setReferenceCounted(false); } } if (wfl != null && !wfl.isHeld()) { wfl.acquire(); } } catch (Throwable ignored) { }
            } else {
                if (wl != null && wl.isHeld()) { wl.release(); }
                try { if (wfl != null && wfl.isHeld()) { wfl.release(); } } catch (Throwable ignored) { }
            }
        } catch (Exception ignored) { }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String a = intent == null ? null : intent.getAction();
        try { long ua = sp(this).getLong("updAt", 0); if (ua > 0 && System.currentTimeMillis() - ua < 300000) { stopSelf(); return START_NOT_STICKY; } } catch (Throwable ignored) { } /* 1.2.2 owner (install hung at "Installing..." twice): Android restarted this service while the update was being installed, which held the install; during an update it stays off until the new version starts it */
        if (A_STOP.equals(a)) {
            /* Stop bots really stops (needed for updates); MSAATB's own on/off is kept, so it carries on when the app is opened again */
            sp(this).edit().putBoolean("on", false).putBoolean("wasOn", false).apply(); /*bots you stopped stay stopped after an update */
            WebHolder.js("try{var _a=window.__autobot&&window.__autobot.D&&window.__autobot.D();var _on=_a&&_a.on;window.__mwSvcCmd&&window.__mwSvcCmd('svcoff');if(_on){window.__autobot.D().on=1;}}catch(e){}");
            if (!live(this)) { wake(false); }
            boolean alerts689 = false; try { alerts689 = PumpAlert.sp(this).getBoolean("on", false); } catch (Throwable ignored) { }
            if (alerts689 || live(this)) { /* Stop bots stopped the pump / dump lock-screen alerts too; bots stop, alerts keep running */
                try { sp(this).edit().putString("title", "MintooSuite").putString("text", "Tap to open").putBoolean("paused", false).apply(); ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).notify(NID, build(this)); } catch (Throwable ignored) { }
                return START_STICKY;
            }
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }
        if ("com.mintoosuite.terminal.ALERTS".equals(a)) { try { sp(this).edit().putString("title", "MintooSuite").putString("text", "Tap to open").apply(); } catch (Throwable ignored) { } }
        if (A_PAUSE.equals(a)) {
            boolean now = !sp(this).getBoolean("paused", false);
            sp(this).edit().putBoolean("paused", now).apply();
            WebHolder.js("window.__mwSvcCmd&&window.__mwSvcCmd('" + (now ? "pause" : "resume") + "');");
        }
        show();
        try { NativeAlerts.start(this); } catch (Exception ignored) { }
        beat.removeCallbacks(beatRun); beat.post(beatRun); beat.removeCallbacks(secRun); beat.post(secRun);
        wake(sp(this).getBoolean("wake", false) || live(this));
        if (keep(this)) { try { WebHolder.get(this); } catch (Exception ignored) { } }
        try { if (keep(this)) { wd804(this); } } catch (Throwable ignored) { } /* 3.4.3: an alarm wakes the service every 4 min even in Doze or Samsung sleep, so prices and MSAATB never stop */
        return START_STICKY;
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        try { getSharedPreferences("mw_open", 0).edit().remove("u38").putBoolean("closed", true).apply(); } catch (Exception ignored) { } /* 3.3.6 owner: swiping the app away from recent apps closes it, so the next open starts on Home (prices and MSAATB keep running in the background) */
        try { show(); } catch (Exception ignored) { }
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public void onDestroy() {
        beat.removeCallbacks(beatRun); beat.removeCallbacks(secRun);
        wake(false);
        if (!keep(this)) {
            try { NativeAlerts.stop(); } catch (Exception ignored) { }
            WebHolder.js("window.__mwSvcCmd&&window.__mwSvcCmd('svcoff');");
            if (MainActivity.cur == null) { WebHolder.destroy(); }
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
