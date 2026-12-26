package com.mintoosuite.terminal;

import android.Manifest;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.PowerManager;
import android.webkit.JavascriptInterface;

import androidx.biometric.BiometricManager;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

/* everything the web page may ask the phone to do. Every call needs the secret token that only this page receives. */
final class Bridge {
    private final Context ctx;
    private int nid = 1;

    Bridge(Context c) { ctx = c.getApplicationContext(); }

    /* 3.2.0: instant start. The page tells us when the real Home is on screen, and asks us to keep a picture of Home for the next start. */
    @android.webkit.JavascriptInterface
    public void homeReady() { try { MainActivity.hideSnap(); } catch (Throwable ignored) { } }

    @android.webkit.JavascriptInterface
    public void snapHome(String tok) { if (!ok(tok)) { return; }
        new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() { @Override public void run() {
            try {
                if (MainActivity.snapView != null) { return; }
                android.webkit.WebView w = WebHolder.get(ctx);
                int wd = w.getWidth(), ht = w.getHeight();
                if (wd < 50 || ht < 50) { return; }
                final android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(wd, ht, android.graphics.Bitmap.Config.RGB_565);
                w.draw(new android.graphics.Canvas(bm));
                new Thread(new Runnable() { @Override public void run() {
                    try {
                        java.io.File tmp = new java.io.File(ctx.getFilesDir(), "home_snap.tmp");
                        java.io.FileOutputStream fo = new java.io.FileOutputStream(tmp);
                        bm.compress(android.graphics.Bitmap.CompressFormat.JPEG, 82, fo);
                        fo.close(); bm.recycle();
                        tmp.renameTo(new java.io.File(ctx.getFilesDir(), "home_snap.jpg"));
                    } catch (Throwable ignored) { }
                } }).start();
            } catch (Throwable ignored) { }
        } });
    }


    private boolean ok(String tok) { return tok != null && tok.equals(WebHolder.TOKEN); }

    /* 3.8.2: a short buzz the page can ask for (the web version of it is silent without a fresh tap) */
    @JavascriptInterface
    public boolean haptic(String tok, int ms) {
        if (!ok(tok)) { return false; }
        try {
            android.os.Vibrator v = (android.os.Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) { return false; }
            long t = Math.max(10, Math.min(300, ms));
            if (android.os.Build.VERSION.SDK_INT >= 26) { v.vibrate(android.os.VibrationEffect.createOneShot(t, android.os.VibrationEffect.DEFAULT_AMPLITUDE)); }
            else { v.vibrate(t); }
            return true;
        } catch (Throwable e) { return false; }
    }

    /* ----- why the page was last restarted (read once, then cleared) ----- */
    @JavascriptInterface
    public String lastRestart(String tok) {
        if (!ok(tok)) { return ""; }
        try {
            android.content.SharedPreferences sp = ctx.getSharedPreferences("mw_why", 0);
            String v = sp.getString("w", "");
            if (v != null && v.length() > 0) { sp.edit().remove("w").apply(); }
            if ((v == null || v.length() == 0) && android.os.Build.VERSION.SDK_INT >= 30) {
                /* ask Android itself why the app process last ended (low memory, native crash, killed...) */
                try {
                    android.app.ActivityManager am = (android.app.ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
                    java.util.List<android.app.ApplicationExitInfo> xl = am.getHistoricalProcessExitReasons(ctx.getPackageName(), 0, 3);
                    if (xl != null && !xl.isEmpty()) {
                        android.app.ApplicationExitInfo xi = xl.get(0);
                        if (xi.getTimestamp() > sp.getLong("xt", 0L)) {
                            sp.edit().putLong("xt", xi.getTimestamp()).apply();
                            String[] nm = {"unknown", "app exited itself", "killed by a signal", "LOW MEMORY (Android closed it)", "app crashed", "NATIVE CRASH", "app not responding", "start-up failed", "permission change", "too many resources", "user closed it", "user stopped it", "dependency died", "other", "frozen by Android", "package state change", "package updated"};
                            int rs = xi.getReason();
                            v = "x|" + (rs >= 0 && rs < nm.length ? nm[rs] : "code " + rs) + " - " + xi.getDescription() + " (memory use about " + (xi.getPss() / 1024) + " MB)";
                        }
                    }
                } catch (Throwable e2) { }
            }
            return v == null ? "" : v;
        } catch (Throwable e) { return ""; }
    }

    /* ----- experimental native chart: the page gives it data and a place on the screen ----- */
    @JavascriptInterface
    public void nchartPlace(String tok, int x, int y, int w, int h) { if (ok(tok)) { NativeChart.place(x, y, w, h); } }

    @JavascriptInterface
    public void nchartData(String tok, String json, String label) { if (ok(tok)) { NativeChart.data(json, label == null ? "" : label); } }

    @JavascriptInterface
    public void nchartHide(String tok) { if (ok(tok)) { NativeChart.hide(); } }

    /* ----- home-screen widget text: the page saves one short line; the widget shows it ----- */
    @JavascriptInterface
    public void widgetSet(String tok, String text) {
        if (!ok(tok) || text == null) { return; }
        try {
            String t = text.length() > 160 ? text.substring(0, 160) : text;
            ctx.getSharedPreferences("mw_widget", Context.MODE_PRIVATE).edit().putString("text", t).apply();
            MwWidget.refresh(ctx);
        } catch (Throwable e) { }
    }

    /* ----- "My city" widget (weather, date with Hijri, next event) ----- */
    @JavascriptInterface
    public void lifeSet(String tok, String l1, String l2, String l3) { if (ok(tok)) { LifeWidget.save(ctx, l1, l2, l3); } }

    @JavascriptInterface
    public String lifePin(String tok) { return ok(tok) ? LifeWidget.pin(ctx) : "no"; }

    /* ----- 🕋 Qibla and 📍 Location & altitude widgets, and the air-pressure sensor for the altimeter ----- */
    @JavascriptInterface
    public void toolSet(String tok, String which, String l1, String l2, String l3) { if (ok(tok)) { ToolWidget.save(ctx, which, l1, l2, l3); } }

    @JavascriptInterface
    public String toolPin(String tok, String which) { return ok(tok) ? ToolWidget.pin(ctx, which) : "no"; }

    private android.hardware.SensorManager mwSm;
    private android.hardware.SensorEventListener mwSl;
    private volatile float mwHpa = 0f;
    private volatile long mwHAt = 0L;

    @JavascriptInterface
    public String pressure(String tok) {
        if (!ok(tok)) { return ""; }
        try {
            if (mwSm == null) {
                mwSm = (android.hardware.SensorManager) ctx.getSystemService(Context.SENSOR_SERVICE);
                android.hardware.Sensor s = mwSm == null ? null : mwSm.getDefaultSensor(android.hardware.Sensor.TYPE_PRESSURE);
                if (s == null) { mwSm = null; return "none"; }
                mwSl = new android.hardware.SensorEventListener() {
                    @Override public void onSensorChanged(android.hardware.SensorEvent e) { if (e != null && e.values != null && e.values.length > 0) { mwHpa = e.values[0]; mwHAt = System.currentTimeMillis(); } }
                    @Override public void onAccuracyChanged(android.hardware.Sensor x, int a) { }
                };
                mwSm.registerListener(mwSl, s, android.hardware.SensorManager.SENSOR_DELAY_UI, new android.os.Handler(android.os.Looper.getMainLooper()));
            }
            return mwHAt == 0L ? "wait" : (mwHpa + "," + mwHAt);
        } catch (Exception e) { return ""; }
    }

    @JavascriptInterface
    public void pressureStop(String tok) {
        if (!ok(tok)) { return; }
        try { if (mwSm != null && mwSl != null) { mwSm.unregisterListener(mwSl); } } catch (Exception e) { }
        mwSm = null; mwSl = null; mwHAt = 0L;
    }

    /* ----- 🕌 Namaz widget + Azan alarm (times worked out on the phone from the saved place and settings) ----- */
    @JavascriptInterface
    public void prayerSet(String tok, String json) { if (ok(tok)) { PrayerWidget.save(ctx, json); } }

    @JavascriptInterface
    public String prayerPin(String tok) { return ok(tok) ? PrayerWidget.pin(ctx) : "no"; }

    @JavascriptInterface
    public String prayerExact(String tok) { return ok(tok) ? PrayerWidget.exactState(ctx) : "no"; }

    @JavascriptInterface
    public void prayerExactAsk(String tok) { if (ok(tok)) { PrayerWidget.exactAsk(ctx); } }

    /* ----- screenshot and screen-recording block: the page turns it on for wallet and other money screens ----- */
    @JavascriptInterface
    public void setSecure(String tok, boolean on) {
        if (!ok(tok)) { return; }
        final MainActivity a = MainActivity.cur; if (a == null) { return; }
        final boolean s = on;
        a.runOnUiThread(new Runnable() { public void run() { try { if (s) { a.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE); } else { a.getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE); } } catch (Exception e) { } } });
    }

    private static boolean okName(String n) { return n != null && n.matches("mintoosuite_[A-Za-z0-9_.\\-]{1,80}"); }

    /* ----- which version is installed. "play" = from Google Play (no VPN, pay only through Google Play), "full" = the GitHub APK ----- */
    @JavascriptInterface
    public String store(String tok) { if (!ok(tok)) { return ""; } return VpnHelper.available() ? "full" : "play"; }

    /* ----- live navigation: keep the screen on while the full-screen map is open () ----- */
    @JavascriptInterface
    public void keepOn(String tok, boolean on) {
        if (!ok(tok)) { return; }
        final MainActivity a = MainActivity.cur; if (a == null) { return; }
        final boolean s = on;
        a.runOnUiThread(new Runnable() { public void run() { try { if (s) { a.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); } else { a.getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); } } catch (Exception e) { } } });
    }

    /* ----- chart rotation: the page asks to lock landscape / portrait, or go back to automatic ----- */
    @JavascriptInterface
    public void orient(String tok, String mode) {
        if (!ok(tok)) { return; }
        final MainActivity a = MainActivity.cur; if (a == null) { return; }
        final int o = "sensor".equals(mode) ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR : "land".equals(mode) ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE : ("port".equals(mode) ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT : android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        a.runOnUiThread(new Runnable() { public void run() { try { a.setRequestedOrientation(o); } catch (Exception e) { } } });
    }

    /* ----- ads: the page tells us whether a banner may be shown on the current screen ----- */
    @JavascriptInterface
    public void adsShow(String tok, boolean show) { if (ok(tok)) { AdsHelper.show(show); } }
    @JavascriptInterface
    public void setMinor(String tok, boolean m) { if (ok(tok)) { AdsHelper.setMinor(m); } }

    /* ----- optional usage statistics (off until the user agrees) ----- */
    @JavascriptInterface
    public void anaEnable(String tok, boolean on) { if (ok(tok)) { AnalyticsHelper.enable(ctx, on); } }

    @JavascriptInterface
    public void anaEvent(String tok, String name, String item) { if (ok(tok)) { AnalyticsHelper.event(ctx, name, item); } }

    /* ----- crash notes (kept on the phone; sent to the developer only if the user agrees) ----- */
    @JavascriptInterface
    public String crashLast(String tok) { return ok(tok) ? CrashHelper.last(ctx) : ""; }

    @JavascriptInterface
    public void crashClear(String tok) { if (ok(tok)) { CrashHelper.clear(ctx); } }

    @JavascriptInterface
    public void crashSend(String tok, boolean yes) { if (ok(tok)) { CrashHelper.collect(yes); } }

    @JavascriptInterface
    public boolean crashCloud(String tok) { return ok(tok) && CrashHelper.available(); }

    /* ----- when this app was first installed on this phone (a trial cannot be restarted by clearing app data) ----- */
    @JavascriptInterface
    public long installAt(String tok) {
        if (!ok(tok)) { return 0L; }
        try { return ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).firstInstallTime; } catch (Throwable e) { return 0L; }
    }

    /* ----- Google Play Billing ----- */
    @JavascriptInterface
    public String billState(String tok) { if (!ok(tok)) { return "{}"; } BillingHelper.start(ctx); return BillingHelper.state(ctx); }

    @JavascriptInterface
    public void billRefresh(String tok) { if (ok(tok)) { BillingHelper.start(ctx); BillingHelper.refresh(ctx); } }

    @JavascriptInterface
    public void billBuy(String tok, final int idx) {
        if (!ok(tok)) { return; }
        final MainActivity a = MainActivity.cur;
        if (a == null) { return; }
        a.runOnUiThread(new Runnable() { @Override public void run() { BillingHelper.buy(a, idx); } });
    }

    /* ----- Professor microphone (speech to text) ----- */
    @JavascriptInterface
    public void speechStart(String tok, String lang) { if (ok(tok)) { Media.listen(lang); } }

    @JavascriptInterface
    public void speechStop(String tok) { if (ok(tok)) { Media.stop(); } }

    /* ----- language voices: open Android's own "install voice data" screen ----- */
    @JavascriptInterface
    public void ttsInstall(String tok) {
        if (!ok(tok)) { return; }
        try {
            Intent i = new Intent("android.speech.tts.engine.INSTALL_TTS_DATA");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Exception e) {
            try {
                Intent j = new Intent("com.android.settings.TTS_SETTINGS");
                j.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(j);
            } catch (Exception ignored) { }
        }
    }

    /* ----- alerts when the app is closed (needs google-services.json at build time) ----- */
    @JavascriptInterface
    public boolean pushAvailable(String tok) { return ok(tok) && PushHelper.available(); }

    @JavascriptInterface
    public void pushSub(String tok, boolean on) { if (ok(tok)) { PushHelper.subscribe(ctx, on); } }

    /* ----- wallet fingerprint ----- */
    @JavascriptInterface
    public boolean bioAvailable(String tok) {
        try { return ok(tok) && BiometricManager.from(ctx).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS; } catch (Exception e) { return false; }
    }

    @JavascriptInterface
    public boolean bioHas(String tok) { return ok(tok) && ctx.getSharedPreferences("mw_bio", Context.MODE_PRIVATE).contains("ct"); }

    @JavascriptInterface
    public void bioSave(String tok, String secret, String cb) {
        if (!ok(tok)) { return; }
        MainActivity a = MainActivity.cur;
        if (a == null) { MainActivity.jsCb(cb, false, "Open the app first."); return; }
        a.bioSave(secret, cb);
    }

    @JavascriptInterface
    public void bioUnlock(String tok, String cb) {
        if (!ok(tok)) { return; }
        MainActivity a = MainActivity.cur;
        if (a == null) { MainActivity.jsCb(cb, false, "Open the app first."); return; }
        a.bioUnlock(cb);
    }

    @JavascriptInterface
    public void bioClear(String tok) {
        if (!ok(tok)) { return; }
        MainActivity a = MainActivity.cur;
        if (a != null) { a.bioClear(); } else { ctx.getSharedPreferences("mw_bio", Context.MODE_PRIVATE).edit().clear().apply(); }
    }

    /* ----- fingerprint log-in (its own slot, separate from the wallet) ----- */
    @JavascriptInterface
    public boolean bioHasS(String tok, String slot) { return ok(tok) && ctx.getSharedPreferences("mw_bio" + safeSlot(slot), Context.MODE_PRIVATE).contains("ct"); }

    @JavascriptInterface
    public void bioSaveS(String tok, String slot, String secret, String cb) {
        if (!ok(tok)) { return; }
        MainActivity a = MainActivity.cur;
        if (a == null) { MainActivity.jsCb(cb, false, "Open the app first."); return; }
        a.bioSave(safeSlot(slot), secret, cb);
    }

    @JavascriptInterface
    public void bioUnlockS(String tok, String slot, String cb) {
        if (!ok(tok)) { return; }
        MainActivity a = MainActivity.cur;
        if (a == null) { MainActivity.jsCb(cb, false, "Open the app first."); return; }
        a.bioUnlock(safeSlot(slot), cb);
    }

    @JavascriptInterface
    public void bioClearS(String tok, String slot) {
        if (!ok(tok)) { return; }
        MainActivity a = MainActivity.cur;
        if (a != null) { a.bioClear(safeSlot(slot)); } else { ctx.getSharedPreferences("mw_bio" + safeSlot(slot), Context.MODE_PRIVATE).edit().clear().apply(); }
    }

    private static String safeSlot(String s) { return s != null && s.matches("[a-z]{1,8}") ? "_" + s : "_x"; }

    /* ----- offline language packs (ML Kit, by reflection) ----- */
    @JavascriptInterface
    public boolean trAvailable(String tok) { return ok(tok) && TranslateHelper.available(); }

    @JavascriptInterface
    public void trHave(String tok, final String cb) {
        if (!ok(tok)) { return; }
        TranslateHelper.have((good, data) -> trCb(cb, good, data));
    }

    @JavascriptInterface
    public void trDownload(String tok, String lang, final String cb) {
        if (!ok(tok) || lang == null || !lang.matches("[a-z]{2,3}")) { return; }
        TranslateHelper.download(lang, (good, data) -> trCb(cb, good, data));
    }

    @JavascriptInterface
    public void trTranslate(String tok, String from, String to, String text, final String cb) {
        if (!ok(tok) || from == null || to == null || !from.matches("[a-z]{2,3}") || !to.matches("[a-z]{2,3}")) { return; }
        TranslateHelper.translate(from, to, text == null ? "" : text, (good, data) -> trCb(cb, good, data));
    }

    private static void trCb(String cb, boolean good, String data) {
        WebHolder.js("window.__mwTr&&window.__mwTr(" + org.json.JSONObject.quote(cb) + "," + good + "," + org.json.JSONObject.quote(data == null ? "" : data) + ");");
    }

    /* ----- whole-app lock ----- */
    @JavascriptInterface
    public String lockState(String tok) {
        if (!ok(tok)) { return "{}"; }
        boolean can = false;
        try { can = BiometricManager.from(ctx).canAuthenticate(MainActivity.LOCK_AUTH) == BiometricManager.BIOMETRIC_SUCCESS; } catch (Exception ignored) { }
        boolean on = ctx.getSharedPreferences("mw_lock", Context.MODE_PRIVATE).getBoolean("on", false);
        return "{\"on\":" + on + ",\"can\":" + can + "}";
    }

    @JavascriptInterface
    public void lockAuth(String tok, String cb) {
        if (!ok(tok)) { return; }
        MainActivity a = MainActivity.cur;
        if (a == null) { MainActivity.lockCb(cb, false, "Open the app first."); return; }
        a.lockAuth(cb);
    }

    @JavascriptInterface
    public void lockSet(String tok, boolean on, String cb) {
        if (!ok(tok)) { return; }
        MainActivity a = MainActivity.cur;
        if (a == null) { MainActivity.lockCb(cb, false, "Open the app first."); return; }
        a.lockChange(on, cb);
    }

    /* ----- permissions popup ----- */
    private boolean has(String p) {
        try { return androidx.core.content.ContextCompat.checkSelfPermission(ctx, p) == PackageManager.PERMISSION_GRANTED; } catch (Exception e) { return false; }
    }

    private boolean overlayOk() {
        try { if (Build.VERSION.SDK_INT >= 23) { return android.provider.Settings.canDrawOverlays(ctx); } return true; } catch (Exception e) { return false; }
    }

    private boolean storeOk() {
        if (Build.VERSION.SDK_INT >= 33) { return has("android.permission.READ_MEDIA_IMAGES"); }
        return has(Manifest.permission.READ_EXTERNAL_STORAGE);
    }


    @JavascriptInterface
    public String permState(String tok) {
        if (!ok(tok)) { return "{}"; }
        boolean notif = true, batt = true, lock = false;
        try { notif = NotificationManagerCompat.from(ctx).areNotificationsEnabled(); } catch (Exception ignored) { }
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
                batt = pm.isIgnoringBatteryOptimizations(ctx.getPackageName());
            }
        } catch (Exception ignored) { }
        try { lock = BiometricManager.from(ctx).canAuthenticate(MainActivity.LOCK_AUTH) == BiometricManager.BIOMETRIC_SUCCESS; } catch (Exception ignored) { }
        return "{\"sdk\":" + Build.VERSION.SDK_INT + ",\"notif\":" + notif + ",\"batt\":" + batt + ",\"lock\":" + lock + ",\"svc\":" + BotService.isOn(ctx) + ",\"overlay\":" + overlayOk() + ",\"loc\":" + has(Manifest.permission.ACCESS_FINE_LOCATION) + ",\"cam\":" + has(Manifest.permission.CAMERA) + ",\"mic\":" + has(Manifest.permission.RECORD_AUDIO) + ",\"store\":" + storeOk() + "}";
    }

    @JavascriptInterface
    public void permAsk(String tok, final String which) {
        if (!ok(tok)) { return; }
        final MainActivity a = MainActivity.cur;
        if (a == null) { return; }
        a.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    if ("notif".equals(which)) { a.askNotifications(); }
                    else if ("notifset".equals(which)) { a.openNotificationSettings(); }
                    else if ("batt".equals(which)) { a.askBattery(); }
                    else if ("appset".equals(which)) { a.openAppSettings(); }
                    else if ("overlay".equals(which)) { a.openOverlaySettings(); }
                    else if ("loc".equals(which)) { a.askRuntime(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}); }
                    else if ("cam".equals(which)) { a.askRuntime(new String[]{Manifest.permission.CAMERA}); }
                    else if ("mic".equals(which)) { a.askRuntime(new String[]{Manifest.permission.RECORD_AUDIO}); }
                    else if ("store".equals(which)) { a.askRuntime(Build.VERSION.SDK_INT >= 33 ? new String[]{"android.permission.READ_MEDIA_IMAGES", "android.permission.READ_MEDIA_VIDEO"} : new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}); }
                } catch (Exception ignored) { }
            }
        });
    }

    /* ----- background service ----- */
    @JavascriptInterface
    public String svcState(String tok) {
        if (!ok(tok)) { return "{}"; }
        return "{\"on\":" + BotService.isOn(ctx) + ",\"paused\":" + BotService.sp(ctx).getBoolean("paused", false) + "}";
    }

    @JavascriptInterface
    public boolean svcStart(String tok) {
        if (!ok(tok)) { return false; }
        try { BotService.start(ctx); return true; } catch (Exception e) { return false; }
    }

    @JavascriptInterface
    public boolean liveSet(String tok, boolean on) { if (!ok(tok)) { return false; } try { BotService.setLive(ctx, on); return true; } catch (Exception e) { return false; } }

    @JavascriptInterface
    public boolean liveGet() { try { return BotService.live(ctx); } catch (Exception e) { return false; } }

    @JavascriptInterface
    public void svcStop(String tok) {
        if (!ok(tok)) { return; }
        BotService.stop(ctx);
    }

    @JavascriptInterface
    public void svcUpdate(String tok, String title, String text, boolean paused, boolean wake) {
        if (!ok(tok)) { return; }
        BotService.update(ctx, title == null ? "MintooSuite" : title, text == null ? "" : text, paused, wake);
    }

    /* ----- API keys encrypted with a hardware-backed Android Keystore key (AES-256-GCM) ----- */
    private javax.crypto.SecretKey ksKey() throws Exception {
        java.security.KeyStore ks = java.security.KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (!ks.containsAlias("mw_secret_key")) {
            javax.crypto.KeyGenerator g = javax.crypto.KeyGenerator.getInstance(android.security.keystore.KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            g.init(new android.security.keystore.KeyGenParameterSpec.Builder("mw_secret_key", android.security.keystore.KeyProperties.PURPOSE_ENCRYPT | android.security.keystore.KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256).build());
            g.generateKey();
        }
        return (javax.crypto.SecretKey) ks.getKey("mw_secret_key", null);
    }

    /* review fix (): exchange API secrets never leave this class. secGet hands the page a handle ("@k:name:field") instead of
 the secret, and secMac signs requests here with HMAC-SHA256. A secret typed by the user is stored; a handle written back by the
 page (for example after editing other fields) keeps the stored secret. */
    private String rawGet(String name) {
        try {
            String v = ctx.getSharedPreferences("mw_sec", Context.MODE_PRIVATE).getString(name, null);
            if (v == null) { return ""; }
            int i = v.indexOf(':');
            byte[] iv = android.util.Base64.decode(v.substring(0, i), android.util.Base64.NO_WRAP);
            byte[] ct = android.util.Base64.decode(v.substring(i + 1), android.util.Base64.NO_WRAP);
            javax.crypto.Cipher c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
            c.init(javax.crypto.Cipher.DECRYPT_MODE, ksKey(), new javax.crypto.spec.GCMParameterSpec(128, iv));
            return new String(c.doFinal(ct), "UTF-8");
        } catch (Throwable e) { return ""; }
    }

    private static boolean isKeyBox(String name) { return name.startsWith("mintoosuite_x_") && !name.equals("mintoosuite_x_bkpw") && !name.equals("mintoosuite_x_bkrt"); }

    @JavascriptInterface
    public boolean secSet(String tok, String name, String val) {
        if (!ok(tok) || !okName(name) || val == null) { return false; }
        try {
            if (val.startsWith("@k:")) { return true; }
            if (isKeyBox(name) && val.trim().startsWith("{")) {
                org.json.JSONObject o = new org.json.JSONObject(val);
                String sv = o.optString("sec", "");
                if (sv.startsWith("@k:")) {
                    String old = rawGet(name), real = "";
                    try { real = old.length() > 0 ? new org.json.JSONObject(old).optString("sec", "") : ""; } catch (Throwable e2) { real = ""; }
                    if (real.length() > 0 && !real.startsWith("@k:")) { o.put("sec", real); } else { o.remove("sec"); }
                    val = o.toString();
                }
            }
            javax.crypto.Cipher c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
            c.init(javax.crypto.Cipher.ENCRYPT_MODE, ksKey());
            byte[] ct = c.doFinal(val.getBytes("UTF-8"));
            String out = android.util.Base64.encodeToString(c.getIV(), android.util.Base64.NO_WRAP) + ":" + android.util.Base64.encodeToString(ct, android.util.Base64.NO_WRAP);
            return ctx.getSharedPreferences("mw_sec", Context.MODE_PRIVATE).edit().putString(name, out).commit();
        } catch (Throwable e) { return false; }
    }

    @JavascriptInterface
    public String secGet(String tok, String name) {
        if (!ok(tok) || !okName(name)) { return ""; }
        String v = rawGet(name);
        if (v.length() == 0) { return ""; }
        if (name.equals("mintoosuite_ts")) { return "@k:mintoosuite_ts:"; }
        if (isKeyBox(name) && v.trim().startsWith("{")) {
            try {
                org.json.JSONObject o = new org.json.JSONObject(v);
                if (o.optString("sec", "").length() > 0) { o.put("sec", "@k:" + name + ":sec"); }
                return o.toString();
            } catch (Throwable e) { return v; }
        }
        return v;
    }

    @JavascriptInterface
    public String secMac(String tok, String name, String field, String msg, boolean b64) {
        if (!ok(tok) || !okName(name) || msg == null) { return ""; }
        if (java.util.regex.Pattern.compile("/withdraw|/transfer|/sub-?account/(universal|transfer)|capital/deposit/subAddress|sapi/v1/(capital/withdraw|asset/transfer|sub-account)", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(msg).find()) { return ""; } /* money can not leave: such a request is not even signed */
        try {
            String raw = rawGet(name), key = (field == null || field.length() == 0) ? raw : new org.json.JSONObject(raw).optString(field, "");
            if (key.length() == 0 || key.startsWith("@k:")) { return ""; }
            javax.crypto.Mac m = javax.crypto.Mac.getInstance("HmacSHA256");
            m.init(new javax.crypto.spec.SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA256"));
            byte[] d = m.doFinal(msg.getBytes("UTF-8"));
            if (b64) { return android.util.Base64.encodeToString(d, android.util.Base64.NO_WRAP); }
            StringBuilder sb = new StringBuilder(d.length * 2);
            for (byte x : d) { sb.append(String.format(java.util.Locale.US, "%02x", x & 0xff)); }
            return sb.toString();
        } catch (Throwable e) { return ""; }
    }

    @JavascriptInterface
    public void secDel(String tok, String name) {
        if (!ok(tok) || !okName(name)) { return; }
        try { ctx.getSharedPreferences("mw_sec", Context.MODE_PRIVATE).edit().remove(name).commit(); } catch (Throwable e) { }
    }


    @JavascriptInterface
    public void exitApp(String tok) {
        if (!ok(tok)) { return; }
        try { ctx.getSharedPreferences("mw_open", 0).edit().remove("u38").putBoolean("closed", true).apply(); } catch (Exception e) { } /* 3.3.3: deliberate exit, next open starts on Home */
        final MainActivity a = MainActivity.cur;
        if (a != null) { a.runOnUiThread(new Runnable() { @Override public void run() { a.finishAffinity(); } }); }
    }

    /* freeze guard: number of automatic restarts in the last 15 minutes (the page then starts in safe mode) */
    @JavascriptInterface
    public int guardRecent(String tok) { return ok(tok) ? Guard.recent(ctx) : 0; }

    /* signed exchange requests (GET/POST/DELETE) - only to the exchanges the app supports; returns status + body to the page */
    @JavascriptInterface
    public void httpReq(String tok, final String method, final String url, final String headersJson, final String body, final String cb) {
        if (!ok(tok)) { return; }
        new Thread(new Runnable() {
            @Override
            public void run() {
                int code = 0;
                String out;
                try {
                    java.net.URL u = new java.net.URL(url);
                    String h = u.getHost();
                    boolean allowed = "https".equals(u.getProtocol()) && ("api.bitget.com".equals(h) || "api.mexc.com".equals(h) || "api.bybit.com".equals(h) || "www.okx.com".equals(h) || "www.binance.com".equals(h) || "fapi.binance.com".equals(h) || "api.binance.com".equals(h) || "testnet.binancefuture.com".equals(h) || "places.googleapis.com".equals(h));
                    if (!allowed) { throw new Exception("host not allowed"); }
                    if (java.util.regex.Pattern.compile("withdraw|/transfer|sub-?account/(universal|transfer)|capital/deposit/subAddress|asset/(transfer|withdraw)|wallet/withdraw|sapi/v1/(capital/withdraw|asset/transfer|sub-account)", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(u.getPath() == null ? "" : u.getPath()).find()) { throw new Exception("withdrawals and transfers are blocked by MintooSuite"); }
                    String m = "POST".equals(method) ? "POST" : ("DELETE".equals(method) ? "DELETE" : "GET");
                    java.net.HttpURLConnection c = (java.net.HttpURLConnection) u.openConnection();
                    c.setInstanceFollowRedirects(false);
                    c.setRequestMethod(m);
                    c.setConnectTimeout(8000);
                    c.setReadTimeout(12000);
                    c.setRequestProperty("User-Agent", "MintooSuite/10.8");
                    org.json.JSONObject hj = new org.json.JSONObject(headersJson == null || headersJson.length() == 0 ? "{}" : headersJson);
                    java.util.Iterator<String> it = hj.keys();
                    while (it.hasNext()) { String k = it.next(); c.setRequestProperty(k, hj.getString(k)); }
                    if ("POST".equals(m) && body != null) {
                        c.setDoOutput(true);
                        byte[] bb = body.getBytes("UTF-8");
                        c.getOutputStream().write(bb);
                        c.getOutputStream().flush();
                    }
                    code = c.getResponseCode();
                    java.io.InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
                    java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n, total = 0;
                    while (in != null && (n = in.read(buf)) > 0 && total < 1000000) { bo.write(buf, 0, n); total += n; }
                    out = bo.toString("UTF-8");
                } catch (Exception e) { out = String.valueOf(e.getMessage()); }
                WebHolder.js("window.__mwHttp2&&window.__mwHttp2(" + org.json.JSONObject.quote(cb) + "," + code + "," + org.json.JSONObject.quote(out) + ");");
            }
        }).start();
    }

    /* ask Android to place the prices widget on the home screen */
    @JavascriptInterface
    public String pricePin(String tok) {
        if (!ok(tok)) { return "no"; }
        try {
            if (Build.VERSION.SDK_INT < 26) { return "old"; }
            android.appwidget.AppWidgetManager m = ctx.getSystemService(android.appwidget.AppWidgetManager.class);
            if (m == null || !m.isRequestPinAppWidgetSupported()) { return "old"; }
            return m.requestPinAppWidget(new android.content.ComponentName(ctx, MwWidget.class), null, null) ? "ok" : "no";
        } catch (Exception e) { return "no"; }
    }

    /* storage — open this app's Android page (Storage › Change, on phones that support SD cards) or the phone's storage settings */
    @JavascriptInterface
    public void openAppInfo(String tok) { if (!ok(tok)) { return; } try { Intent i = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:" + ctx.getPackageName())); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); ctx.startActivity(i); } catch (Exception ignored) { } }
    @JavascriptInterface
    public void openStorage(String tok) { if (!ok(tok)) { return; } try { Intent i = new Intent(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); ctx.startActivity(i); } catch (Exception ignored) { } }

    /* Alert centre settings for the background pump / dump scanner and the lock-screen alert */
    @JavascriptInterface
    public void pumpCfg(String tok, String json) {
        if (!ok(tok)) { return; }
        try {
            org.json.JSONObject o = new org.json.JSONObject(json == null ? "{}" : json);
            android.content.SharedPreferences.Editor e = PumpAlert.sp(ctx).edit();
            e.putBoolean("on", o.optBoolean("on", true)).putBoolean("pump", o.optBoolean("pump", true)).putBoolean("dump", o.optBoolean("dump", true))
             .putBoolean("beep", o.optBoolean("beep", true)).putBoolean("loop", o.optBoolean("loop", true)).putBoolean("loud", o.optBoolean("loud", true)).putBoolean("full", o.optBoolean("full", true)).putString("tone", o.optString("tone", "beep"))
             .putString("ex", o.optString("ex", "bmygo")).putFloat("p1", (float) o.optDouble("p1", 2.5)).putFloat("p3", (float) o.optDouble("p3", 4)).putFloat("p5", (float) o.optDouble("p5", 6))
             .putFloat("minVol", (float) o.optDouble("minVol", 2.5e5)).putInt("qs", o.optInt("qs", -1)).putInt("qe", o.optInt("qe", -1)).apply();
        } catch (Exception ignored) { }
    }
    @JavascriptInterface
    public void pumpTest(String tok, boolean up) { if (ok(tok)) { PumpAlert.fire(ctx, up, "TEST:" + (up ? "UP" : "DN"), (up ? "🟢 TEST pumping" : "🔴 TEST dumping") + " · MintooSuite", "This is a test of the lock-screen alert. Tap Dismiss to stop the sound."); } }
    /*alerts fired while the app was closed, for the honest Alert scoreboard (read once, then cleared) */
    @JavascriptInterface
    public String pumpLog(String tok) { if (!ok(tok)) { return "[]"; } try { android.content.SharedPreferences ps = PumpAlert.sp(ctx); String v = ps.getString("log563", "[]"); ps.edit().putString("log563", "[]").apply(); return v; } catch (Exception e) { return "[]"; } }
    @JavascriptInterface
    public String fgState(String tok) { return ok(tok) ? (WebHolder.isFg() ? "1" : "0") : ""; }

    @JavascriptInterface
    public void pumpFire(String tok, boolean up, String key, String title, String body) { if (ok(tok)) { try { PumpAlert.fire(ctx, up, key == null ? "JS:" : key, title == null ? "" : title, body == null ? "" : body); } catch (Throwable ignored) { } } }

    /* 3.5: live prices held by the background service */
    @JavascriptInterface
    public String liveLine(String tok, String csv) { LiveFeed f = NativeAlerts.feed; return ok(tok) && f != null && csv != null && !csv.isEmpty() ? f.line(csv.split(",")) : ""; }

    @JavascriptInterface
    public String liveSnap(String tok) { LiveFeed f = NativeAlerts.feed; return ok(tok) && f != null ? f.snapshot() : ""; }
    @JavascriptInterface
    public void liveWatch(String tok, String csv) { LiveFeed f = NativeAlerts.feed; if (ok(tok) && f != null) { f.setWatch(csv); } }
    @JavascriptInterface
    public String liveStat(String tok) { LiveFeed f = NativeAlerts.feed; return ok(tok) && f != null ? f.status() : ""; }
    /* 3.9.0: what the price did in the 10 minutes after each pump/dump signal, followed by the native feed also while the page sleeps */
    @JavascriptInterface
    public String liveAfters(String tok) { LiveFeed f = NativeAlerts.feed; return ok(tok) && f != null ? f.afters() : ""; }
    @JavascriptInterface
    public void liveMode(String tok, String m) { if (ok(tok)) { NativeAlerts.sp(ctx).edit().putString("stream", "always".equals(m) || "off".equals(m) ? m : "wifi").apply(); } }

    @JavascriptInterface
    public void exAlerts(String tok, String csv) { if (ok(tok)) { try { PumpAlert.sp(ctx).edit().putString("alx342", csv == null ? "" : csv).apply(); } catch (Throwable ignored) { } } }
    @JavascriptInterface
    public void pumpStop(String tok) { if (ok(tok)) { PumpAlert.stopRing(); } }
    @JavascriptInterface
    public void onChart(String tok, String base) { if (ok(tok)) { PumpAlert.onChart626 = base == null ? "" : base.toUpperCase().replace("USDT", ""); } }

    /* in-app pump card rings through Android's alarm sound too (the page's own beep is silent until you have touched the screen, and on a muted phone) */
    @JavascriptInterface
    public String appVersion(String tok) { if (!ok(tok)) { return ""; } try { android.content.pm.PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0); return pi.versionName + " (" + (Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode) + ")"; } catch (Exception e) { return ""; } }
    @JavascriptInterface
    public String pumpDiag(String tok) { if (!ok(tok)) { return ""; } try { return PumpAlert.sp(ctx).getString("diag", ""); } catch (Exception e) { return ""; } }
    /* Test of the lock-screen card: fires a test alert after the given seconds so the phone can be locked first */
    @JavascriptInterface
    public void pumpTestLater(String tok, int secs) { if (!ok(tok)) { return; } final Context c = ctx; new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() { @Override public void run() { try { PumpAlert.fire(c, true, "TEST:TEST" + System.currentTimeMillis() % 1000, "🟢 TEST pumping · lock-screen check", "This is a test of the lock-screen card. Tap Dismiss."); } catch (Throwable ignored) { } } }, Math.max(3, Math.min(30, secs)) * 1000L); }
    @JavascriptInterface
    public void pumpRing(String tok, String key) { if (ok(tok)) { try { PumpAlert.ring(ctx, key == null ? "fg" : key); } catch (Throwable ignored) { } } }
    @JavascriptInterface
    public String pumpFsState(String tok) {
        if (!ok(tok)) { return "no"; }
        try { if (Build.VERSION.SDK_INT >= 34) { return ((NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE)).canUseFullScreenIntent() ? "yes" : "ask"; } } catch (Exception ignored) { }
        return "yes";
    }
    @JavascriptInterface
    public void pumpFsAsk(String tok) {
        if (!ok(tok)) { return; }
        try { if (Build.VERSION.SDK_INT >= 34) { Intent i = new Intent(android.provider.Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, android.net.Uri.parse("package:" + ctx.getPackageName())); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); ctx.startActivity(i); } } catch (Exception ignored) { }
    }

    /* Android print screen (print or Save as PDF) for a saved bill or a poster */
    @JavascriptInterface
    public void printHtml(String tok, String html, String title) { if (ok(tok)) { WebHolder.print(html, title); } }

    /* open a web link in the phone's browser or app (YouTube, Maps, shops) */
    @JavascriptInterface
    public boolean openUrl(String tok, String url) {
        if (!ok(tok) || url == null) { return false; }
        try {
            android.net.Uri u = android.net.Uri.parse(url);
            String sch = u.getScheme();
            if (!"https".equals(sch) && !"http".equals(sch) && !"geo".equals(sch)) { return false; }
            Intent i = new Intent(Intent.ACTION_VIEW, u);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
            return true;
        } catch (Exception e) { return false; }
    }

    /* fetch any public https resource (text or picture) through Android itself when the page's own fetch fails;
 follows up to 4 https redirects, max 8 MB, returns the bytes as base64 and the content type */
    @JavascriptInterface
    public void httpB64(String tok, final String url, final String cb) {
        if (!ok(tok)) { return; }
        new Thread(new Runnable() {
            @Override
            public void run() {
                int code = 0; String out = ""; String type = "";
                try {
                    String cur = url;
                    for (int hop = 0; hop < 5; hop++) {
                        java.net.URL u = new java.net.URL(cur);
                        if (!"https".equals(u.getProtocol())) { throw new Exception("https only"); }
                        for (java.net.InetAddress ia : java.net.InetAddress.getAllByName(u.getHost())) {
                            if (ia.isLoopbackAddress() || ia.isSiteLocalAddress() || ia.isLinkLocalAddress() || ia.isAnyLocalAddress() || ia.isMulticastAddress()) { throw new Exception("blocked address"); }
                        }
                        java.net.HttpURLConnection c = (java.net.HttpURLConnection) u.openConnection();
                        c.setInstanceFollowRedirects(false);
                        c.setConnectTimeout(10000);
                        c.setReadTimeout(20000);
                        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) MintooSuite/10.8 (github.com/awaismintoo/awais_mintoo_cloud)");
                        code = c.getResponseCode();
                        if (code >= 300 && code < 400 && c.getHeaderField("Location") != null) { cur = new java.net.URL(u, c.getHeaderField("Location")).toString(); continue; }
                        type = c.getContentType() == null ? "" : c.getContentType();
                        java.io.InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
                        java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                        byte[] buf = new byte[16384];
                        int n, total = 0;
                        while (in != null && (n = in.read(buf)) > 0 && total < 8000000) { bo.write(buf, 0, n); total += n; }
                        out = android.util.Base64.encodeToString(bo.toByteArray(), android.util.Base64.NO_WRAP);
                        break;
                    }
                } catch (Exception e) { code = 0; out = String.valueOf(e.getMessage()); }
                WebHolder.js("window.__mwHttpB&&window.__mwHttpB(" + org.json.JSONObject.quote(cb) + "," + code + "," + org.json.JSONObject.quote(type) + "," + org.json.JSONObject.quote(out) + ");");
            }
        }).start();
    }

    /* ----- network, alerts, notifications (unchanged from v10.4) ----- */
    @JavascriptInterface
    public void httpGet(String tok, final String url, final String cb) {
        if (!ok(tok)) { return; }
        new Thread(new Runnable() {
            @Override
            public void run() {
                String out;
                boolean good = false;
                try {
                    java.net.URL u = new java.net.URL(url);
                    if (!"https".equals(u.getProtocol())) { throw new Exception("https only"); }
                    for (java.net.InetAddress ia : java.net.InetAddress.getAllByName(u.getHost())) {
                        if (ia.isLoopbackAddress() || ia.isSiteLocalAddress() || ia.isLinkLocalAddress() || ia.isAnyLocalAddress() || ia.isMulticastAddress()) { throw new Exception("blocked address"); }
                    }
                    java.net.HttpURLConnection c = (java.net.HttpURLConnection) u.openConnection();
                    c.setInstanceFollowRedirects(false);
                    c.setConnectTimeout(8000);
                    c.setReadTimeout(10000);
                    c.setRequestProperty("User-Agent", "Mozilla/5.0 (Android) MintooSuite");
                    int code = c.getResponseCode();
                    java.io.InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
                    java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n, total = 0;
                    while (in != null && (n = in.read(buf)) > 0 && total < 6000000) { bo.write(buf, 0, n); total += n; }
                    out = bo.toString("UTF-8");
                    good = code >= 200 && code < 300;
                } catch (Exception e) { out = String.valueOf(e.getMessage()); }
                WebHolder.js("window.__mwHttp&&window.__mwHttp(" + org.json.JSONObject.quote(cb) + "," + good + "," + org.json.JSONObject.quote(out) + ");");
            }
        }).start();
    }

    @JavascriptInterface
    public void bgSet(String tok, String json) {
        if (!ok(tok)) { return; }
        ctx.getSharedPreferences("mw_bg", Context.MODE_PRIVATE).edit().putString("rules", json).apply();
        boolean any = false;
        try {
            org.json.JSONArray a = new org.json.JSONObject(json).optJSONArray("pal");
            any = a != null && a.length() > 0;
        } catch (Exception ignored) { }
        WorkManager wm = WorkManager.getInstance(ctx);
        if (any) {
            wm.enqueueUniquePeriodicWork("mw_alerts", ExistingPeriodicWorkPolicy.UPDATE,
                    new PeriodicWorkRequest.Builder(AlertWorker.class, 15, TimeUnit.MINUTES)
                            .setConstraints(new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                            .build());
        } else {
            wm.cancelUniqueWork("mw_alerts");
        }
    }

    @JavascriptInterface
    public String bgFired(String tok) {
        if (!ok(tok)) { return "[]"; }
        android.content.SharedPreferences sp = ctx.getSharedPreferences("mw_bg", Context.MODE_PRIVATE);
        String f = sp.getString("fired", "[]");
        sp.edit().remove("fired").apply();
        return f;
    }

    /* 3.1: lets the page know at start-up that a notification tap is waiting, so it does not jump to Home first */
    @JavascriptInterface
    public boolean hasNotif() { try { MainActivity a = MainActivity.cur; return a != null && a.notifJson != null; } catch (Throwable e) { return false; } }

    @JavascriptInterface
    public String notifOpen(String tok) {
        if (!ok(tok)) { return ""; }
        MainActivity a = MainActivity.cur;
        return a == null ? "" : a.takeNotif();
    }

    /* Life & Business and Kids modes switch off every trading notification, also when the app is closed */
    @JavascriptInterface
    public void tradeNotifOff(String tok, boolean off) { if (ok(tok)) { ctx.getSharedPreferences("mw_mode538", Context.MODE_PRIVATE).edit().putBoolean("tradeOff", off).apply(); } }

    /* calendar events and reminders ring at the exact minute even when the app is closed */
    @JavascriptInterface
    public void alarmSet(String tok, String json) { if (ok(tok)) { RemAlarm.save(ctx, json); } }

    @JavascriptInterface
    public void notify(String tok, String title, String body) { post(tok, title, body, false); }

    /* same as notify, but quiet: goes to the notification shade only (no banner dropping down, no sound, no floating box) */
    @JavascriptInterface
    public void notifyQuiet(String tok, String title, String body) { post(tok, title, body, true); }

    /* Settings › Alerts: floating box over other apps (off by default) */
    @JavascriptInterface
    public void popSet(String tok, boolean ovl) { if (ok(tok)) { ctx.getSharedPreferences("mw_pop", Context.MODE_PRIVATE).edit().putBoolean("ovl", ovl).apply(); } }

    static final String QCH = "mw_quiet_alerts";

    private void post(String tok, String title, String body, boolean quiet) {
        if (!ok(tok)) { return; }
        if (title != null && title.length() > 80) { title = title.substring(0, 80); }
        if (body != null && body.length() > 300) { body = body.substring(0, 300); }
        if (Build.VERSION.SDK_INT >= 33 && ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) { return; }
        try { NativeAlerts.jsNotified(ctx, title); } catch (Exception ignored) { }
        MainActivity.alertChannel(ctx);
        if (quiet && Build.VERSION.SDK_INT >= 26) { try { NotificationManager qm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE); if (qm.getNotificationChannel(QCH) == null) { android.app.NotificationChannel q = new android.app.NotificationChannel(QCH, "Quiet messages (MSAATB ideas, news)", NotificationManager.IMPORTANCE_LOW); q.setSound(null, null); q.enableVibration(false); qm.createNotificationChannel(q); } } catch (Exception ignored) { } }
        Intent open = new Intent(ctx, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        final int slot = nid++ % 50;
        open.putExtra("mw_t", title == null ? "" : title).putExtra("mw_b", body == null ? "" : body);
        PendingIntent pi = PendingIntent.getActivity(ctx, 100 + slot, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, quiet ? QCH : MainActivity.CHANNEL)
                .setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(title == null ? "MintooSuite" : title)
                .setContentText(body == null ? "" : body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body == null ? "" : body))
                .setPriority(quiet ? NotificationCompat.PRIORITY_LOW : NotificationCompat.PRIORITY_HIGH).setSilent(quiet)
                .setAutoCancel(true).setGroup("mw_alerts")
                .setShowWhen(true).setWhen(System.currentTimeMillis()).setTimeoutAfter(60L * 60L * 1000L)
                .setContentIntent(pi);
        ((NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE)).notify(100 + slot, b.build());
        if (!quiet) { try { Overlay.show(ctx, title, body); } catch (Exception ignored) { } }
    }

    /* BJ2: save a document or picture into Downloads/MintooSuite and share text (no storage permission needed on Android 10+) */
    @JavascriptInterface
    public boolean saveDoc(String tok, String name, String mime, String content) {
        if (!ok(tok)) { return false; }
        try { return writeDownload(name, mime, content.getBytes("UTF-8")); } catch (Exception e) { return false; }
    }

    @JavascriptInterface
    public boolean saveBin(String tok, String name, String mime, String b64) {
        if (!ok(tok)) { return false; }
        try { return writeDownload(name, mime, android.util.Base64.decode(b64, android.util.Base64.DEFAULT)); } catch (Exception e) { return false; }
    }

    /* the owner can choose where the MintooSuite folder lives (internal storage or SD card) with Android's own folder picker */
    @JavascriptInterface
    public boolean pickFolder(String tok) {
        if (!ok(tok)) { return false; }
        final MainActivity a = MainActivity.cur;
        if (a == null) { return false; }
        a.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
                    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
                    a.startActivityForResult(i, 7531);
                } catch (Exception ignored) { }
            }
        });
        return true;
    }

    @JavascriptInterface
    public String saveFolder(String tok) {
        if (!ok(tok)) { return ""; }
        try { return ctx.getSharedPreferences("mw_store", 0).getString("tree", ""); } catch (Exception e) { return ""; }
    }

    @JavascriptInterface
    public void resetFolder(String tok) {
        if (!ok(tok)) { return; }
        try { ctx.getSharedPreferences("mw_store", 0).edit().remove("tree").apply(); } catch (Exception ignored) { }
    }

    private boolean writeTree(String name, String mime, byte[] data) {
        try {
            String t = ctx.getSharedPreferences("mw_store", 0).getString("tree", "");
            if (t == null || t.length() == 0) { return false; }
            android.net.Uri tree = android.net.Uri.parse(t);
            android.net.Uri dir = android.provider.DocumentsContract.buildDocumentUriUsingTree(tree, android.provider.DocumentsContract.getTreeDocumentId(tree));
            android.net.Uri f = android.provider.DocumentsContract.createDocument(ctx.getContentResolver(), dir, mime, name);
            if (f == null) { return false; }
            java.io.OutputStream o = ctx.getContentResolver().openOutputStream(f);
            if (o == null) { return false; }
            o.write(data);
            o.close();
            return true;
        } catch (Exception e) { return false; }
    }

    private boolean writeDownload(String name, String mime, byte[] data) {
        if (writeTree(name, mime, data)) { return true; }
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues v = new android.content.ContentValues();
                v.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, mime);
                v.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS + "/MintooSuite");
                android.net.Uri u = ctx.getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (u == null) { return false; }
                java.io.OutputStream o = ctx.getContentResolver().openOutputStream(u);
                if (o == null) { return false; }
                o.write(data);
                o.close();
                return true;
            }
        } catch (Exception ignored) { }
        return false;
    }

    /* 2.9: list the backup files the app saved in Downloads/MintooSuite, and delete the ones the owner picks (the app may delete its own files without any permission) */
    /* 2.10.1: true once after the owner closed the app himself (back / swiped away): the app then opens on Home */
    /* 2.11: only says whether the owner closed the app last time (no data, nothing changed), so the page can start on Home before drawing */
    @JavascriptInterface
    public boolean wasClosed() { try { return ctx.getSharedPreferences("mw_open", 0).getBoolean("closed", false); } catch (Exception e) { return false; } }

    /* 3.8.1: one small text stays unlocked while the app is open, also when Android had to load the page again. Encrypted with a key that never leaves this phone's Keystore; wiped when the owner closes the app */
    private static javax.crypto.SecretKey key38() throws Exception {
        java.security.KeyStore ks = java.security.KeyStore.getInstance("AndroidKeyStore"); ks.load(null);
        java.security.Key k = ks.getKey("mw38", null); if (k instanceof javax.crypto.SecretKey) { return (javax.crypto.SecretKey) k; }
        javax.crypto.KeyGenerator g = javax.crypto.KeyGenerator.getInstance("AES", "AndroidKeyStore");
        g.init(new android.security.keystore.KeyGenParameterSpec.Builder("mw38", android.security.keystore.KeyProperties.PURPOSE_ENCRYPT | android.security.keystore.KeyProperties.PURPOSE_DECRYPT).setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256).build());
        return g.generateKey();
    }
    @JavascriptInterface
    public boolean put38(String tok, String v) {
        if (!ok(tok)) { return false; }
        try {
            android.content.SharedPreferences s = ctx.getSharedPreferences("mw_open", 0);
            if (v == null || v.length() == 0 || v.length() > 200) { s.edit().remove("u38").commit(); return true; }
            javax.crypto.Cipher c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding"); c.init(javax.crypto.Cipher.ENCRYPT_MODE, key38());
            byte[] d = c.doFinal(v.getBytes("UTF-8")); String o = android.util.Base64.encodeToString(c.getIV(), 2) + ":" + android.util.Base64.encodeToString(d, 2);
            return s.edit().putString("u38", o).commit();
        } catch (Exception e) { return false; }
    }
    @JavascriptInterface
    public String get38(String tok) {
        if (!ok(tok)) { return ""; }
        try {
            String o = ctx.getSharedPreferences("mw_open", 0).getString("u38", ""); int i = o.indexOf(':'); if (i < 1) { return ""; }
            javax.crypto.Cipher c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
            c.init(javax.crypto.Cipher.DECRYPT_MODE, key38(), new javax.crypto.spec.GCMParameterSpec(128, android.util.Base64.decode(o.substring(0, i), 2)));
            return new String(c.doFinal(android.util.Base64.decode(o.substring(i + 1), 2)), "UTF-8");
        } catch (Exception e) { return ""; }
    }

    @JavascriptInterface
    public boolean closedFlag(String tok) { if (!ok(tok)) { return false; } try { android.content.SharedPreferences s = ctx.getSharedPreferences("mw_open", 0); boolean c = s.getBoolean("closed", false); s.edit().putBoolean("closed", false).apply(); return c; } catch (Exception e) { return false; } }

    @JavascriptInterface
    public String bkList(String tok) {
        if (!ok(tok)) { return "[]"; }
        org.json.JSONArray out = new org.json.JSONArray();
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                String[] cols = { android.provider.MediaStore.MediaColumns._ID, android.provider.MediaStore.MediaColumns.DISPLAY_NAME, android.provider.MediaStore.MediaColumns.SIZE, android.provider.MediaStore.MediaColumns.DATE_MODIFIED };
                android.database.Cursor c = ctx.getContentResolver().query(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, cols, android.provider.MediaStore.MediaColumns.DISPLAY_NAME + " LIKE ?", new String[] { "MintooSuite_backup_%" }, android.provider.MediaStore.MediaColumns.DATE_MODIFIED + " DESC");
                if (c != null) { try { while (c.moveToNext()) { org.json.JSONObject o = new org.json.JSONObject(); o.put("id", c.getLong(0)); o.put("n", c.getString(1)); o.put("s", c.getLong(2)); o.put("t", c.getLong(3) * 1000L); out.put(o); } } finally { c.close(); } }
            }
        } catch (Exception ignored) { }
        return out.toString();
    }

    @JavascriptInterface
    public int bkDel(String tok, String idsJson) {
        if (!ok(tok)) { return 0; }
        int n = 0;
        try {
            org.json.JSONArray a = new org.json.JSONArray(idsJson);
            for (int i = 0; i < a.length(); i++) {
                try { android.net.Uri u = android.content.ContentUris.withAppendedId(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, a.getLong(i)); n += ctx.getContentResolver().delete(u, null, null); } catch (Exception ignored) { }
            }
        } catch (Exception ignored) { }
        return n;
    }

    @JavascriptInterface
    public void shareText(String tok, String title, String text) {
        if (!ok(tok)) { return; }
        try {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_SUBJECT, title);
            i.putExtra(Intent.EXTRA_TEXT, text);
            Intent c = Intent.createChooser(i, "Share");
            c.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(c);
        } catch (Exception ignored) { }
    }

    /* ----- share a picture card (gold rate, signal, deal, prayer times, hadith) with text to WhatsApp or any app ----- */
    @JavascriptInterface
    public boolean shareImage(String tok, String name, String b64, String text) {
        if (!ok(tok)) { return false; }
        try {
            byte[] data = android.util.Base64.decode(b64, android.util.Base64.DEFAULT);
            android.net.Uri u = null;
            if (Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues v = new android.content.ContentValues();
                v.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png");
                v.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS + "/MintooSuite/Pictures");
                u = ctx.getContentResolver().insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                if (u != null) {
                    java.io.OutputStream o = ctx.getContentResolver().openOutputStream(u);
                    if (o != null) { o.write(data); o.close(); } else { u = null; }
                }
            }
            Intent i = new Intent(Intent.ACTION_SEND);
            if (u != null) {
                i.setType("image/png");
                i.putExtra(Intent.EXTRA_STREAM, u);
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else {
                i.setType("text/plain");
            }
            i.putExtra(Intent.EXTRA_TEXT, text == null ? "" : text);
            Intent c = Intent.createChooser(i, "Share");
            c.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            ctx.startActivity(c);
            return u != null;
        } catch (Exception e) { return false; }
    }

    /* 3.3.7: one-tap report. The page builds the zip; this saves it in Downloads (3.6.1: the folder itself, so it is found at once); the share box opens only when a text is given. Only when the owner taps the button. */
    @JavascriptInterface
    public boolean shareZip(String tok, String name, String b64, String text) {
        if (!ok(tok)) { return false; }
        try {
            byte[] data = android.util.Base64.decode(b64, android.util.Base64.DEFAULT);
            android.net.Uri u = null;
            if (Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues v = new android.content.ContentValues();
                v.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/zip");
                v.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS);
                u = ctx.getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (u != null) {
                    java.io.OutputStream o = ctx.getContentResolver().openOutputStream(u);
                    if (o != null) { o.write(data); o.close(); } else { u = null; }
                }
            } else {
                if (!writeDownload(name, "application/zip", data)) { return false; }
            }
            if (u == null && Build.VERSION.SDK_INT >= 29) { return false; }
            if (u != null && text != null && !text.isEmpty()) {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("application/zip");
                i.putExtra(Intent.EXTRA_STREAM, u);
                i.putExtra(Intent.EXTRA_TEXT, text == null ? "" : text);
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                Intent c = Intent.createChooser(i, "Send report");
                c.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                ctx.startActivity(c);
            }
            return true;
        } catch (Exception e) { return false; }
    }

    /* native background alerts: settings from the web part, and "did the native part already alert this coin?" */
    @JavascriptInterface
    public void nalCfg(String tok, boolean on, boolean hi) { if (ok(tok)) { NativeAlerts.setCfg(ctx, on, hi); } }

    @JavascriptInterface
    public boolean nalSeen(String tok, String title) { return ok(tok) && NativeAlerts.seenRecently(ctx, title, "nat"); }

    @JavascriptInterface
    public String nalInfo(String tok) { if (!ok(tok)) { return ""; } android.content.SharedPreferences s = NativeAlerts.sp(ctx); return "on=" + s.getBoolean("on", true) + " err=" + s.getString("err", ""); }

    /* native coin list (experimental) */
    @JavascriptInterface
    public void nlistPlace(String tok, int x, int y, int w, int h) { if (ok(tok)) { NativeList.place(x, y, w, h); } }

    @JavascriptInterface
    public void nlistData(String tok, String json) { if (ok(tok)) { NativeList.data(json); } }

    @JavascriptInterface
    public void nlistHide(String tok) { if (ok(tok)) { NativeList.hide(); } }

    /* Play review: the app knows when it was installed from Google Play, so the Play version shows only Google Play payment */
    @JavascriptInterface
    @SuppressWarnings("deprecation")
    public String installer(String tok) {
        if (!ok(tok)) { return ""; }
        try { String p = ctx.getPackageManager().getInstallerPackageName(ctx.getPackageName()); return p == null ? "" : p; } catch (Throwable e) { return ""; }
    }

    /* ----- MintooSuiteVPN (WireGuard) ----- */
    @JavascriptInterface
    public String vpnState(String tok) { return ok(tok) ? VpnHelper.state(ctx) : "{}"; }

    @JavascriptInterface
    public boolean vpnSave(String tok, String text) {
        if (!ok(tok) || text == null) { return false; }
        String host = "unknown server";
        for (String ln : text.split("\n")) { String t = ln.trim(); if (t.toLowerCase(java.util.Locale.US).startsWith("endpoint")) { int i = t.indexOf('='); if (i > 0) { host = t.substring(i + 1).trim(); } } }
        if (!askUser("Use this VPN server?", "All of this phone's internet traffic will go through:\n\n" + host + "\n\nOnly allow a server you set up or trust.")) { return false; }
        return VpnHelper.save(ctx, text);
    }

    /* security review: a native Yes/No the page cannot fake or skip (the page's JavaScript thread waits; the dialog runs on the UI thread) */
    private boolean askUser(final String title, final String msg) {
        final MainActivity a = MainActivity.cur;
        if (a == null) { return false; }
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        final boolean[] yes = { false };
        final android.app.AlertDialog[] dlg = { null };
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) { return false; } /* never block the UI thread */
        final boolean wasFg678 = WebHolder.isFg(); WebHolder.fg(false); /* the page waits for this answer, so the freeze watchdog must not rebuild it meanwhile */
        a.runOnUiThread(new Runnable() { @Override public void run() {
            try {
                dlg[0] = new android.app.AlertDialog.Builder(a).setTitle(title).setMessage(msg).setCancelable(true)
                    .setPositiveButton("Allow", new android.content.DialogInterface.OnClickListener() { @Override public void onClick(android.content.DialogInterface d, int w) { yes[0] = true; } })
                    .setNegativeButton("Cancel", null)
                    .setOnDismissListener(new android.content.DialogInterface.OnDismissListener() { @Override public void onDismiss(android.content.DialogInterface d) { done.countDown(); } })
                    .show();
            } catch (Throwable e) { done.countDown(); }
        } });
        boolean ok = false;
        try { ok = done.await(120, java.util.concurrent.TimeUnit.SECONDS); } catch (InterruptedException e) { ok = false; }
        if (!ok) { a.runOnUiThread(new Runnable() { @Override public void run() { try { if (dlg[0] != null) { dlg[0].dismiss(); } } catch (Throwable ignored) { } } }); yes[0] = false; }
        WebHolder.fg(wasFg678);
        return yes[0];
    }

    @JavascriptInterface
    public void vpnClear(String tok) { if (ok(tok)) { VpnHelper.clear(ctx); } }

    @JavascriptInterface
    public void vpnUp(String tok) {
        if (!ok(tok)) { return; }
        final MainActivity a = MainActivity.cur;
        if (a == null) { return; }
        a.runOnUiThread(new Runnable() { @Override public void run() { VpnHelper.up(a); } });
    }

    @JavascriptInterface
    public void vpnDown(String tok) { if (ok(tok)) { VpnHelper.down(ctx); } }

    /* ----- MSAATB AI reads aloud with the phone's own voice ----- */
    @JavascriptInterface
    public String ttsSpeak(String tok, String text, String lang) { return ok(tok) ? TtsHelper.speak(ctx, text, lang) : "no"; }

    @JavascriptInterface
    public boolean ttsBusy(String tok) { return ok(tok) && TtsHelper.busy(); }

    @JavascriptInterface
    public void ttsStop(String tok) { if (ok(tok)) { TtsHelper.stop(); } }
}
