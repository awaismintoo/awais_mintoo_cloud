package com.mintoosuite.terminal;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/* 3.5: one live price engine for all five exchanges. It runs in the background service, not in the page, so prices and
   pump / dump alerts go on while the app is minimised or the screen is off.
   Each exchange has its own thread: one full price list first, then the exchange's own WebSocket stream. When a stream is
   silent or blocked, that exchange alone falls back to the full list every few seconds. One slow exchange never delays another.
   No Android classes here, so the whole engine is tested on a normal computer. */
final class LiveFeed {
    static final String[] EX = {"Binance", "MEXC", "Bybit", "Bitget", "OKX"};
    static final String KEYS = "bmygo"; /* one letter per exchange, same order (the Alert centre's setting) */

    interface Out {
        /* up, exchange, coin, why, price, volume, size of move, kind: P = real pump / dump, B = pullback after a pump, E = early start; ms = delay from the exchange's price to this alert */
        void alert(boolean up, String ex, String coin, String why, double px, double vol, double mv, char kind, int confirmed, boolean low, long startedMs, String info);
        /* 3.10: a move that rang is gone again within three minutes */
        void back(boolean up, String ex, String coin, double px, double from, int sec);
        void watched(String line);
        void log(String m);
    }

    static final class Q {
        final int e; final String coin; volatile double g = Double.NaN; /* change in 24 hours, % */ volatile double hi, lo; /* highest and lowest price of 24 hours, as the exchange gives them */ volatile double p; double vol, bid, ask, cv; volatile long t;
        final float[] rp = new float[180], rv = new float[180]; final int[] rt = new int[180]; int head = 0, n = 0;
        final float[] hv = new float[64], hp = new float[64]; int hn = 0; long ht = 0; /* the 24-hour money once a minute, for the last hour */ long firedUp, firedDn, earlyAt, holdAt; boolean holdUp; double firedUpP, firedDnP; int tierUp, tierDn;
        final float[] h5 = new float[49]; int n5; long t5; /* 3.10.1: a price every five minutes, four hours */
        Q(int e, String c) { this.e = e; coin = c; }
    }

    /* 3.10.1: how far the coin went in the last 2 to 4 hours before this move, %; when the app has not seen it that long, its change of 24 hours */
    private static double before(Q q, double from) { return q.n5 >= 24 ? (from / q.h5[0] - 1) * 100 : Double.isNaN(q.g) ? 0 : q.g; }
    static final class Cfg { double t1 = 4, t3 = 7, t5 = 10, floor = 250000; boolean pump = true, dump = true, early = true; String ex = KEYS; boolean streams = true; }

    volatile Cfg cfg = new Cfg();
    final Out out;
    final String[] ws, rest; /* addresses; tests replace them */
    final ConcurrentHashMap<String, Q> map = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Q[]> coins = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, double[]> pumped = new ConcurrentHashMap<>(); /* coin -> price where the pump began, time */
    private final ConcurrentHashMap<String, Long> firedCoin = new ConcurrentHashMap<>(), softAt = new ConcurrentHashMap<>(), earlyCoin = new ConcurrentHashMap<>();
    final long[] lastAt = new long[5]; final int[] msgs = new int[5]; final boolean[] live = new boolean[5]; final String[] err = {"", "", "", "", ""};
    private final WsLite[] cur = new WsLite[5];
    private volatile boolean on; private volatile int gen = 0;
    private volatile String[] watch = new String[0];
    private volatile long watchSent = 0; private volatile boolean watchDirty = false;
    private final long t0 = System.currentTimeMillis();
    int restMs = 4000;

    static final String[] WS = {"wss://fstream.binance.com/market/ws/!miniTicker@arr", "wss://contract.mexc.com/edge", "wss://stream.bybit.com/v5/public/linear", "wss://ws.bitget.com/v2/ws/public", "wss://ws.okx.com:8443/ws/v5/public"};
    static final String[] REST = {"https://fapi.binance.com/fapi/v1/ticker/24hr", "https://api.mexc.com/api/v1/contract/ticker", "https://api.bybit.com/v5/market/tickers?category=linear", "https://api.bitget.com/api/v2/mix/market/tickers?productType=USDT-FUTURES", "https://www.okx.com/api/v5/market/tickers?instType=SWAP"};

    /* 3.6.1: the exchanges' own second addresses; used in turn when the first one gives no connection at all (a refusal such as HTTP 403 or 451 is respected and never sent elsewhere) */
    static final String[] WS2 = {"", "", "wss://stream.bytick.com/v5/public/linear", "", ""};
    static final String[] REST2 = {"", "", "https://api.bytick.com/v5/market/tickers?category=linear", "", "https://openapi.okx.com/api/v5/market/tickers?instType=SWAP"};
    private final int[] restTry = new int[5], wsTry = new int[5];
    private static String pick(String[] own, String[] std, String[] second, int e, int t) { return own[e].equals(std[e]) && !second[e].isEmpty() && t % 2 == 1 ? second[e] : own[e]; }
    @SuppressWarnings("unchecked") private final List<String>[] names = new List[5];
    private volatile int wake = 0;

    LiveFeed(Out o) { this(o, WS, REST); }
    LiveFeed(Out o, String[] ws, String[] rest) { out = o; this.ws = ws; this.rest = rest; }

    synchronized void start() {
        if (on) { return; }
        on = true; final int g = ++gen;
        for (int i = 0; i < 5; i++) { final int e = i; Thread t = new Thread(new Runnable() { @Override public void run() { runEx(e, g); } }, "mw-feed-" + EX[i]); t.setDaemon(true); t.start(); }
        Thread t = new Thread(new Runnable() { @Override public void run() { keeper(g); } }, "mw-feed-keeper"); t.setDaemon(true); t.start();
    }

    synchronized void stop() { on = false; gen++; for (WsLite w : cur) { if (w != null) { w.close(); } } }

    /* after the phone wakes or the network changes, streams that went quiet are reopened at once instead of waiting for their time-out */
    void kick(long quietMs) { wake++; long n = System.currentTimeMillis(); for (int i = 0; i < 5; i++) { WsLite w = cur[i]; if (w != null && n - w.lastMsg > quietMs) { w.close(); } } }

    void setWatch(String csv) { watch = csv == null || csv.isEmpty() ? new String[0] : csv.split(","); watchDirty = true; }

    private boolean alive(int g) { return on && g == gen; }
    private static void nap(long ms) { try { Thread.sleep(ms); } catch (InterruptedException ignored) { } }

    private void keeper(int g) {
        int k = 0;
        while (alive(g)) {
            nap(250); k++;
            try {
                if (watchDirty && watch.length > 0) { watchDirty = false; watchSent = System.currentTimeMillis(); out.watched(line(watch)); }
                if (k % 60 == 0) { for (int i = 0; i < 5; i++) { WsLite w = cur[i]; if (w == null || i == 0) { continue; } try { w.send(i == 1 ? "{\"method\":\"ping\"}" : i == 2 ? "{\"op\":\"ping\"}" : "ping"); } catch (Throwable ignored) { } } }
            } catch (Throwable ignored) { }
        }
    }

    private void runEx(final int e, final int g) {
        int bad = 0; long full = 0;
        while (alive(g)) {
            if (cfg.ex.indexOf(KEYS.charAt(e)) < 0) { nap(1000); continue; }
            boolean ok = false;
            try { List<String> l = poll(e); ok = !l.isEmpty(); if (ok) { names[e] = l; full = System.currentTimeMillis(); err[e] = ""; if (cfg.streams) { stream(e, l, g); bad = live[e] ? 0 : bad + 1; } } }
            catch (Limited x) { err[e] = x.getMessage(); out.log(EX[e] + ": " + x.getMessage());
                /* 3.10.1: "too many questions" is about the lists only. The live stream asks nothing, so it is opened and kept during that time: no phone waits for prices */
                if (!x.country && cfg.streams && (e < 2 || names[e] != null)) { long until = System.currentTimeMillis() + x.wait; while (alive(g) && System.currentTimeMillis() < until) { try { stream(e, names[e] == null ? new ArrayList<String>() : names[e], g); } catch (Throwable ignored) { } live[e] = false; if (alive(g) && System.currentTimeMillis() < until) { nap(3000); } } }
                else { sleepAlive(g, x.wait, x.country); }
                continue; }
            catch (Throwable t) {
                String m = String.valueOf(t.getMessage()); err[e] = t instanceof java.net.UnknownHostException ? "address not found" : t instanceof java.net.SocketTimeoutException ? "no answer in time" : m; restTry[e]++; bad++;
                /* the list did not come, but the stream may still work: Binance and MEXC need no list, the others use the last one */
                if (cfg.streams && alive(g) && (e < 2 || names[e] != null)) { try { stream(e, names[e] == null ? new ArrayList<String>() : names[e], g); if (live[e]) { bad = 0; } } catch (Throwable ignored) { } }
            }
            live[e] = false;
            if (!alive(g)) { return; }
            nap(e == 0 && used0 > 1400 && (bad > 0 || !cfg.streams) ? 20000 : ok && cfg.streams ? Math.min(restMs, 300L << Math.min(bad, 4)) : restMs + (long) (Math.random() * 700));
        }
    }

    /* a refusal because of the country (403, 451) ends as soon as the network changes or the app comes back; "too many requests" always waits its full time */
    private void sleepAlive(int g, long ms, boolean country) { long end = System.currentTimeMillis() + ms, least = System.currentTimeMillis() + 5000; int w = wake; while (alive(g) && System.currentTimeMillis() < end) { nap(500); if (country && wake != w && System.currentTimeMillis() > least) { return; } } }

    static final class Limited extends Exception { final long wait; final boolean country; Limited(String m, long w, boolean c) { super(m); wait = w; country = c; } }

    private void stream(final int e, final List<String> l, final int g) throws Exception {
        final WsLite w = new WsLite(); cur[e] = w; final long born = System.currentTimeMillis();
        try {
            w.run(pick(ws, WS, WS2, e, wsTry[e]), 20000, new WsLite.Handler() {
                @Override public void open(final WsLite x) throws Exception {
                    if (e == 0) { return; }
                    if (e == 1) { x.send("{\"method\":\"sub.tickers\",\"param\":{},\"gzip\":true}"); return; }
                    Thread t = new Thread(new Runnable() { @Override public void run() { try { subscribe(e, x, l); } catch (Throwable ignored) { x.close(); } } }, "mw-sub"); t.setDaemon(true); t.start();
                }
                @Override public void message(String m) {
                    if (!alive(g) || !cfg.streams || cfg.ex.indexOf(KEYS.charAt(e)) < 0) { w.close(); return; }
                    int c = parse(e, m, false, null);
                    if (c > 0) { live[e] = true; seen(e); msgs[e]++; }
                    long n = System.currentTimeMillis();
                    /* answers without prices (only pongs), or once an hour for new listings: open again */
                    if (n - Math.max(lastAt[e], born) > 15000 || n - born > 3600000L) { w.close(); }
                }
            });
        } catch (Throwable t) { err[e] = String.valueOf(t.getMessage()); if (!String.valueOf(t.getMessage()).startsWith("handshake refused") && lastAt[e] < born) { wsTry[e]++; } }
        finally { w.close(); cur[e] = null; }
    }

    private void subscribe(int e, WsLite x, List<String> l) throws Exception {
        int step = e == 2 ? 10 : 50;
        for (int i = 0; i < l.size() && !x.closed; i += step) {
            StringBuilder b = new StringBuilder("{\"op\":\"subscribe\",\"args\":[");
            for (int k = i; k < Math.min(l.size(), i + step); k++) { if (k > i) { b.append(','); } b.append(e == 2 ? "\"tickers." + l.get(k) + "\"" : e == 3 ? "{\"instType\":\"USDT-FUTURES\",\"channel\":\"ticker\",\"instId\":\"" + l.get(k) + "\"}" : "{\"channel\":\"tickers\",\"instId\":\"" + l.get(k) + "\"}"); }
            x.send(b.append("]}").toString()); nap(e == 2 ? 60 : 130);
        }
    }

    /* 3.10: Binance counts all phones of one internet connection together (2,400 a minute, this list costs 40). When more than 1,400 are used, this phone asks four times less often */
    volatile int used0 = 0;
    /* full price list of one exchange */
    List<String> poll(int e) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(pick(rest, REST, REST2, e, restTry[e])).openConnection();
        c.setConnectTimeout(8000); c.setReadTimeout(10000); c.setRequestProperty("User-Agent", "MintooSuite"); c.setRequestProperty("Accept", "application/json");
        int code = c.getResponseCode();
        if (code == 418 || code == 429 || code == 403 || code == 451) { boolean ct = code == 451 || code == 403; long w = code == 451 ? 600000L : code == 429 ? 60000L : ct ? 120000L : 300000L; try { w = Math.max(w, 1000L * Long.parseLong(c.getHeaderField("Retry-After"))); } catch (Exception ignored) { } throw new Limited((ct ? "refused on this internet connection (HTTP " : "too many requests (HTTP ") + code + "), next try in " + w / 1000 + " s", w, ct); }
        if (code != 200) { throw new Exception("HTTP " + code); }
        if (e == 0) { try { used0 = Integer.parseInt(c.getHeaderField("X-MBX-USED-WEIGHT-1M")); } catch (Exception ignored) { used0 = 0; } }
        InputStream i = c.getInputStream(); String m = new String(WsLite.all(i), "UTF-8");
        ArrayList<String> l = new ArrayList<>(); int n = parse(e, m, true, l);
        if (n > 0) { seen(e); }
        return l;
    }

    /* ---- reading the answers: flat objects, scanned without building any tree (light on old phones) ---- */
    static String f(String m, int a, int b, String k) {
        String q = "\"" + k + "\":"; int i = m.indexOf(q, a); if (i < 0 || i >= b) { return ""; }
        i += q.length(); while (i < b && m.charAt(i) == ' ') { i++; }
        if (i < b && m.charAt(i) == '"') { int z = m.indexOf('"', i + 1); return z < 0 || z > b ? "" : m.substring(i + 1, z); }
        int z = i; while (z < b && ",}] ".indexOf(m.charAt(z)) < 0) { z++; } return m.substring(i, z);
    }
    static double d(String s) { if (s == null || s.isEmpty()) { return 0; } try { double v = Double.parseDouble(s); return Double.isNaN(v) || Double.isInfinite(v) ? 0 : v; } catch (Exception e) { return 0; } }

    int parse(int e, String m, boolean restAns, List<String> names) {
        if (m.length() < 20) { return 0; }
        int i = 0, n = m.length(), got = 0;
        if (!restAns || e != 0) { int k = m.indexOf(restAns && e == 2 ? "\"list\":" : "\"data\":"); if (e != 0) { if (k < 0) { return 0; } i = k + 6; } }
        String topic = e == 2 && !restAns ? f(m, 0, n, "topic") : "";
        while ((i = m.indexOf('{', i)) >= 0) {
            int dep = 0, z = i; boolean str = false;
            for (; z < n; z++) { char c = m.charAt(z); if (str) { if (c == '\\') { z++; } else if (c == '"') { str = false; } } else if (c == '"') { str = true; } else if (c == '{') { dep++; } else if (c == '}' && --dep == 0) { break; } }
            if (z >= n) { break; }
            if (one(e, m, i, z, restAns, topic, names)) { got++; }
            i = z + 1;
            while (i < n && m.charAt(i) == ' ') { i++; } if (e != 0 && i < n && m.charAt(i) != ',') { break; }
        }
        return got;
    }

    /* coins (or contracts) of 24 hours -> dollars at one fixed price, so that a price move alone never looks like traded money; when that price is renewed, the history is changed with it */
    private double money(String k, double cn, double usd, double tol) {
        if (!(cn > 0)) { return usd; } Q q = map.get(k); if (q == null) { return usd; }
        synchronized (q) {
            if (!(q.cv > 0)) { if (!(q.vol > 0)) { if (usd > 0) { q.cv = usd / cn; } return usd; } q.cv = q.vol / cn; }
            double x = usd > 0 ? usd / cn : q.cv, z = x / q.cv;
            if (Math.abs(z - 1) > tol) { q.cv = x; q.vol *= z; for (int i = 0; i < 180; i++) { q.rv[i] *= (float) z; } for (int i = 0; i < 64; i++) { q.hv[i] *= (float) z; } }
            return cn * q.cv;
        }
    }

    private boolean one(int e, String m, int a, int b, boolean r, String topic, List<String> names) {
        String s; double p, v = 0, bid = 0, ask = 0;
        switch (e) {
            case 0: s = f(m, a, b, r ? "symbol" : "s"); if (!s.endsWith("USDT") || s.indexOf('_') >= 0) { return false; } p = d(f(m, a, b, r ? "lastPrice" : "c")); v = d(f(m, a, b, r ? "quoteVolume" : "q")); break;
            case 1: s = f(m, a, b, "symbol"); if (!s.endsWith("_USDT")) { return false; } s = s.replace("_", ""); p = d(f(m, a, b, "lastPrice")); v = d(f(m, a, b, "amount24"));
                v = money("MEXC:" + s.substring(0, s.length() - 4), d(f(m, a, b, "volume24")), v, 0); /* the stream gives contracts only; the full list gives both */
                bid = d(f(m, a, b, "bid1")); ask = d(f(m, a, b, "ask1")); break;
            case 2: s = r ? f(m, a, b, "symbol") : topic.startsWith("tickers.") ? topic.substring(8) : ""; if (!s.endsWith("USDT")) { return false; } p = d(f(m, a, b, "lastPrice")); v = d(f(m, a, b, "turnover24h")); bid = d(f(m, a, b, "bid1Price")); ask = d(f(m, a, b, "ask1Price")); break;
            case 3: s = f(m, a, b, r ? "symbol" : "instId"); if (!s.endsWith("USDT")) { return false; } p = d(f(m, a, b, "lastPr")); v = d(f(m, a, b, "quoteVolume")); if (v <= 0) { v = d(f(m, a, b, "usdtVolume")); } bid = d(f(m, a, b, "bidPr")); ask = d(f(m, a, b, "askPr")); break;
            default: s = f(m, a, b, "instId"); if (!s.endsWith("-USDT-SWAP")) { return false; } if (names != null) { names.add(s); } s = s.substring(0, s.length() - 10) + "USDT"; p = d(f(m, a, b, "last")); { double cn = d(f(m, a, b, "volCcy24h")); v = money("OKX:" + s.substring(0, s.length() - 4), cn, cn * p, .2); } bid = d(f(m, a, b, "bidPx")); ask = d(f(m, a, b, "askPx"));
        }
        String coin = s.substring(0, s.length() - 4); if (coin.isEmpty()) { return false; }
        if (names != null && e != 4 && e >= 2) { names.add(s); } else if (names != null && e < 2) { names.add(s); }
        tick(e, coin, p, v, bid, ask, System.currentTimeMillis());
        /* 3.8.4: the change of the day, as each exchange gives it, so the lists can sort coins of every exchange */
        { double hh = d(f(m, a, b, e == 0 ? r ? "highPrice" : "h" : e == 1 ? "high24Price" : e == 2 ? "highPrice24h" : "high24h")), ll = d(f(m, a, b, e == 0 ? r ? "lowPrice" : "l" : e == 1 ? "lower24Price" : e == 2 ? "lowPrice24h" : "low24h")); if (hh > 0 || ll > 0) { Q q = map.get(EX[e] + ":" + coin); if (q != null) { if (hh > 0) { q.hi = hh; } if (ll > 0) { q.lo = ll; } } } }
        String c = e == 0 ? r ? f(m, a, b, "priceChangePercent") : f(m, a, b, "o") : e == 1 ? f(m, a, b, "riseFallRate") : e == 2 ? f(m, a, b, "price24hPcnt") : e == 3 ? f(m, a, b, "change24h") : f(m, a, b, "open24h");
        if (!c.isEmpty()) { Q q = map.get(EX[e] + ":" + coin); double x = d(c); if (q != null && q.p > 0) { if (e == 0 && !r || e == 4) { if (x > 0) { q.g = (q.p / x - 1) * 100; } } else { q.g = e == 0 ? x : x * 100; } } }
        return true;
    }

    private static final java.util.regex.Pattern EXCL = java.util.regex.Pattern.compile("^(USDC|FDUSD|TUSD|DAI|USDE|USD1|USDP|BUSD|PYUSD|EURI|EUR|AEUR|RLUSD|XUSD|BTCDOM|DEFI)$");

    void tick(int e, String coin, double p, double v, double bid, double ask, long now) {
        String k = EX[e] + ":" + coin; Q q = map.get(k);
        if (q == null) { if (!(p > 0)) { return; } q = new Q(e, coin); Q o = map.putIfAbsent(k, q); if (o != null) { q = o; } else { synchronized (coins) { Q[] c = coins.get(coin); Q[] n = c == null ? new Q[1] : java.util.Arrays.copyOf(c, c.length + 1); n[n.length - 1] = q; coins.put(coin, n); } } }
        synchronized (q) {
            if (v > 0) { q.vol = v; } if (bid > 0) { q.bid = bid; } if (ask > 0) { q.ask = ask; }
            if (!(p > 0)) { return; }
            if (q.p > 0 && (p / q.p > 6 || p / q.p < 1 / 6.0)) { q.n = 0; }
            if (q.vol > 0 && now - q.ht >= 60000) { if (q.hn == 64) { System.arraycopy(q.hv, 1, q.hv, 0, 63); System.arraycopy(q.hp, 1, q.hp, 0, 63); q.hn = 63; } q.hp[q.hn] = (float) p; q.hv[q.hn++] = (float) q.vol; q.ht = now; }
            if (now - q.t5 >= 300000) { if (q.n5 == 49) { System.arraycopy(q.h5, 1, q.h5, 0, 48); q.n5 = 48; } q.h5[q.n5++] = (float) p; q.t5 = now; }
            boolean same = p == q.p; q.p = p; q.t = now; if (q.hi > 0 && p > q.hi) { q.hi = p; } if (q.lo > 0 && p < q.lo) { q.lo = p; }
            int ti = (int) (now - t0), last = (q.head + 179) % 180;
            if (q.n > 0 && ti - q.rt[last] < 2000) { /* same 2-second slot: the newest price is always used for the check, the slot keeps its first price */ }
            else { q.rp[q.head] = (float) p; q.rv[q.head] = (float) q.vol; q.rt[q.head] = ti; q.head = (q.head + 1) % 180; if (q.n < 180) { q.n++; } }
            if (!after.isEmpty()) { follow10(q, p, now); }
            if (!same || q.holdAt > 0) { check(q, p, ti, now); }
        }
        for (String w : watch) { if (w.length() == k.length() && w.equals(k)) { watchDirty = true; break; } }
    }

    private static int idx(Q q, int i) { return (q.head - q.n + i + 360) % 180; }
    private static double rise(Q q, int win, int ti, double p) {
        if (q.n == 0 || ti - q.rt[idx(q, 0)] < win * .6) { return Double.NaN; }
        for (int i = 0; i < q.n; i++) { int j = idx(q, i); if (ti - q.rt[j] <= win) { return (p / mid(q, i) - 1) * 100; } }
        return Double.NaN;
    }
    /* 3.8.3: the price a move is measured from is the middle one of three samples: one odd trade can not look like a pump, nor like a dump a minute later */
    private static float mid(Q q, int i) { float b = q.rp[idx(q, i)]; if (q.n < 3) { return b; } int l = Math.max(0, Math.min(q.n - 3, i - 1)); float x = q.rp[idx(q, l)], y = q.rp[idx(q, l + 1)], z = q.rp[idx(q, l + 2)]; return Math.max(Math.min(x, y), Math.min(Math.max(x, y), z)); }
    /* {other exchanges with a fresh price of the same coin, how many of them go the same way}. A coin with the same name but another price is another coin */
    private int[] follow(Q q, double p, boolean up, int ti, long now) {
        int others = 0, conf = 0; double sg = up ? 1 : -1; Q[] all = coins.get(q.coin); if (all == null) { return new int[]{0, 0}; }
        for (Q o : all) { if (o == q || now - o.t > 60000 || !(o.p > 0) || o.p / p > 1.15 || o.p / p < 1 / 1.15) { continue; } others++; double x = rise(o, 60000, ti, o.p), y = rise(o, 180000, ti, o.p), best = Double.isNaN(x) ? y : Double.isNaN(y) ? x : up ? Math.max(x, y) : Math.min(x, y); if (!Double.isNaN(best) && best * sg >= 1.5) { conf++; } }
        return new int[]{others, conf};
    }
    /* dollars a minute in the last hour, without the last 3 minutes; 0 = not known yet (less than 10 minutes seen) */
    private static double hour(Q q, double avg) { int e = q.hn - 4; if (e < 9) { return 0; } return Math.max(avg * .5, (q.hv[e] - q.hv[0]) / (double) e); }
    private static double base(Q q) { return q.vol - (q.n > 0 && q.rv[idx(q, 0)] > 0 ? Math.max(0, q.vol - q.rv[idx(q, 0)]) : 0); }
    private static double burst(Q q, int win, int ti) { for (int i = q.n - 1; i >= 0; i--) { int j = idx(q, i); if (ti - q.rt[j] >= win) { return q.rv[j] > 0 ? Math.max(0, q.vol - q.rv[j]) : Double.NaN; } } return Double.NaN; }

    /* 3.9.0: the exchange was silent (phone asleep, network gone) for more than 15 seconds: until the prices are fresh again for 45 seconds a move may be minutes old */
    final long[] backAt = new long[5];
    private void seen(int e) { long n = System.currentTimeMillis(); if (lastAt[e] > 0 && n - lastAt[e] > (live[e] ? 15000 : 30000)) { backAt[e] = n; } lastAt[e] = n; }
    /* 3.9.0: in how many different 2-second steps of the last 30 seconds real money came in (each at least 2% of it). One blast that falls back is one or two steps; a real move is bought again and again. 0 when one step alone is more than 60% of all */
    private static int steps(Q q, int ti) { double all = 0, top = 0; double[] a = new double[20]; int c = 0; float nx = (float) q.vol; for (int i = q.n - 1; i >= 0 && c < 20; i--) { int j = idx(q, i); double x = Math.max(0, nx - q.rv[j]); if (q.rv[j] <= 0) { break; } nx = q.rv[j]; if (ti - q.rt[j] > 30000) { break; } a[c++] = x; all += x; top = Math.max(top, x); } if (all <= 0 || top > .6 * all) { return 0; } int k = 0; for (int i = 0; i < c; i++) { if (a[i] >= .02 * all) { k++; } } return k; }
    /* 3.9.0: did the price leave everything it did between 1 and 6 minutes ago? If not, it only moves inside its usual swing */
    private static boolean beyond(Q q, double p, boolean up, int ti) { double m = up ? 0 : Double.MAX_VALUE; int c = 0; for (int i = 0; i < q.n; i++) { if (ti - q.rt[idx(q, i)] < 60000) { break; } double x = mid(q, i); m = up ? Math.max(m, x) : Math.min(m, x); c++; } return c < 5 || (up ? p > m : p < m); }
    /* 3.9.0: what the price did in the 10 minutes after each ring, followed here so that it is right also while the page sleeps: {exchange, coin, up, time, price, best %, worst %, last seen} */
    static final class After { String ex, coin; boolean up, rang, back; long at, last, gone; double p, best, worst, from, end; }
    /* 3.10: the four signs of a stop hunt or a false start that a phone can measure. 89,446 past alerts of 470 coins, 2020 to 2025: pumps with none or one of them went on in 41 to 58 of 100 cases, with three or more in 31 to 46. For dumps the difference is small and not in every year, so a dump is held back only when no other exchange confirms it.
       1 the price is still 1 to 10% away from its 24-hour high (low); 2 the hour before went the other way (up to 5%); 3 not one busy minute in the half hour before: it comes out of nothing; 4 80 times the usual money or more: one blast */
    private static int weak(Q q, double p, boolean up, int wn, int ti, double b1, double avg) {
        int k = 0; double x = up ? q.hi > 0 ? (p / q.hi - 1) * 100 : 0 : q.lo > 0 ? (q.lo / p - 1) * 100 : 0; if (x < -1 && x > -10) { k++; }
        if (q.hn >= 50) { double s = p; for (int i = 0; i < q.n; i++) { if (ti - q.rt[idx(q, i)] <= wn * 60000) { s = mid(q, i); break; } } double h = (s / q.hp[Math.max(0, q.hn - 61)] - 1) * (up ? 100 : -100); if (h < 0 && h > -5) { k++; } }
        if (q.hn >= 20) { double m = 0; for (int i = Math.max(1, q.hn - 31); i < q.hn - wn - 1; i++) { m = Math.max(m, q.hv[i] - q.hv[i - 1]); } if (m < 4 * avg) { k++; } }
        if (avg * 1440 >= 250000 && !Double.isNaN(b1) && b1 >= 80 * avg) { k++; } return k; }
    final java.util.concurrent.ConcurrentLinkedDeque<After> after = new java.util.concurrent.ConcurrentLinkedDeque<>();
    private void follow10(Q q, double p, long now) { for (After a : after) { if (now - a.at > 600000) { break; } if ( a.coin.equals(q.coin) && a.ex.equals(EX[q.e])) { double x = (p / a.p - 1) * (a.up ? 100 : -100); a.best = Math.max(a.best, x); a.worst = Math.min(a.worst, x); a.last = now; a.end = x;
            /* 3.10: three quarters of the move are gone within three minutes: the alert is put right at once */
            if (a.rang && !a.back && now - a.at <= 180000 && a.from > 0 && (a.up ? p <= a.from + (a.p - a.from) * .25 : p >= a.from + (a.p - a.from) * .25)) { if (a.gone == 0) { a.gone = now; } if (now - a.gone < 3000) { continue; } a.back = true; out.back(a.up, a.ex, a.coin, p, a.p, (int) ((now - a.at) / 1000)); } else { a.gone = 0; } } } }
    String afters() { StringBuilder b = new StringBuilder("["); for (After a : after) { if (b.length() > 1) { b.append(','); } b.append("[\"").append(a.ex).append("\",\"").append(a.coin).append("\",").append(a.up ? 1 : 0).append(',').append(a.at).append(',').append(num(a.p)).append(',').append(Math.round(a.best * 100) / 100.0).append(',').append(Math.round(a.worst * 100) / 100.0).append(',').append(a.last).append(',').append(a.back ? 1 : 0).append(',').append(Math.round(a.end * 100) / 100.0).append(']'); } return b.append(']').toString(); }

    private void check(Q q, double p, int ti, long now) {
        double[] pk = pumped.get(q.coin); if (pk != null && p > pk[2] && now - pk[1] < 10800000) { pk[2] = p; } /* the top of the pump */
        if (EXCL.matcher(q.coin).matches() || q.vol < 20000) { return; } /* 3.8.4: no limit on the day any more (it was 250,000 and never proven): a small coin counts when real money comes into the move itself */
        Cfg c = cfg; double base = q.vol - (q.n > 0 && q.rv[idx(q, 0)] > 0 ? Math.max(0, q.vol - q.rv[idx(q, 0)]) : 0), avg = Math.max(base, 1) / 1440, b1 = burst(q, 60000, ti), b2 = burst(q, 120000, ti); boolean low = false;
        if (base < c.floor) { if (Double.isNaN(b1) || !(b1 >= 20000 && b1 >= 10 * avg || b2 >= 50000 && b1 >= 5 * avg)) { q.holdAt = 0; return; } low = true; }
        double d1 = rise(q, 60000, ti, p), d3 = rise(q, 180000, ti, p), d5 = rise(q, 300000, ti, p);
        double[][] W = {{d1, c.t1, 1}, {d3, c.t3, 3}, {d5, c.t5, 5}}; int tier = 0; boolean up = true; double mv = 0; int wn = 1;
        for (double[] w : W) { if (Double.isNaN(w[0]) || Math.abs(w[0]) < w[1]) { continue; } int tt = Math.abs(w[0]) >= 2 * w[1] ? 2 : 1; if (tt > tier) { tier = tt; up = w[0] > 0; mv = w[0]; wn = (int) w[2]; } }
        /* 3.6.1: rings earlier when it is most likely real. Measured on 460 coins and 515 days: 2.5% in a minute with at least 10 times the normal money became a full 4% move in more than 3 of 4 cases, with 30 times in about 8 of 10 (at 1.5% only in 4 of 10). The last 20 seconds must run at 30 times */
        boolean soon = false; int[] fw = null;
        if (tier == 0 && !Double.isNaN(d1) && Math.abs(d1) >= Math.min(2.5, c.t1) && !Double.isNaN(b1) && b1 >= 10 * avg && b1 >= 20000) {
            /* 3.8.3: a coin that other exchanges list too rings at 2.5% as soon as one of them goes with it; a coin of one exchange alone still needs the 30 times in the last 20 seconds */
            fw = follow(q, p, d1 > 0, ti, now); if (fw[1] > 0 || !low && fw[0] == 0 && burst(q, 20000, ti) * 3 >= 30 * avg) { tier = 1; up = d1 > 0; mv = d1; wn = 1; soon = true; }
        }
        /* 3.8.3: a steady move: 4% in 3 minutes, still going, ten times the usual money all the time and at least one other exchange with it. Before, it was missed until 7% */
        if (tier == 0 && !low && !Double.isNaN(d3) && Math.abs(d3) >= 4 && !Double.isNaN(d1) && d1 * d3 > 0 && Math.abs(d1) >= .8) { double b3 = burst(q, 180000, ti); if (!Double.isNaN(b3) && b3 >= 30 * avg && b3 >= 60000 && follow(q, p, d3 > 0, ti, now)[1] > 0) { tier = 1; up = d3 > 0; mv = d3; wn = 3; soon = true; } }
        double sg = up ? 1 : -1;
        if (tier > 0) {
            if (!Double.isNaN(d3) && d3 * sg < 0 || !Double.isNaN(d1) && d1 * sg <= 0) { tier = 0; }
            double mx = p, mn = p; int from = ti; for (int i = 0; i < q.n; i++) { int j = idx(q, i); if (ti - q.rt[j] <= 180000) { mx = Math.max(mx, q.rp[j]); mn = Math.min(mn, q.rp[j]); } }
            if (mx > mn && (up ? mx - p : p - mn) / (mx - mn) > .33) { tier = 0; } /* gave back a third of the move = over */
        }
        if (tier == 0) { q.holdAt = 0; early(q, p, ti, now, d1, b1, avg, low); return; }
        if (up ? !c.pump : !c.dump) { q.holdAt = 0; return; }
        long f = up ? q.firedUp : q.firedDn; double fp = up ? q.firedUpP : q.firedDnP; int ft = up ? q.tierUp : q.tierDn;
        boolean further = fp > 0 && now - f >= 120000 && (up ? p / fp - 1 : 1 - p / fp) * 100 >= c.t1;
        if (now - f < 900000 && tier <= ft && !further) { q.holdAt = 0; return; }
        fw = follow(q, p, up, ti, now); int others = fw[0], conf = fw[1];
        /* 3.8.3: with no other exchange behind it, the move must stand for one second: a single trade does not ring */
        /* 3.9.0: money in at least 5 different steps of the last 30 seconds = many buyers: it rings at once. One or two blasts must first stand for 8 seconds (LISTA, 25 Dec: $20,000 in 2 seconds, gone after 6) */
        int st = steps(q, ti); int wk = weak(q, p, up, wn, ti, b1, avg), wait = conf > 0 ? st < 5 ? 2000 : 0 : wk == 2 || wk > 2 && tier > 1 ? 20000 : st < 5 ? 8000 : 1000; /* 3.10.1: when another exchange goes the same way, the alert no longer waits 8 or 20 seconds (TAC, 26 Dec: it rang when the fall was over) */
        if (wait > 0) { if (q.holdAt == 0 || q.holdUp != up || now - q.holdAt > 30000) { q.holdAt = now; q.holdUp = up; return; } if (now - q.holdAt < wait) { return; } }
        q.holdAt = 0;
        String ck = q.coin + (up ? "+" : "-"); Long fc = firedCoin.get(ck);
        if (up) { q.firedUp = now; q.firedUpP = p; q.tierUp = tier; } else { q.firedDn = now; q.firedDnP = p; q.tierDn = tier; }
        synchronized (firedCoin) { fc = firedCoin.get(ck); if (fc != null && now - fc < 600000 && !further) { return; } firedCoin.put(ck, now); }
        /* where did the move begin: the first sample that already went 20% of the way */
        double lo = up ? Double.MAX_VALUE : 0; int start = ti;
        for (int i = 0; i < q.n; i++) { int j = idx(q, i); if (ti - q.rt[j] <= wn * 60000) { lo = up ? Math.min(lo, q.rp[j]) : Math.max(lo, q.rp[j]); } }
        for (int i = 0; i < q.n; i++) { int j = idx(q, i); if (ti - q.rt[j] <= wn * 60000 && Math.abs(q.rp[j] - lo) <= Math.abs(p - lo) * .15) { start = q.rt[j]; } } /* last moment before the move left its base */
        char kind = 'P'; double[] pu = pumped.get(q.coin);
        if (!up && conf == 0 && pu != null && now - pu[1] < 10800000 && p > pu[0] + (pu[2] - pu[0]) * .25) { kind = 'B'; } /* 3.5.2: in the 3 hours after a pump a fall counts as a dump only when three quarters of the pump are gone */
        boolean soft = false, apart = false, thinm = false, usual = false, gap = false, calm = false, inside = false, tiny = false, slept = false, hunt = false;
        /* 3.8.3: a pump on one exchange alone rings only with real money of its own: ten times the usual and $50,000 in the minute, or thirty times and $20,000. Otherwise it is listed and watched, and rings the moment another exchange follows */
        if (up && kind == 'P' && others > 0 && conf == 0 && !(b1 >= 10 * avg && b1 >= 50000 || b1 >= 30 * avg && b1 >= 20000)) { kind = 'B'; soft = true; }
        /* 3.8.3: real money first: a move of a few hundred dollars is no pump (SOLC, 25 Dec: 6% with $2,600 in a quarter of an hour) */
        if (kind == 'P' && conf == 0 && !Double.isNaN(b1) && b1 < 20000 && !(burst(q, 180000, ti) >= 40000)) { kind = 'B'; soft = true; thinm = true; }
        /* 3.10.1: three reasons to stay silent are gone (a rebound, no more money than in the last hour, a pullback in a rising coin). On 89,446 past alerts exactly these moves went on more often than the ones that rang: with them only 42 of 100 pumps and 58 of 100 dumps that went on 3% or more were rung, without them 87 and 96.
           New: a fast minute inside a long climb or fall that makes no new high (low) of the day is no pump (dump), it is bullish (bearish): listed (ME, 26 Dec). A dump of that kind went on in 34 of 100 cases only */
        double pace = hour(q, avg), over = Double.isNaN(b1) || pace <= 0 ? Double.NaN : b1 / pace, gone = before(q, lo) * sg;
        if (kind == 'P' && tier < 2 && gone >= 8 && (up ? q.hi > 0 && p < q.hi * .9995 : q.lo > 0 && p > q.lo * 1.0005)) { kind = 'B'; soft = true; calm = true; }
        if (kind == 'P' && tier < 2 && pace <= 0 && !Double.isNaN(b1) && b1 < 10 * avg) { kind = 'B'; soft = true; usual = true; }
        /* 3.9.0: inside the swing of its own last minutes = no pump (CATI, BIRB, EVAA, 25 Dec) */
        if (kind == 'P' && tier < 2 && !beyond(q, p, up, ti)) { kind = 'B'; soft = true; inside = true; }
        /* 3.9.0: a small coin needs a day of $50,000, money in 4 different steps, and another exchange with it or $50,000 in the minute (GLXY, LQTY, 25 Dec) */
        if (kind == 'P' && low && (base < 50000 || st < 4 || conf == 0 && b1 < 50000)) { kind = 'B'; soft = true; tiny = true; }
        /* 3.10: three or more signs of a stop hunt: listed with the reason, no ring (UNITAS, 26 Dec: -4.3% in 2 minutes and back a minute later) */
        if (kind == 'P' && tier < 2 && wk >= 3 && (up || conf == 0)) { kind = 'B'; soft = true; hunt = true; }
        if (kind == 'P' && now - backAt[q.e] < 45000) { kind = 'B'; soft = true; slept = true; }
        /* 3.8.4: a small coin whose buyers and sellers are far apart can not be left at a fair price */
        if (kind == 'P' && low && q.e >= 2 && q.bid > 0 && q.ask > 0 && (q.ask - q.bid) / q.ask > .015) { kind = 'B'; soft = true; gap = true; }
        /* 3.8.3: only the last trade jumped, the buyers (or sellers) stayed where they were: a wide gap, not a move. Bybit, Bitget and OKX send both sides live */
        if (kind == 'P' && conf == 0 && q.e >= 2 && q.bid > 0 && q.ask > 0 && Math.abs((up ? q.bid : q.ask) / lo - 1) * 100 < Math.abs(p / lo - 1) * 50) { kind = 'B'; soft = true; apart = true; }
        if (!up && kind == 'P' && others > 0 && conf == 0) { kind = 'B'; soft = true; } /* the other exchanges do not fall with it: one thin book, not a dump */
        if (kind == 'P' && !low && !Double.isNaN(b1) && b1 < 1.5 * avg) { kind = 'B'; soft = true; } /* no money behind the move: listed, but the phone does not ring */
        if (soft) { /* not confirmed yet: keep looking, so that it rings as soon as the others or the money follow */
            if (up) { q.firedUp = 0; q.tierUp = 0; } else { q.firedDn = 0; q.tierDn = 0; } firedCoin.remove(ck);
            Long so = softAt.get(ck); if (so != null && now - so < 120000) { return; } softAt.put(ck, now);
        }
        if (up && kind == 'P') { pumped.put(q.coin, new double[]{lo, now, p}); } /* only a confirmed pump counts for the pullback rule */
        String why = String.format(Locale.US, "%+.1f%% in %d min", mv, wn) + (low ? " · small coin" : "") + (!low && !Double.isNaN(b1) && b1 < 1.5 * avg ? " · little volume behind it" : "") + (q.bid > 0 && q.ask > 0 && (q.ask - q.bid) / q.ask > .01 ? " · wide buy/sell gap" : "") + (others > 0 ? conf > 0 ? " · confirmed on " + (conf + 1) + " exchanges" : " · only on " + EX[q.e] + " so far" : "") + (apart ? " · only on a single trade, " + (up ? "buyers" : "sellers") + " did not follow" : "") + (gap ? " · buyers and sellers too far apart" : "") + (inside ? " · inside its swing of the last minutes" : "") + (tiny ? " · too little money for a small coin" : "") + (hunt ? " · looks like a stop hunt (" + wk + " of 4 signs)" : "") + (slept ? " · the phone was offline, may be old" : "") + (calm ? up ? " · bullish, no pump: a long climb without a new high" : " · bearish, no dump: a long fall without a new low" : "") + (thinm ? " · too little money in it" : "") + (usual ? " · too little money for a coin just seen" : "") + (kind == 'B' && !up && pu != null && now - pu[1] < 10800000 ? " · pullback after a pump" : "");
        String info = (Double.isNaN(b1) ? "?" : String.valueOf(Math.round(b1 / avg))) + "x " + (Double.isNaN(over) ? "" : "hour" + Math.round(over) + "x ") + conf + "/" + others + (soon ? " soon" : "") + (low ? " thin" : "") + " s" + st + " w" + wk + " $" + Math.round(Double.isNaN(b1) ? 0 : b1 / 1000) + "k";
        { After a = new After(); a.ex = EX[q.e]; a.coin = q.coin; a.up = up; a.at = now; a.last = now; a.p = p; a.rang = kind == 'P'; a.from = lo; after.addFirst(a); while (after.size() > 80) { after.pollLast(); } }
        out.alert(up, EX[q.e], q.coin, why, p, q.vol, Math.abs(mv), kind, conf, low, now - (ti - start), info);
    }

    /* the first seconds of a move: much faster than this coin normally moves, with at least three times its normal money behind it */
    private void early(Q q, double p, int ti, long now, double d1, double b1, double avg, boolean low) {
        if (!cfg.early || now - q.earlyAt < 600000 || q.n < 36 || Double.isNaN(b1) || b1 < 3 * avg || b1 < 20000) { return; }
        double a = rise(q, 16000, ti, p); if (Double.isNaN(a) || Math.abs(a) < 1.5 || Double.isNaN(d1) || d1 * a <= 0) { return; }
        double sum = 0; int n = 0; for (int i = 8; i < q.n - 8; i++) { int x = idx(q, i), y = idx(q, i - 8); sum += Math.abs(q.rp[x] / q.rp[y] - 1) * 100; n++; }
        if (n < 20 || Math.abs(a) < 5 * sum / n) { return; }
        if (steps(q, ti) < 3 || low && base(q) < 50000) { return; } /* 3.9.0: one blast is no start of a move */
        String ck = q.coin + (a > 0 ? "+" : "-"); Long fc = firedCoin.get(ck), ec = earlyCoin.get(ck); if (fc != null && now - fc < 600000 || ec != null && now - ec < 600000) { return; }
        q.earlyAt = now; earlyCoin.put(ck, now);
        out.alert(a > 0, EX[q.e], q.coin, String.format(Locale.US, "%+.1f%% in 15 s · early start", a), p, q.vol, Math.abs(a), 'E', 0, low, now - 16000, "");
    }

    /* "Binance:BTC=104055.3@age" for the page */
    static String num(double p) { String s = String.valueOf(p); if (s.indexOf('E') >= 0) { s = new java.math.BigDecimal(s).toPlainString(); } return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s; }
    String line(String[] keys) { long n = System.currentTimeMillis(); StringBuilder b = new StringBuilder(); for (String k : keys) { Q q = map.get(k); if (q != null && q.p > 0) { if (b.length() > 0) { b.append(';'); } b.append(k).append('=').append(num(q.p)).append('@').append(n - q.t); } } return b.toString(); }
    /* every coin of every exchange, for the moment the page comes back */
    String snapshot() { long n = System.currentTimeMillis(); Collection<Q> l = map.values(); StringBuilder b = new StringBuilder(l.size() * 34); for (Q q : l) { if (n - q.t < 60000 && q.p > 0) { b.append("BMYGO".charAt(q.e)).append(q.coin).append('=').append(num(q.p)).append(',').append(Math.round(q.vol)).append(',').append(n - q.t); if (!Double.isNaN(q.g)) { b.append(',').append(Math.round(q.g * 100) / 100.0); } b.append(';'); } } return b.toString(); }
    String status() { long n = System.currentTimeMillis(); StringBuilder b = new StringBuilder("{"); int[] c = new int[5]; for (Q q : map.values()) { c[q.e]++; } for (int i = 0; i < 5; i++) { b.append(i > 0 ? "," : "").append('"').append(EX[i]).append("\":{\"live\":").append(live[i]).append(",\"age\":").append(lastAt[i] == 0 ? -1 : Math.max(0, System.currentTimeMillis() - lastAt[i])).append(",\"msgs\":").append(msgs[i]).append(",\"coins\":").append(c[i]).append(",\"err\":\"").append(err[i] == null ? "" : err[i].replace("\\", "").replace("\"", "'").replace("\n", " ")).append("\"}"); } return b.append("}").toString(); }
}
