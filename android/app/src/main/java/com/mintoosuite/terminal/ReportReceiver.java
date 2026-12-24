package com.mintoosuite.terminal;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.webkit.ValueCallback;
import android.webkit.WebView;

/* "bash ~/mw_report.sh" in Termux asks for the report with one broadcast. The report (no keys or secrets) is returned as the
 broadcast's result text, which Termux prints; nothing is written to the phone's storage. Android 13 does not let Termux read
 files that another app saved in Downloads, so a file hand-over could not work. */
public class ReportReceiver extends BroadcastReceiver {
    static final String ACT = "com.mintoosuite.terminal.REPORT";
    @Override
    public void onReceive(Context c0, Intent in) {
        if (in == null || !ACT.equals(in.getAction())) { return; }
        /* 3.6.1: only while the app is open in front of the owner, or was within the last 2 minutes: no other app can ask in secret */
        if (!MainActivity.seenLately()) { try { setResultData("MWREPORT:NONE"); } catch (Throwable ignored) { } return; }
        final PendingResult pr = goAsync();
        final Context c = c0.getApplicationContext();
        final Handler h = new Handler(Looper.getMainLooper());
        final long t0 = System.currentTimeMillis();
        h.post(new Runnable() {
            @Override public void run() {
                final Runnable self = this;
                try {
                    WebView w = WebHolder.get(c);
                    w.evaluateJavascript("(function(){try{return window.__mwExportB64?window.__mwExportB64():''}catch(e){return ''}})()", new ValueCallback<String>() {
                        @Override public void onReceiveValue(String v) {
                            String s = v == null ? "" : v.replace("\"", "");
                            if (s.length() > 20 || System.currentTimeMillis() - t0 > 40000L) {
                                try { pr.setResultData(s.length() > 20 ? "MWREPORT:" + s : "MWREPORT:NONE"); } catch (Throwable ignored) { }
                                try { pr.finish(); } catch (Throwable ignored) { }
                            } else { h.postDelayed(self, 1500); }
                        }
                    });
                } catch (Throwable e) { try { pr.setResultData("MWREPORT:ERROR " + e.getClass().getSimpleName()); pr.finish(); } catch (Throwable ignored) { } }
            }
        });
    }
}
