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
        void alert(boolean up, String ex, String coin, String why, double px, double vol, double mv, char kind, int confirmed, boolean low, long startedMs);
        void watched(String line);
        void log(String m);
    }

    static final class Q {
        final int e; final String coin; volatile double p; double vol, bid, ask, cv; volatile long t;
        final float[] rp = new float[180], rv = new float[180]; final int[] rt = new int[180]; int head = 0, n = 0;
        long firedUp, firedDn, earlyAt; double firedUpP, firedDnP; int tierUp, tierDn;
        Q(int e, String c) { this.e = e; coin = c; }
    }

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
            catch (Limited x) { err[e] = x.getMessage(); out.log(EX[e] + ": " + x.getMessage()); sleepAlive(g, x.wait, x.country); continue; }
            catch (Throwable t) {
                String m = String.valueOf(t.getMessage()); err[e] = t instanceof java.net.UnknownHostException ? "address not found" : t instanceof java.net.SocketTimeoutException ? "no answer in time" : m; restTry[e]++; bad++;
                /* the list did not come, but the stream may still work: Binance and MEXC need no list, the others use the last one */
                if (cfg.streams && alive(g) && (e < 2 || names[e] != null)) { try { stream(e, names[e] == null ? new ArrayList<String>() : names[e], g); if (live[e]) { bad = 0; } } catch (Throwable ignored) { } }
            }
            live[e] = false;
            if (!alive(g)) { return; }
            nap(ok && cfg.streams ? Math.min(restMs, 300L << Math.min(bad, 4)) : restMs);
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
                    if (!alive(g)) { w.close(); return; }
                    int c = parse(e, m, false, null);
                    if (c > 0) { live[e] = true; lastAt[e] = System.currentTimeMillis(); msgs[e]++; }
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

    /* full price list of one exchange */
    List<String> poll(int e) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(pick(rest, REST, REST2, e, restTry[e])).openConnection();
        c.setConnectTimeout(8000); c.setReadTimeout(10000); c.setRequestProperty("User-Agent", "MintooSuite"); c.setRequestProperty("Accept", "application/json");
        int code = c.getResponseCode();
        if (code == 418 || code == 429 || code == 403 || code == 451) { boolean ct = code == 451 || code == 403; long w = code == 451 ? 600000L : code == 429 ? 60000L : ct ? 120000L : 300000L; try { w = Math.max(w, 1000L * Long.parseLong(c.getHeaderField("Retry-After"))); } catch (Exception ignored) { } throw new Limited((ct ? "refused on this internet connection (HTTP " : "too many requests (HTTP ") + code + "), next try in " + w / 1000 + " s", w, ct); }
        if (code != 200) { throw new Exception("HTTP " + code); }
        InputStream i = c.getInputStream(); String m = new String(WsLite.all(i), "UTF-8");
        ArrayList<String> l = new ArrayList<>(); int n = parse(e, m, true, l);
        if (n > 0) { lastAt[e] = System.currentTimeMillis(); }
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

    private boolean one(int e, String m, int a, int b, boolean r, String topic, List<String> names) {
        String s; double p, v = 0, bid = 0, ask = 0;
        switch (e) {
            case 0: s = f(m, a, b, r ? "symbol" : "s"); if (!s.endsWith("USDT") || s.indexOf('_') >= 0) { return false; } p = d(f(m, a, b, r ? "lastPrice" : "c")); v = d(f(m, a, b, r ? "quoteVolume" : "q")); break;
            case 1: s = f(m, a, b, "symbol"); if (!s.endsWith("_USDT")) { return false; } s = s.replace("_", ""); p = d(f(m, a, b, "lastPrice")); v = d(f(m, a, b, "amount24"));
                { double cn = d(f(m, a, b, "volume24")); Q x = map.get("MEXC:" + s.substring(0, s.length() - 4)); if (v > 0 && cn > 0) { if (x == null) { tick(1, s.substring(0, s.length() - 4), p, v, 0, 0, System.currentTimeMillis()); x = map.get("MEXC:" + s.substring(0, s.length() - 4)); } if (x != null) { x.cv = v / cn; } } else if (cn > 0 && x != null && x.cv > 0) { v = cn * x.cv; } } /* the stream gives contracts only; the full list gives both, so the money value is known */
                bid = d(f(m, a, b, "bid1")); ask = d(f(m, a, b, "ask1")); break;
            case 2: s = r ? f(m, a, b, "symbol") : topic.startsWith("tickers.") ? topic.substring(8) : ""; if (!s.endsWith("USDT")) { return false; } p = d(f(m, a, b, "lastPrice")); v = d(f(m, a, b, "turnover24h")); bid = d(f(m, a, b, "bid1Price")); ask = d(f(m, a, b, "ask1Price")); break;
            case 3: s = f(m, a, b, r ? "symbol" : "instId"); if (!s.endsWith("USDT")) { return false; } p = d(f(m, a, b, "lastPr")); v = d(f(m, a, b, "quoteVolume")); if (v <= 0) { v = d(f(m, a, b, "usdtVolume")); } bid = d(f(m, a, b, "bidPr")); ask = d(f(m, a, b, "askPr")); break;
            default: s = f(m, a, b, "instId"); if (!s.endsWith("-USDT-SWAP")) { return false; } if (names != null) { names.add(s); } s = s.substring(0, s.length() - 10) + "USDT"; p = d(f(m, a, b, "last")); v = d(f(m, a, b, "volCcy24h")) * p; bid = d(f(m, a, b, "bidPx")); ask = d(f(m, a, b, "askPx"));
        }
        String coin = s.substring(0, s.length() - 4); if (coin.isEmpty()) { return false; }
        if (names != null && e != 4 && e >= 2) { names.add(s); } else if (names != null && e < 2) { names.add(s); }
        tick(e, coin, p, v, bid, ask, System.currentTimeMillis());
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
            boolean same = p == q.p; q.p = p; q.t = now;
            int ti = (int) (now - t0), last = (q.head + 179) % 180;
            if (q.n > 0 && ti - q.rt[last] < 2000) { /* same 2-second slot: the newest price is always used for the check, the slot keeps its first price */ }
            else { q.rp[q.head] = (float) p; q.rv[q.head] = (float) q.vol; q.rt[q.head] = ti; q.head = (q.head + 1) % 180; if (q.n < 180) { q.n++; } }
            if (!same) { check(q, p, ti, now); }
        }
        for (String w : watch) { if (w.length() == k.length() && w.equals(k)) { watchDirty = true; break; } }
    }

    private static int idx(Q q, int i) { return (q.head - q.n + i + 360) % 180; }
    private static double rise(Q q, int win, int ti, double p) {
        if (q.n == 0 || ti - q.rt[idx(q, 0)] < win * .6) { return Double.NaN; }
        for (int i = 0; i < q.n; i++) { int j = idx(q, i); if (ti - q.rt[j] <= win) { return (p / q.rp[j] - 1) * 100; } }
        return Double.NaN;
    }
    private static double burst(Q q, int win, int ti) { for (int i = q.n - 1; i >= 0; i--) { int j = idx(q, i); if (ti - q.rt[j] >= win) { return Math.max(0, q.vol - q.rv[j]); } } return Double.NaN; }

    private void check(Q q, double p, int ti, long now) {
        double[] pk = pumped.get(q.coin); if (pk != null && p > pk[2] && now - pk[1] < 10800000) { pk[2] = p; } /* the top of the pump */
        if (EXCL.matcher(q.coin).matches() || q.vol < 250000) { return; }
        Cfg c = cfg; double avg = q.vol / 1440, b1 = burst(q, 60000, ti), b2 = burst(q, 120000, ti); boolean low = false;
        if (q.vol < c.floor) { if (Double.isNaN(b2) || b2 < 50000 || Double.isNaN(b1) || b1 < 5 * avg) { return; } low = true; }
        double d1 = rise(q, 60000, ti, p), d3 = rise(q, 180000, ti, p), d5 = rise(q, 300000, ti, p);
        double[][] W = {{d1, c.t1, 1}, {d3, c.t3, 3}, {d5, c.t5, 5}}; int tier = 0; boolean up = true; double mv = 0; int wn = 1;
        for (double[] w : W) { if (Double.isNaN(w[0]) || Math.abs(w[0]) < w[1]) { continue; } int tt = Math.abs(w[0]) >= 2 * w[1] ? 2 : 1; if (tt > tier) { tier = tt; up = w[0] > 0; mv = w[0]; wn = (int) w[2]; } }
        /* 3.6.1: rings earlier when it is most likely real. Measured on 460 coins and 515 days: 2.5% in a minute with at least 10 times the normal money became a full 4% move in more than 3 of 4 cases, with 30 times in about 8 of 10 (at 1.5% only in 4 of 10). The last 20 seconds must run at 30 times */
        if (tier == 0 && !low && !Double.isNaN(d1) && Math.abs(d1) >= Math.min(2.5, c.t1) && !Double.isNaN(b1) && b1 >= 10 * avg && b1 >= 20000 && burst(q, 20000, ti) * 3 >= 30 * avg) { tier = 1; up = d1 > 0; mv = d1; wn = 1; }
        double sg = up ? 1 : -1;
        if (tier > 0) {
            if (!Double.isNaN(d3) && d3 * sg < 0 || !Double.isNaN(d1) && d1 * sg <= 0) { tier = 0; }
            double mx = p, mn = p; int from = ti; for (int i = 0; i < q.n; i++) { int j = idx(q, i); if (ti - q.rt[j] <= 180000) { mx = Math.max(mx, q.rp[j]); mn = Math.min(mn, q.rp[j]); } }
            if (mx > mn && (up ? mx - p : p - mn) / (mx - mn) > .33) { tier = 0; } /* gave back a third of the move = over */
        }
        if (tier == 0) { early(q, p, ti, now, d1, b1, avg, low); return; }
        if (up ? !c.pump : !c.dump) { return; }
        long f = up ? q.firedUp : q.firedDn; double fp = up ? q.firedUpP : q.firedDnP; int ft = up ? q.tierUp : q.tierDn;
        boolean further = fp > 0 && now - f >= 120000 && (up ? p / fp - 1 : 1 - p / fp) * 100 >= c.t1;
        if (now - f < 900000 && tier <= ft && !further) { return; }
        String ck = q.coin + (up ? "+" : "-"); Long fc = firedCoin.get(ck);
        if (up) { q.firedUp = now; q.firedUpP = p; q.tierUp = tier; } else { q.firedDn = now; q.firedDnP = p; q.tierDn = tier; }
        if (fc != null && now - fc < 600000 && !further) { return; }
        firedCoin.put(ck, now);
        /* where did the move begin: the first sample that already went 20% of the way */
        double lo = up ? Double.MAX_VALUE : 0; int start = ti;
        for (int i = 0; i < q.n; i++) { int j = idx(q, i); if (ti - q.rt[j] <= wn * 60000) { lo = up ? Math.min(lo, q.rp[j]) : Math.max(lo, q.rp[j]); } }
        for (int i = 0; i < q.n; i++) { int j = idx(q, i); if (ti - q.rt[j] <= wn * 60000 && Math.abs(q.rp[j] - lo) <= Math.abs(p - lo) * .15) { start = q.rt[j]; } } /* last moment before the move left its base */
        char kind = 'P'; double[] pu = pumped.get(q.coin);
        if (!up && pu != null && now - pu[1] < 10800000 && p > pu[0] + (pu[2] - pu[0]) * .25) { kind = 'B'; } /* 3.5.2: in the 3 hours after a pump a fall counts as a dump only when three quarters of the pump are gone */
        int conf = 0, others = 0; Q[] all = coins.get(q.coin);
        if (all != null) { for (Q o : all) { if (o == q || now - o.t > 60000) { continue; } others++; double x = rise(o, 60000, ti, o.p), y = rise(o, 180000, ti, o.p), best = Double.isNaN(x) ? y : Double.isNaN(y) ? x : up ? Math.max(x, y) : Math.min(x, y); if (!Double.isNaN(best) && best * sg >= 1.5) { conf++; } } }
        boolean soft = false;
        if (!up && kind == 'P' && others > 0 && conf == 0) { kind = 'B'; soft = true; } /* the other exchanges do not fall with it: one thin book, not a dump */
        if (kind == 'P' && !low && !Double.isNaN(b1) && b1 < 1.5 * avg) { kind = 'B'; soft = true; } /* no money behind the move: listed, but the phone does not ring */
        if (soft) { /* not confirmed yet: keep looking, so that it rings as soon as the others or the money follow */
            if (up) { q.firedUp = 0; q.tierUp = 0; } else { q.firedDn = 0; q.tierDn = 0; } firedCoin.remove(ck);
            Long so = softAt.get(ck); if (so != null && now - so < 120000) { return; } softAt.put(ck, now);
        }
        if (up && kind == 'P') { pumped.put(q.coin, new double[]{lo, now, p}); } /* only a confirmed pump counts for the pullback rule */
        String why = String.format(Locale.US, "%+.1f%% in %d min", mv, wn) + (low ? " · early low-cap" : "") + (!low && !Double.isNaN(b1) && b1 < 1.5 * avg ? " · little volume behind it" : "") + (q.bid > 0 && q.ask > 0 && (q.ask - q.bid) / q.ask > .01 ? " · wide buy/sell gap" : "") + (others > 0 ? conf > 0 ? " · confirmed on " + (conf + 1) + " exchanges" : " · only on " + EX[q.e] + " so far" : "") + (kind == 'B' && !up && pu != null && now - pu[1] < 10800000 ? " · pullback after a pump" : "");
        out.alert(up, EX[q.e], q.coin, why, p, q.vol, Math.abs(mv), kind, conf, low, now - (ti - start));
    }

    /* the first seconds of a move: much faster than this coin normally moves, with at least three times its normal money behind it */
    private void early(Q q, double p, int ti, long now, double d1, double b1, double avg, boolean low) {
        if (!cfg.early || now - q.earlyAt < 600000 || q.n < 36 || Double.isNaN(b1) || b1 < 3 * avg || b1 < 20000) { return; }
        double a = rise(q, 16000, ti, p); if (Double.isNaN(a) || Math.abs(a) < 1.5 || Double.isNaN(d1) || d1 * a <= 0) { return; }
        double sum = 0; int n = 0; for (int i = 8; i < q.n - 8; i++) { int x = idx(q, i), y = idx(q, i - 8); sum += Math.abs(q.rp[x] / q.rp[y] - 1) * 100; n++; }
        if (n < 20 || Math.abs(a) < 5 * sum / n) { return; }
        String ck = q.coin + (a > 0 ? "+" : "-"); Long fc = firedCoin.get(ck), ec = earlyCoin.get(ck); if (fc != null && now - fc < 600000 || ec != null && now - ec < 600000) { return; }
        q.earlyAt = now; earlyCoin.put(ck, now);
        out.alert(a > 0, EX[q.e], q.coin, String.format(Locale.US, "%+.1f%% in 15 s · early start", a), p, q.vol, Math.abs(a), 'E', 0, low, now - 16000);
    }

    /* "Binance:BTC=104055.3@age" for the page */
    static String num(double p) { String s = String.valueOf(p); if (s.indexOf('E') >= 0) { s = new java.math.BigDecimal(s).toPlainString(); } return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s; }
    String line(String[] keys) { long n = System.currentTimeMillis(); StringBuilder b = new StringBuilder(); for (String k : keys) { Q q = map.get(k); if (q != null && q.p > 0) { if (b.length() > 0) { b.append(';'); } b.append(k).append('=').append(num(q.p)).append('@').append(n - q.t); } } return b.toString(); }
    /* every coin of every exchange, for the moment the page comes back */
    String snapshot() { long n = System.currentTimeMillis(); Collection<Q> l = map.values(); StringBuilder b = new StringBuilder(l.size() * 34); for (Q q : l) { if (n - q.t < 60000 && q.p > 0) { b.append("BMYGO".charAt(q.e)).append(q.coin).append('=').append(num(q.p)).append(',').append(Math.round(q.vol)).append(',').append(n - q.t).append(';'); } } return b.toString(); }
    String status() { long n = System.currentTimeMillis(); StringBuilder b = new StringBuilder("{"); int[] c = new int[5]; for (Q q : map.values()) { c[q.e]++; } for (int i = 0; i < 5; i++) { b.append(i > 0 ? "," : "").append('"').append(EX[i]).append("\":{\"live\":").append(live[i]).append(",\"age\":").append(lastAt[i] == 0 ? -1 : n - lastAt[i]).append(",\"msgs\":").append(msgs[i]).append(",\"coins\":").append(c[i]).append(",\"err\":\"").append(err[i] == null ? "" : err[i].replace("\\", "").replace("\"", "'").replace("\n", " ")).append("\"}"); } return b.append("}").toString(); }
}
