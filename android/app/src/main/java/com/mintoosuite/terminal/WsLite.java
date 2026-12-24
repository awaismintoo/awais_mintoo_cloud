package com.mintoosuite.terminal;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.zip.GZIPInputStream;
import java.util.zip.Inflater;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/* A small WebSocket client (RFC 6455) for the exchanges' public price streams.
   Text and binary messages, fragments, ping / pong, compressed messages (permessage-deflate) and gzip payloads.
   One thread reads; any thread may send. Certificates and host names are always checked. */
final class WsLite {
    interface Handler { void open(WsLite ws) throws Exception; void message(String m); }

    private static final int MAX = 16 * 1024 * 1024;
    private Socket s;
    private InputStream in;
    private OutputStream out;
    private boolean deflate, noServerCtx;
    private Inflater inf;
    private final SecureRandom rnd = new SecureRandom();
    volatile long lastMsg;
    volatile boolean closed;

    void run(String url, int silenceMs, Handler h) throws Exception {
        try {
            connect(url, silenceMs);
            lastMsg = System.currentTimeMillis();
            h.open(this);
            loop(h);
        } finally { close(); }
    }

    private static String b64(byte[] b) {
        final String a = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
        StringBuilder o = new StringBuilder();
        for (int i = 0; i < b.length; i += 3) {
            int v = (b[i] & 255) << 16 | (i + 1 < b.length ? (b[i + 1] & 255) << 8 : 0) | (i + 2 < b.length ? b[i + 2] & 255 : 0);
            o.append(a.charAt(v >> 18 & 63)).append(a.charAt(v >> 12 & 63)).append(i + 1 < b.length ? a.charAt(v >> 6 & 63) : '=').append(i + 2 < b.length ? a.charAt(v & 63) : '=');
        }
        return o.toString();
    }

    private void connect(String url, int silenceMs) throws Exception {
        URI u = new URI(url);
        boolean tls = "wss".equals(u.getScheme());
        int port = u.getPort() > 0 ? u.getPort() : tls ? 443 : 80;
        Socket raw = new Socket();
        s = raw;
        raw.connect(new InetSocketAddress(u.getHost(), port), 8000);
        raw.setSoTimeout(8000);
        raw.setTcpNoDelay(true);
        if (tls) {
            SSLSocket ss = (SSLSocket) ((SSLSocketFactory) SSLSocketFactory.getDefault()).createSocket(raw, u.getHost(), port, true);
            s = ss;
            ss.startHandshake();
            HostnameVerifier hv = HttpsURLConnection.getDefaultHostnameVerifier();
            if (!hv.verify(u.getHost(), ss.getSession())) { throw new IOException("certificate does not belong to " + u.getHost()); }
        }
        in = new BufferedInputStream(s.getInputStream(), 65536);
        out = s.getOutputStream();
        byte[] kb = new byte[16]; rnd.nextBytes(kb);
        String key = b64(kb), path = (u.getRawPath() == null || u.getRawPath().isEmpty() ? "/" : u.getRawPath()) + (u.getRawQuery() == null ? "" : "?" + u.getRawQuery());
        String host = u.getHost() + (u.getPort() > 0 ? ":" + u.getPort() : "");
        out.write(("GET " + path + " HTTP/1.1\r\nHost: " + host + "\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Key: " + key
                + "\r\nSec-WebSocket-Version: 13\r\nSec-WebSocket-Extensions: permessage-deflate; client_no_context_takeover\r\nUser-Agent: MintooSuite\r\n\r\n").getBytes("US-ASCII"));
        out.flush();
        String st = line();
        if (!st.contains(" 101")) { throw new IOException("handshake refused: " + st); }
        String acc = "", ext = "", l;
        while (!(l = line()).isEmpty()) {
            int c = l.indexOf(':'); if (c < 0) { continue; }
            String k = l.substring(0, c).trim().toLowerCase(java.util.Locale.US), v = l.substring(c + 1).trim();
            if (k.equals("sec-websocket-accept")) { acc = v; } else if (k.equals("sec-websocket-extensions")) { ext = v.toLowerCase(java.util.Locale.US); }
        }
        String want = b64(MessageDigest.getInstance("SHA-1").digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes("US-ASCII")));
        if (!want.equals(acc)) { throw new IOException("bad handshake answer"); }
        deflate = ext.contains("permessage-deflate"); noServerCtx = ext.contains("server_no_context_takeover");
        if (deflate) { inf = new Inflater(true); }
        s.setSoTimeout(silenceMs);
    }

    private String line() throws IOException {
        StringBuilder b = new StringBuilder(); int c;
        while ((c = in.read()) >= 0) { if (c == '\n') { break; } if (c != '\r') { b.append((char) c); } if (b.length() > 16384) { throw new IOException("header too long"); } }
        if (c < 0 && b.length() == 0) { throw new EOFException("closed during handshake"); }
        return b.toString();
    }

    private int one() throws IOException { int c = in.read(); if (c < 0) { throw new EOFException("stream ended"); } return c; }

    private byte[] take(int n) throws IOException { byte[] b = new byte[n]; int o = 0; while (o < n) { int r = in.read(b, o, n - o); if (r < 0) { throw new EOFException("stream ended"); } o += r; } return b; }

    private void loop(Handler h) throws Exception {
        ByteArrayOutputStream frag = null; boolean fz = false; int fop = 0;
        while (!closed) {
            int a = one(), b = one(), op = a & 15; boolean fin = (a & 128) != 0, z = (a & 64) != 0;
            long len = b & 127;
            if (len == 126) { len = one() << 8 | one(); } else if (len == 127) { len = 0; for (int i = 0; i < 8; i++) { len = len << 8 | one(); } }
            if (len < 0 || len > MAX) { throw new IOException("message too long"); }
            byte[] mask = (b & 128) != 0 ? take(4) : null;
            byte[] d = take((int) len);
            if (mask != null) { for (int i = 0; i < d.length; i++) { d[i] ^= mask[i & 3]; } }
            if (op == 8) { return; }
            if (op == 9) { frame(10, d); continue; }
            if (op == 10) { lastMsg = System.currentTimeMillis(); continue; }
            if (op != 0) { fop = op; fz = z; if (!fin) { frag = new ByteArrayOutputStream(); frag.write(d); continue; } }
            else { if (frag == null) { continue; } frag.write(d); if (frag.size() > MAX) { throw new IOException("message too long"); } if (!fin) { continue; } d = frag.toByteArray(); frag = null; }
            if (fz && deflate) { d = inflate(d); }
            if (d.length > 2 && (d[0] & 255) == 0x1f && (d[1] & 255) == 0x8b) { d = all(new GZIPInputStream(new ByteArrayInputStream(d))); }
            lastMsg = System.currentTimeMillis();
            if (fop == 1 || fop == 2) { h.message(new String(d, "UTF-8")); }
        }
    }

    private byte[] inflate(byte[] d) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream(d.length * 4 + 64); byte[] buf = new byte[16384];
        for (int part = 0; part < 2; part++) {
            inf.setInput(part == 0 ? d : new byte[]{0, 0, (byte) 255, (byte) 255});
            int n; while ((n = inf.inflate(buf)) > 0) { o.write(buf, 0, n); if (o.size() > MAX) { throw new IOException("message too long"); } }
        }
        if (noServerCtx) { inf.reset(); }
        return o.toByteArray();
    }

    static byte[] all(InputStream i) throws IOException { ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[16384]; int n; while ((n = i.read(b)) > 0) { o.write(b, 0, n); if (o.size() > MAX) { throw new IOException("answer too long"); } } i.close(); return o.toByteArray(); }

    void send(String t) throws IOException { try { frame(1, t.getBytes("UTF-8")); } catch (java.io.UnsupportedEncodingException e) { throw new IOException(e); } }

    private synchronized void frame(int op, byte[] d) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream(d.length + 14); byte[] m = new byte[4]; rnd.nextBytes(m);
        o.write(128 | op);
        if (d.length < 126) { o.write(128 | d.length); } else if (d.length < 65536) { o.write(254); o.write(d.length >> 8); o.write(d.length); } else { o.write(255); for (int i = 7; i >= 0; i--) { o.write((int) ((long) d.length >> 8 * i)); } }
        o.write(m); for (int i = 0; i < d.length; i++) { o.write(d[i] ^ m[i & 3]); }
        OutputStream w = out; if (w == null) { throw new IOException("not connected"); }
        w.write(o.toByteArray()); w.flush();
    }

    void close() { closed = true; try { if (s != null) { s.close(); } } catch (Throwable ignored) { } try { if (inf != null) { inf.end(); inf = null; } } catch (Throwable ignored) { } }
}
