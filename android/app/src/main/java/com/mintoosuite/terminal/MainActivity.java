package com.mintoosuite.terminal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/* the screen. The WebView itself lives in WebHolder so the background service can keep it running. */
public class MainActivity extends AppCompatActivity {
    static MainActivity cur;
    static final String CHANNEL = "mintoo_alerts";
    private static final String KEY_ALIAS = "mw_bio_key";
    private static final long RELOCK_MS = 30000L;
    private FrameLayout root;
    private View lockView;
    private long leftAt = 0L;
    private boolean night;

    FrameLayout rootView() { return root; }

    interface BioDo { String run(javax.crypto.Cipher c) throws Exception; }

    private static volatile long seenAt = 0L; private static volatile boolean shown = false;
    static boolean seenLately() { return shown || seenAt > 0L && android.os.SystemClock.elapsedRealtime() - seenAt < 120000L; }
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        try { CrashHelper.install(this); } catch (Throwable ignored) { }
        try { BillingHelper.start(getApplicationContext()); } catch (Throwable ignored) { }
        cur = this;
        night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        try { getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT); getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT); if (android.os.Build.VERSION.SDK_INT >= 29) { getWindow().setStatusBarContrastEnforced(false); getWindow().setNavigationBarContrastEnforced(false); } if (android.os.Build.VERSION.SDK_INT >= 28) { getWindow().getAttributes().layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES; } } catch (Throwable ignored) { } /* the grey band at the top stayed: status bar now fully transparent, the app draws under it */
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(!night);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(!night);

        root = new FrameLayout(this);
        root.setBackgroundColor(night ? 0xFF000000 : 0xFFF4F6FB); /* strip under the bottom bar = exact page colour, fully merged */
        setContentView(root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, 0, bars.right, Math.max(bars.bottom, ime.bottom)); /* app now runs edge to edge under the status bar like Binance; the page pads its own header */
            sat629 = Math.round(bars.top / getResources().getDisplayMetrics().density);
            try { if (WebHolder.alive()) { WebHolder.get(MainActivity.this).evaluateJavascript("document.documentElement.style.setProperty('--sat','" + sat629 + "px');window.__sat629=" + sat629 + ";", null); } } catch (Throwable ignored) { }
            return WindowInsetsCompat.CONSUMED;
        });
        createChannel();
        WebHolder.attach(this, root);
        try { if (BotService.live(this)) { Intent li = new Intent(this, BotService.class); if (android.os.Build.VERSION.SDK_INT >= 26) { startForegroundService(li); } else { startService(li); } } } catch (Throwable ignored) { } /* 3.3.6: start the always-connected service with the app */
        boolean fromAlert = getIntent() != null && (getIntent().hasExtra("mw_t") || getIntent().hasExtra("mw_k")); /* 3.2.3: a tapped alert goes straight to its coin chart, never via Home */
        if (fromAlert) { try { getSharedPreferences("mw_open", 0).edit().putBoolean("closed", false).commit(); } catch (Throwable ignored) { } } /* 3.4.0: an alert tap opens its coin, so it must not also trigger the go-Home start */
        boolean exited333 = false; try { exited333 = getSharedPreferences("mw_open", 0).getBoolean("closed", false); } catch (Throwable ignored) { } /* 3.3.3: only a deliberate exit (back on Home or Menu > Exit app) starts on Home; swipe-away, restart, minimise return to the last place */
        if (state == null && !fromAlert && exited333) { try { showSnap(); } catch (Throwable ignored) { } } /* picture of Home shows at once while the app loads */
        /* a fresh open (not a return from another app, not a restore after Android freed memory) starts on Home */
        if (state == null && !fromAlert && exited333) { try { WebView fw = WebHolder.get(this); fw.evaluateJavascript("window.__mwFresh&&window.__mwFresh()", null); } catch (Throwable ignored) { } }
        grabNotif(getIntent());
        if (fromAlert) { try { WebHolder.js("window.__mwNotifPoll&&window.__mwNotifPoll();"); } catch (Throwable ignored) { } }
        try { AdsHelper.start(this, root); } catch (Throwable ignored) { }
        if (lockOn()) { showLock(); }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (lockView != null) { moveTaskToBack(true); return; }
                final WebView w = WebHolder.alive() ? WebHolder.get(MainActivity.this) : null;
                if (w == null) { finish(); return; }
                try {
                    w.evaluateJavascript("(function(){try{return window.__mwBackStep&&window.__mwBackStep()?'1':'0'}catch(e){return '0'}})()", new android.webkit.ValueCallback<String>() {
                        @Override
                        public void onReceiveValue(String v) {
                            if (v != null && v.indexOf('1') >= 0) { return; }
                            if (v != null && v.indexOf('0') >= 0) { try { getSharedPreferences("mw_open", 0).edit().remove("u38").putBoolean("closed", true).apply(); } catch (Throwable ig2) { } try { w.evaluateJavascript("try{localStorage.setItem('mw_closedAt',String(Date.now()))}catch(e){}", null); } catch (Throwable ig) { } MainActivity.this.finish(); return; } /* 1.4: closing with Back = next open starts on Home */
                            if (w.canGoBack()) { w.goBack(); } else { try { getSharedPreferences("mw_open", 0).edit().remove("u38").putBoolean("closed", true).apply(); } catch (Throwable ig2) { } try { w.evaluateJavascript("try{localStorage.setItem('mw_closedAt',String(Date.now()))}catch(e){}", null); } catch (Throwable ig) { } MainActivity.this.finish(); }
                        }
                    });
                } catch (Throwable t) { if (w.canGoBack()) { w.goBack(); } else { finish(); } }
            }
        });
    }

    static android.widget.ImageView snapView;
    void showSnap() {
        java.io.File f = new java.io.File(getFilesDir(), "home_snap.jpg");
        android.graphics.Bitmap bm = !f.exists() || System.currentTimeMillis() - f.lastModified() > 7L * 86400000L ? null : android.graphics.BitmapFactory.decodeFile(f.getAbsolutePath());
        final android.widget.ImageView iv = new android.widget.ImageView(this);
        /* 3.5.2: with no picture yet a plain cover hides whatever window was left open last time */
        if (bm != null) { iv.setImageBitmap(bm); iv.setScaleType(android.widget.ImageView.ScaleType.FIT_START); }
        iv.setBackgroundColor(night ? 0xFF000000 : 0xFFF4F6FB);
        iv.setClickable(true);
        root.addView(iv, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        snapView = iv;
        iv.postDelayed(new Runnable() { @Override public void run() { hideSnap(); } }, 2500); /* leaves as soon as the real Home is drawn, at most 2.5 s */
    }
    static void hideSnap() {
        final android.widget.ImageView iv = snapView;
        if (iv == null) { return; }
        snapView = null;
        try {
            iv.post(new Runnable() { @Override public void run() {
                try { iv.animate().alpha(0f).setDuration(120).withEndAction(new Runnable() { @Override public void run() { try { android.view.ViewParent pr = iv.getParent(); if (pr instanceof android.view.ViewGroup) { ((android.view.ViewGroup) pr).removeView(iv); } } catch (Throwable ignored) { } } }).start(); } catch (Throwable t) { try { ((android.view.ViewGroup) iv.getParent()).removeView(iv); } catch (Throwable ignored) { } }
            } });
        } catch (Throwable ignored) { }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Media.onResult(requestCode, resultCode, data);
        if (requestCode == 7531 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            try {
                android.net.Uri u = data.getData();
                getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                getSharedPreferences("mw_store", 0).edit().putString("tree", u.toString()).apply();
            } catch (Exception ignored) { }
        }
        if (requestCode == VpnHelper.REQ) { VpnHelper.afterPrepare(this, resultCode == RESULT_OK); }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Media.onPerm(requestCode, grantResults);
    }

    @Override
    protected void onPause() {
        AdsHelper.pause();
        WebHolder.fg(false);
        super.onPause(); seenAt = android.os.SystemClock.elapsedRealtime(); shown = false;
        try { if (BotService.live(this)) { WebHolder.keepAlive(); } } catch (Throwable ignored) { } /* 2.7.1 prices keep flowing while minimised */
    }

    @Override
    protected void onResume() {
        super.onResume(); seenAt = android.os.SystemClock.elapsedRealtime(); shown = true;
        WebHolder.fg(true);
        AdsHelper.resume();
        try { PumpAlert.stopRing(); } catch (Throwable ignored) { } /* beep kept ringing after he opened the app */
        try { NativeAlerts.kick(); WebHolder.js("window.__back350&&window.__back350()"); } catch (Throwable ignored) { } /* 3.5: the page gets every current price at once */
    }

    /* a tapped notification carries its title and text; the page asks for them and opens that coin's chart */
    static int sat629 = 24;
    String notifJson;

    void grabNotif(Intent in) {
        try {
            if (in == null) { return; }
            String t = in.getStringExtra("mw_t"), b = in.getStringExtra("mw_b");
            if (t == null && b == null) { return; }
            org.json.JSONObject o = new org.json.JSONObject();
            o.put("t", t == null ? "" : t);
            o.put("b", b == null ? "" : b);
            String k = in.getStringExtra("mw_k"); if (k != null) { o.put("k", k); in.removeExtra("mw_k"); } /*the exact exchange and coin of a pump / dump alert (names like "O" were too short to find in the text) */
            notifJson = o.toString();
            try { PumpAlert.stopRing(); } catch (Throwable ignored) { }
            in.removeExtra("mw_t");
            in.removeExtra("mw_b");
        } catch (Exception ignored) { }
    }

    String takeNotif() {
        String s = notifJson;
        notifJson = null;
        return s == null ? "" : s;
    }

    @Override
    protected void onNewIntent(Intent in) {
        super.onNewIntent(in);
        try { PumpAlert.stopRing(); } catch (Throwable ignored) { }
        setIntent(in);
        grabNotif(in);
        try { WebHolder.js("window.__mwNotifPoll&&window.__mwNotifPoll();"); } catch (Throwable ignored) { }
    }

    @Override
    protected void onStart() {
        super.onStart();
        cur = this;
        try { if (root != null && (!WebHolder.alive() || WebHolder.get(this).getParent() != root)) { WebHolder.attach(this, root); } } catch (Throwable ignored) { }
        if (leftAt > 0 && lockOn() && lockView == null && SystemClock.elapsedRealtime() - leftAt > RELOCK_MS) { showLock(); }
    }

    @Override
    protected void onStop() {
        leftAt = SystemClock.elapsedRealtime();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        final boolean mine = cur == null || cur == this; /* 3.5.2: when a new screen is already open, the old one only leaves */
        if (!mine) { super.onDestroy(); return; }
        try { if (isFinishing() && !isChangingConfigurations()) { getSharedPreferences("mw_open", 0).edit().remove("u38").putBoolean("closed", true).commit(); } } catch (Throwable ignored) { } /* 3.4.0: swiped away / finished = closed, next open on Home */
        /* 3.3.3: the "closed" mark is now set only by a deliberate exit (back on Home, Menu > Exit app) */
        try { if (isFinishing() && !isChangingConfigurations() && WebHolder.alive()) { WebHolder.js("window.__mwFresh&&window.__mwFresh()"); } } catch (Throwable ignored) { } /* 3.5.2: closed = the page goes to Home now, so the next opening finds Home ready */
        if (cur == this) { cur = null; }
        AdsHelper.destroy();
        WebHolder.detach();
        if (!BotService.keep(this)) { WebHolder.destroy(); }
        super.onDestroy();
    }

    private void createChannel() { alertChannel(this); BotService.ensureChannel(this); }

    static void alertChannel(android.content.Context c) {
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            android.app.NotificationChannel ch = new android.app.NotificationChannel(CHANNEL, "Trading alerts", android.app.NotificationManager.IMPORTANCE_HIGH);
            ((android.app.NotificationManager) c.getSystemService(android.content.Context.NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
    }

    /* ---------- whole-app lock (fingerprint, face or the phone's PIN / pattern) ---------- */
    static final int LOCK_AUTH = BiometricManager.Authenticators.BIOMETRIC_WEAK | BiometricManager.Authenticators.DEVICE_CREDENTIAL;

    SharedPreferences lockPrefs() { return getSharedPreferences("mw_lock", MODE_PRIVATE); }

    boolean lockOn() { return lockPrefs().getBoolean("on", false); }

    boolean lockCanAuth() {
        try { return BiometricManager.from(this).canAuthenticate(LOCK_AUTH) == BiometricManager.BIOMETRIC_SUCCESS; } catch (Exception e) { return false; }
    }

    private void showLock() {
        if (lockView != null) { return; }
        if (!lockCanAuth()) { boolean none = false; try { none = BiometricManager.from(this).canAuthenticate(LOCK_AUTH) == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED; } catch (Exception ignored) { } if (none) { lockPrefs().edit().putBoolean("on", false).apply(); return; } } /* 3.6.0: a short fault of the sensor no longer switches the lock off */
        FrameLayout v = new FrameLayout(this);
        v.setBackgroundColor(night ? 0xFF000000 : 0xFFF2F2F7);
        v.setClickable(true);
        v.setFocusable(true);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        TextView t = new TextView(this);
        t.setText("MintooSuite is locked");
        t.setTextSize(22f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(night ? Color.WHITE : Color.BLACK);
        t.setGravity(Gravity.CENTER);
        TextView t2 = new TextView(this);
        t2.setText("Use your fingerprint, face or phone PIN to open it.");
        t2.setTextSize(15f);
        t2.setTextColor(night ? 0xFFAAAAAA : 0xFF555555);
        t2.setGravity(Gravity.CENTER);
        t2.setPadding(48, 16, 48, 32);
        Button b = new Button(this);
        b.setText("Unlock");
        b.setOnClickListener(x -> lockPrompt());
        col.addView(t);
        col.addView(t2);
        col.addView(b);
        v.addView(col, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        root.addView(v, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        lockView = v;
        v.post(this::lockPrompt);
    }

    private void hideLock() {
        if (lockView != null) { root.removeView(lockView); lockView = null; }
    }

    private void lockPrompt() {
        try {
            BiometricPrompt bp = new BiometricPrompt(this, ContextCompat.getMainExecutor(this), new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) { hideLock(); }

                @Override
                public void onAuthenticationError(int code, CharSequence msg) { }
            });
            bp.authenticate(new BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Unlock MintooSuite")
                    .setAllowedAuthenticators(LOCK_AUTH)
                    .build());
        } catch (Exception e) { } /* 3.6.0: stays locked; the Unlock button asks again */
    }

    /** Turn the lock on or off. The phone asks for the fingerprint or PIN first, so nobody else can change it. */
    void lockChange(final boolean on, final String cb) {
        runOnUiThread(() -> {
            if (!lockCanAuth()) { lockCb(cb, false, "Set a fingerprint, face or screen PIN in the phone settings first."); return; }
            try {
                BiometricPrompt bp = new BiometricPrompt(this, ContextCompat.getMainExecutor(this), new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) {
                        lockPrefs().edit().putBoolean("on", on).apply();
                        lockCb(cb, true, on ? "on" : "off");
                    }

                    @Override
                    public void onAuthenticationError(int code, CharSequence msg) { lockCb(cb, false, String.valueOf(msg)); }
                });
                bp.authenticate(new BiometricPrompt.PromptInfo.Builder()
                        .setTitle(on ? "Turn on app lock" : "Turn off app lock")
                        .setAllowedAuthenticators(LOCK_AUTH)
                        .build());
            } catch (Exception e) { lockCb(cb, false, "App lock is not available on this phone."); }
        });
    }

    /** Ask the phone for fingerprint, face or phone PIN once; used by the MintooSuite lock screen's fingerprint button. */
    void lockAuth(final String cb) {
        runOnUiThread(() -> {
            if (!lockCanAuth()) { lockCb(cb, false, "No fingerprint, face or screen lock is set on this phone."); return; }
            try {
                BiometricPrompt bp = new BiometricPrompt(this, ContextCompat.getMainExecutor(this), new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) { lockCb(cb, true, "ok"); }

                    @Override
                    public void onAuthenticationError(int code, CharSequence msg) { lockCb(cb, false, String.valueOf(msg)); }
                });
                bp.authenticate(new BiometricPrompt.PromptInfo.Builder()
                        .setTitle("Unlock MintooSuite")
                        .setAllowedAuthenticators(LOCK_AUTH)
                        .build());
            } catch (Exception e) { lockCb(cb, false, "Fingerprint is not available on this phone."); }
        });
    }

    static void lockCb(String cb, boolean ok, String data) {
        WebHolder.js("window.__mwLock&&window.__mwLock(" + org.json.JSONObject.quote(cb) + "," + ok + "," + org.json.JSONObject.quote(data == null ? "" : data) + ");");
    }

    /* ---------- wallet fingerprint (unchanged from v10.4) ---------- */
    static void jsCb(String cb, boolean ok, String data) {
        WebHolder.js("window.__mwBio&&window.__mwBio(" + org.json.JSONObject.quote(cb) + "," + ok + "," + org.json.JSONObject.quote(data == null ? "" : data) + ");");
    }

    boolean bioAvailable() {
        return BiometricManager.from(this).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS;
    }

    boolean bioHas() { return bioHas(""); }

    boolean bioHas(String slot) {
        return getSharedPreferences("mw_bio" + slot, MODE_PRIVATE).contains("ct");
    }

    void bioClear() { bioClear(""); }

    void bioClear(String slot) {
        getSharedPreferences("mw_bio" + slot, MODE_PRIVATE).edit().clear().apply();
        try {
            java.security.KeyStore ks = java.security.KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);
            if (ks.containsAlias(KEY_ALIAS + slot)) { ks.deleteEntry(KEY_ALIAS + slot); }
        } catch (Exception ignored) { }
    }

    private javax.crypto.SecretKey bioKey(String slot, boolean create) throws Exception {
        final String alias = KEY_ALIAS + slot;
        java.security.KeyStore ks = java.security.KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(alias)) { return (javax.crypto.SecretKey) ks.getKey(alias, null); }
        if (!create) { return null; }
        javax.crypto.KeyGenerator kg = javax.crypto.KeyGenerator.getInstance(android.security.keystore.KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        kg.init(new android.security.keystore.KeyGenParameterSpec.Builder(alias,
                android.security.keystore.KeyProperties.PURPOSE_ENCRYPT | android.security.keystore.KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setUserAuthenticationRequired(true)
                .setInvalidatedByBiometricEnrollment(true)
                .build());
        return kg.generateKey();
    }

    private void bioPrompt(javax.crypto.Cipher cipher, String title, final String cb, final BioDo action) {
        BiometricPrompt bp = new BiometricPrompt(this, ContextCompat.getMainExecutor(this), new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) {
                try { jsCb(cb, true, action.run(r.getCryptoObject().getCipher())); } catch (Exception e) { jsCb(cb, false, "Fingerprint failed."); }
            }

            @Override
            public void onAuthenticationError(int code, CharSequence msg) { jsCb(cb, false, String.valueOf(msg)); }
        });
        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setSubtitle("MintooSuite")
                .setNegativeButtonText("Use password")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .build();
        bp.authenticate(info, new BiometricPrompt.CryptoObject(cipher));
    }

    void bioSave(final String secret, final String cb) { bioSave("", secret, cb); }

    void bioSave(final String slot, final String secret, final String cb) {
        runOnUiThread(() -> {
            try {
                javax.crypto.Cipher c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
                c.init(javax.crypto.Cipher.ENCRYPT_MODE, bioKey(slot, true));
                bioPrompt(c, "Enable fingerprint", cb, cipher -> {
                    byte[] ct = cipher.doFinal(secret.getBytes("UTF-8"));
                    getSharedPreferences("mw_bio" + slot, MODE_PRIVATE).edit()
                            .putString("iv", android.util.Base64.encodeToString(cipher.getIV(), android.util.Base64.NO_WRAP))
                            .putString("ct", android.util.Base64.encodeToString(ct, android.util.Base64.NO_WRAP)).apply();
                    return "ok";
                });
            } catch (Exception e) { jsCb(cb, false, "Fingerprint is not available."); }
        });
    }

    void bioUnlock(final String cb) { bioUnlock("", cb); }

    void bioUnlock(final String slot, final String cb) {
        runOnUiThread(() -> {
            try {
                SharedPreferences sp = getSharedPreferences("mw_bio" + slot, MODE_PRIVATE);
                String ivs = sp.getString("iv", ""), cts = sp.getString("ct", "");
                javax.crypto.SecretKey key = ivs.isEmpty() || cts.isEmpty() ? null : bioKey(slot, false);
                if (key == null) { jsCb(cb, false, "Fingerprint is not set up."); return; }
                final byte[] ct = android.util.Base64.decode(cts, android.util.Base64.NO_WRAP);
                javax.crypto.Cipher c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
                c.init(javax.crypto.Cipher.DECRYPT_MODE, key, new javax.crypto.spec.GCMParameterSpec(128, android.util.Base64.decode(ivs, android.util.Base64.NO_WRAP)));
                bioPrompt(c, "Unlock with fingerprint", cb, cipher -> new String(cipher.doFinal(ct), "UTF-8"));
            } catch (android.security.keystore.KeyPermanentlyInvalidatedException e) {
                bioClear(slot);
                jsCb(cb, false, "Your fingerprints changed. Turn fingerprint on again with your password.");
            } catch (Exception e) { jsCb(cb, false, "Fingerprint is not available."); }
        });
    }

    /* ---------- permission helpers used by the first-start popup ---------- */
    void askNotifications() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
        } else {
            openNotificationSettings();
        }
    }

    void openNotificationSettings() {
        Intent i;
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            i = new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, getPackageName());
        } else {
            i = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:" + getPackageName()));
        }
        try { startActivity(i); } catch (Exception ignored) { }
    }

    void openOverlaySettings() {
        try { startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:" + getPackageName()))); } catch (Exception e) { openAppSettings(); }
    }

    void askRuntime(String[] perms) {
        try { androidx.core.app.ActivityCompat.requestPermissions(this, perms, 7790); } catch (Exception e) { openAppSettings(); }
    }

    void askBattery() {
        try {
            startActivity(new Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        } catch (Exception e) {
            try { startActivity(new Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)); } catch (Exception ignored) { openAppSettings(); }
        }
    }

    void openAppSettings() {
        try { startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:" + getPackageName()))); } catch (Exception ignored) { }
    }
}
