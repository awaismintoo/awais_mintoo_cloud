package com.mintoosuite.terminal;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

/* the installer's "stop" did nothing (Android ignores those commands from Termux), so the app kept running and the update hung.
 The installer now sends this one signal: the app remembers what was running, shuts down cleanly, and after the update
 BootReceiver brings back exactly what was running (bots, or pump / dump alerts only). It only stops things; it reads and changes nothing else. */
public class UpdateReceiver extends BroadcastReceiver {
    static final String PREP = "com.mintoosuite.terminal.PREPARE_UPDATE";
    @Override
    public void onReceive(Context c0, Intent in) {
        if (in == null) { return; }
        final Context c = c0.getApplicationContext();
        if (!PREP.equals(in.getAction())) { return; }
        /* 3.6.0: another app could send this signal again and again to keep the trading service off: at most 4 times in 6 hours, and the service comes back by itself after 5 minutes if no update followed */
        try {
            android.content.SharedPreferences sp = BotService.sp(c); long n = System.currentTimeMillis(), h = sp.getLong("updH", 0); int k = sp.getInt("updN", 0);
            if (n - h > 21600000L || n < h) { h = n; k = 0; }
            if (k >= 4) { return; }
            sp.edit().putLong("updH", h).putInt("updN", k + 1).commit();
        } catch (Throwable ignored) { }
        final boolean keep = BotService.keep(c);
        try { boolean on = BotService.isOn(c); BotService.sp(c).edit().putBoolean("wasOn", on).putBoolean("upd693", true).putLong("updAt", System.currentTimeMillis()).commit(); } catch (Throwable ignored) { }
        try { PumpAlert.stopRing(); } catch (Throwable ignored) { }
        try { NativeAlerts.stop(); } catch (Throwable ignored) { }
        BotService.wdOff(c);
        if (keep) { try { BotService.wdAt(c, 330000L); } catch (Throwable ignored) { } }
        try { c.stopService(new Intent(c, BotService.class)); } catch (Throwable ignored) { }
        try { c.getSharedPreferences("mw_guard", Context.MODE_PRIVATE).edit().putLong("t1", System.currentTimeMillis()).putLong("t2", System.currentTimeMillis()).commit(); } catch (Throwable ignored) { } /* 1.2.2: the freeze guard must not reopen the app during the install */
        try { if (isOrderedBroadcast()) { setResultCode(-1); setResultData("mw_stopped"); } } catch (Throwable ignored) { } /* 1.8.11: tells the installer everything was stopped */
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { @Override public void run() { try { android.os.Process.killProcess(android.os.Process.myPid()); } catch (Throwable ignored) { } } }, 800);
    }
}
