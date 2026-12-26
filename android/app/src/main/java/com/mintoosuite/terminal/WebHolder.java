package com.mintoosuite.terminal;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.MutableContextWrapper;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.webkit.WebViewAssetLoader;

/* one WebView for the whole process. The screen (MainActivity) only shows it; the background service keeps it alive. */
final class WebHolder {
    static final String HOST = "appassets.androidplatform.net";
    static final String TOKEN = java.util.UUID.randomUUID().toString();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WebView web;
    private static MutableContextWrapper wrap;
    private static Context app;

    private WebHolder() { }

    /* remember why the page was restarted, so the Doctor can say the exact cause */
    static void why(String r) {
        try { if (app != null) { app.getSharedPreferences("mw_why", 0).edit().putString("w", System.currentTimeMillis() + "|" + r).apply(); } } catch (Throwable ignored) { }
    }

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    static synchronized WebView get(Context any) {
        if (web != null) { return web; }
        app = any.getApplicationContext();
        wrap = new MutableContextWrapper(app);
        final WebView w = new WebView(wrap);
        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(app))
                .build();
        w.setVerticalScrollBarEnabled(false); w.setHorizontalScrollBarEnabled(false); /* 3.8.2: one thin line, drawn by the page */
        WebSettings s = w.getSettings();
        try { float fsc = w.getContext().getResources().getConfiguration().fontScale; s.setTextZoom(Math.max(85, Math.min(130, Math.round(fsc * 100)))); } catch (Throwable ignored) { } /* follow the phone's own font size up to 130%; the app's Text size setting goes to 200% on top, without breaking fixed tiles */
        s.setJavaScriptEnabled(true);
        s.setSupportZoom(true); s.setBuiltInZoomControls(true); s.setDisplayZoomControls(false); s.setUseWideViewPort(true);
        s.setDomStorageEnabled(true);
        /* smoother scrolling: draw the parts just outside the screen in advance (like native lists) */
        try { if (android.os.Build.VERSION.SDK_INT >= 23) { s.setOffscreenPreRaster(true); } } catch (Throwable ignored) { }
        try { s.setUserAgentString(s.getUserAgentString() + " MintooSuite/10.8 (Android app)"); } catch (Exception ignored) { }
        try { if (android.os.Build.VERSION.SDK_INT >= 26) { w.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false); } } catch (Exception ignored) { }
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        w.addJavascriptInterface(new Bridge(app), "MintooNative");
        w.setWebViewClient(new WebViewClient() {
            @SuppressLint("NewApi")
            @Override
            public boolean onRenderProcessGone(WebView view, android.webkit.RenderProcessGoneDetail detail) {
                try { why(detail != null && detail.didCrash() ? "engine crashed" : "android closed the page engine (low memory)"); } catch (Throwable ignored) { }
                try { if (view.getParent() instanceof ViewGroup) { ((ViewGroup) view.getParent()).removeView(view); } view.destroy(); } catch (Exception ignored) { }
                web = null;
                try { rebuild(); } catch (Throwable ignored) { }
                return true;
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (HOST.equals(u.getHost())) { return false; }
                if (!request.isForMainFrame() && !request.hasGesture()) { return true; }
                String sch = u.getScheme();
                if ("mailto".equals(sch) || "tel".equals(sch) || "sms".equals(sch) || "smsto".equals(sch) || "whatsapp".equals(sch)) {
                    try {
                        Intent i = new Intent("mailto".equals(sch) ? Intent.ACTION_SENDTO : Intent.ACTION_VIEW, u);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        app.startActivity(i);
                    } catch (Exception e) {
                        view.evaluateJavascript("window.__mwMailFail&&window.__mwMailFail();", null);
                    }
                    return true;
                }
                if ("http".equals(sch) || "https".equals(sch)) {
                    try {
                        Intent i = new Intent(Intent.ACTION_VIEW, u);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        app.startActivity(i);
                    } catch (Exception ignored) { }
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                try { view.evaluateJavascript("document.documentElement.style.setProperty('--sat','" + MainActivity.sat629 + "px');window.__sat629=" + MainActivity.sat629 + ";", null); } catch (Throwable ignored) { }
                if (url != null && url.startsWith("https://" + HOST + "/")) { view.evaluateJavascript("window.__mwTok='" + TOKEN + "';", null); }
            }
        });
        w.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, android.webkit.GeolocationPermissions.Callback cb) {
                if (origin == null || !(origin.equals("https://" + HOST) || origin.equals("https://" + HOST + "/"))) { cb.invoke(origin, false, false); return; }
                Media.geo(origin, cb);
            }

            @Override
            public void onPermissionRequest(final android.webkit.PermissionRequest req) {
                try {
                    if (req.getOrigin() == null || !HOST.equals(req.getOrigin().getHost())) { req.deny(); return; }
                    final java.util.ArrayList<String> ok = new java.util.ArrayList<String>();
                    String[] rs = req.getResources();
                    for (int i = 0; i < rs.length; i++) {
                        if (android.webkit.PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(rs[i])) { ok.add(rs[i]); }
                    }
                    if (ok.isEmpty()) { req.deny(); return; }
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            try { req.grant(ok.toArray(new String[0])); } catch (Exception ignored) { }
                        }
                    });
                } catch (Exception e) {
                    try { req.deny(); } catch (Exception ignored) { }
                }
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> cb, FileChooserParams params) {
                return Media.chooser(cb, params);
            }
        });
        web = w;
        watchNet();
        startWatchdog();
        w.loadUrl("https://" + HOST + "/assets/index.html");
        return w;
    }


    /* native freeze watchdog: asks the page a trivial question every 6 s; if the page has not answered for 25 s while it is on screen, reload it (at most 3 times in 10 minutes) */
    private static boolean wdOn = false;
    private static volatile boolean fgOn = false; /* after the app was closed, the bot service rebuilt the page and alerts went to the invisible page (beep, nothing to see): the app counts as on screen only after it is really opened */
    static boolean isFg() { return fgOn; }

    /* the watchdog only counts silence while the app is on the screen (not while you are in another app or the recorder) */
    static void fg(boolean on) {
        fgOn = on;
        wdLastOk = System.currentTimeMillis();
    }
    private static long wdLastOk = 0, wdWinStart = 0;
    private static int wdReloads = 0;

    static void startWatchdog() {
        if (wdOn) { return; }
        wdOn = true;
        wdLastOk = System.currentTimeMillis();
        try { Guard.start(app); } catch (Throwable ignored) { }
        MAIN.postDelayed(new Runnable() {
            @Override
            public void run() {
                try { wdTick(); } catch (Exception ignored) { }
                MAIN.postDelayed(this, 6000);
            }
        }, 40000);
    }

    private static void wdTick() {
        final WebView w = web;
        if (w == null) { return; }
        long now = System.currentTimeMillis();
        if (!w.isShown() || !fgOn) { wdLastOk = now; return; }
        if (now - wdLastOk > 90000) { /* 1.9.1: 90 s (was 45 s): a busy moment, e.g. right after coming back to the app, was taken for a dead page and the app rebuilt itself */
            if (now - wdWinStart > 600000) { wdWinStart = now; wdReloads = 0; }
            wdLastOk = now;
            why("page silent for 90 s: app restarted itself");
            try { rebuild(); } catch (Throwable ignored) { }
            if (false) {
                wdReloads++;
                why("watchdog reloaded the page (it was silent for 40 s)");
                try { w.reload(); } catch (Exception ignored) { }
            }
            return;
        }
        try {
            w.evaluateJavascript("(function(){return 1;})()", new ValueCallback<String>() {
                @Override
                public void onReceiveValue(String v) { wdLastOk = System.currentTimeMillis(); }
            });
        } catch (Exception ignored) { }
    }

    /* rebuild the page engine inside the running app (no process kill, so the app stays on screen and comes back by itself) */
    private static long lastRebuild = 0;
    static void rebuild() {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    long n = System.currentTimeMillis();
                    if (n - lastRebuild < 20000) { if (web == null) { MAIN.postDelayed(new Runnable() { @Override public void run() { if (web == null) { rebuild(); } } }, 20500 - (n - lastRebuild)); } return; } /* 3.6.0: a second crash within 20 s left the screen empty for good */
                    lastRebuild = n;
                    WebView old = web;
                    web = null;
                    if (old != null) {
                        try { if (old.getParent() instanceof ViewGroup) { ((ViewGroup) old.getParent()).removeView(old); } } catch (Exception ignored) { }
                        try { old.stopLoading(); } catch (Exception ignored) { }
                        try { old.destroy(); } catch (Exception ignored) { }
                    }
                    why("page engine rebuilt after it stopped answering");
                    wdLastOk = System.currentTimeMillis();
                    MainActivity a = MainActivity.cur;
                    if (a != null && !a.isFinishing()) { a.recreate(); } else if (app != null && BotService.keep(app)) { get(app); }
                } catch (Throwable ignored) { }
            }
        });
    }

    static boolean alive() { return web != null; }

    static void attach(android.app.Activity a, ViewGroup root) {
        WebView w = get(a);
        wrap.setBaseContext(a);
        if (w.getParent() instanceof ViewGroup) { ((ViewGroup) w.getParent()).removeView(w); }
        root.addView(w, 0, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    static void detach() {
        if (web == null) { return; }
        if (web.getParent() instanceof ViewGroup) { ((ViewGroup) web.getParent()).removeView(web); }
        if (wrap != null && app != null) { wrap.setBaseContext(app); }
        keepAlive();
    }

    /* keep page timers running while the app is in the background (alerts, prices, bot) */
    static void keepAlive() {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try { if (web != null) { web.onResume(); web.resumeTimers(); } } catch (Exception ignored) { }
            }
        });
    }

    /* 3.8.3: Android lets the page's own timers stand still some minutes after the app left the screen, while messages from here still arrive.
       So the service gives the page its clock: one short beat a second, never more than one waiting */
    private static volatile long beatAt = 0;
    static void beat() {
        if (fgOn || web == null) { return; }
        long n = System.currentTimeMillis(); if (beatAt > 0 && n - beatAt < 8000) { return; } beatAt = n;
        MAIN.post(new Runnable() { @Override public void run() { try { if (web != null) { web.evaluateJavascript("window.__beat383&&window.__beat383()", new ValueCallback<String>() { @Override public void onReceiveValue(String v) { beatAt = 0; } }); } else { beatAt = 0; } } catch (Throwable e) { beatAt = 0; } } });
    }

    static void destroy() {
        if (web == null) { return; }
        detach();
        try { web.destroy(); } catch (Exception ignored) { }
        web = null;
    }

    /* print or "Save as PDF" a page the app made (a saved bill, a shop poster) with Android's own print screen */
    private static WebView printer;
    static void print(final String html, final String title) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    final Context a = wrap != null ? wrap.getBaseContext() : null;
                    if (!(a instanceof android.app.Activity)) { return; }
                    final WebView pv = new WebView(a);
                    printer = pv;
                    pv.getSettings().setJavaScriptEnabled(false);
                    pv.setWebViewClient(new WebViewClient() {
                        @Override
                        public void onPageFinished(WebView view, String url) {
                            try {
                                android.print.PrintManager pm = (android.print.PrintManager) a.getSystemService(Context.PRINT_SERVICE);
                                String t = title == null || title.length() == 0 ? "MintooSuite" : title;
                                if (pm != null) { pm.print(t, view.createPrintDocumentAdapter(t), new android.print.PrintAttributes.Builder().build()); }
                            } catch (Throwable ignored) { }
                        }
                    });
                    pv.loadDataWithBaseURL("https://" + HOST + "/", html == null ? "" : html, "text/html", "UTF-8", null);
                } catch (Throwable ignored) { }
            }
        });
    }

    /* live prices for the page: at most one message waiting, so a busy page is never flooded */
    private static volatile long liveAt = 0; private static volatile String liveNext = null; /* the newest message waits here while the page is busy; it is never lost */
    static void jsLive(final String code) {
        long n = System.currentTimeMillis(); if (liveAt > 0 && n - liveAt < 3000) { liveNext = code; return; } liveNext = null; liveAt = n;
        MAIN.post(new Runnable() { @Override public void run() { try { if (web != null) { web.evaluateJavascript(code, new ValueCallback<String>() { @Override public void onReceiveValue(String v) { liveAt = 0; String x = liveNext; if (x != null) { liveNext = null; jsLive(x); } } }); } else { liveAt = 0; } } catch (Throwable e) { liveAt = 0; } } });
    }

    static void js(final String code) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (web != null) { web.evaluateJavascript(code, null); }
            }
        });
    }

    /* Android sometimes leaves the page thinking it is offline after Wi-Fi / mobile data / VPN changes.
 Listen to the phone's own network state and tell the page at once (this is what sets navigator.onLine). */
    private static boolean netOn;
    private static android.net.Network lastNet;
    private static volatile boolean lastUp;
    private static void tellNet(final boolean up) {
        lastUp = up;
        if (up) { NativeAlerts.kick(); }
        MAIN.post(new Runnable() { public void run() {
            try { if (web != null) { web.setNetworkAvailable(up); web.evaluateJavascript("window.__mwNet&&window.__mwNet(" + (up ? 1 : 0) + ");", null); } } catch (Throwable ignored) { }
        } });
    }
    private static void watchNet() {
        if (netOn || app == null) { return; }
        try {
            final android.net.ConnectivityManager cm = (android.net.ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) { return; }
            netOn = true;
            cm.registerDefaultNetworkCallback(new android.net.ConnectivityManager.NetworkCallback() {
                @Override public void onAvailable(android.net.Network n) { /* 3.5.2: another network (Wi-Fi to mobile data) needs new streams */
                    if (lastNet != null && !lastNet.equals(n)) { js("window.__nNew352=1"); }
                    lastNet = n; tellNet(true); }
                @Override public void onCapabilitiesChanged(android.net.Network n, android.net.NetworkCapabilities c) {
                    try { if (c.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)) { if (!lastUp) { tellNet(true); } } } catch (Throwable ignored) { }
                }
                @Override public void onLost(android.net.Network n) {
                    MAIN.postDelayed(new Runnable() { public void run() {
                        try { tellNet(cm.getActiveNetwork() != null); } catch (Throwable e) { tellNet(false); }
                    } }, 1500);
                }
            });
            tellNet(cm.getActiveNetwork() != null);
        } catch (Throwable ignored) { }
    }
}
