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
    static final String INST = "com.mintoosuite.terminal.INSTALL_UPDATE";
    @Override
    public void onReceive(Context c0, Intent in) {
        if (in == null) { return; }
        final Context c = c0.getApplicationContext();
        if (INST.equals(in.getAction())) {
            try { boolean on = BotService.isOn(c); BotService.sp(c).edit().putBoolean("wasOn", on).putBoolean("upd693", true).putLong("updAt", System.currentTimeMillis()).commit(); } catch (Throwable ignored) { }
            try { PumpAlert.stopRing(); } catch (Throwable ignored) { }
            try { NativeAlerts.stop(); } catch (Throwable ignored) { }
        BotService.wdOff(c);
            try { c.stopService(new Intent(c, BotService.class)); } catch (Throwable ignored) { }
            try { c.getSharedPreferences("mw_guard", Context.MODE_PRIVATE).edit().putLong("t1", System.currentTimeMillis()).putLong("t2", System.currentTimeMillis()).commit(); } catch (Throwable ignored) { }
            try { Intent u = new Intent(c, UpdateService.class); u.putExtra("url", in.getStringExtra("url")); if (android.os.Build.VERSION.SDK_INT >= 26) { c.startForegroundService(u); } else { c.startService(u); } } catch (Throwable ignored) { }
            try { if (isOrderedBroadcast()) { setResultCode(-1); setResultData("mw_selfupd"); } } catch (Throwable ignored) { }
            return;
        }
        if (!PREP.equals(in.getAction())) { return; }
        try { boolean on = BotService.isOn(c); BotService.sp(c).edit().putBoolean("wasOn", on).putBoolean("upd693", true).putLong("updAt", System.currentTimeMillis()).commit(); } catch (Throwable ignored) { }
        try { PumpAlert.stopRing(); } catch (Throwable ignored) { }
        try { NativeAlerts.stop(); } catch (Throwable ignored) { }
        BotService.wdOff(c);
        try { c.stopService(new Intent(c, BotService.class)); } catch (Throwable ignored) { }
        try { c.getSharedPreferences("mw_guard", Context.MODE_PRIVATE).edit().putLong("t1", System.currentTimeMillis()).putLong("t2", System.currentTimeMillis()).commit(); } catch (Throwable ignored) { } /* 1.2.2: the freeze guard must not reopen the app during the install */
        try { if (isOrderedBroadcast()) { setResultCode(-1); setResultData("mw_stopped"); } } catch (Throwable ignored) { } /* 1.8.11: tells the installer everything was stopped */
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { @Override public void run() { try { android.os.Process.killProcess(android.os.Process.myPid()); } catch (Throwable ignored) { } } }, 800);
    }
}
