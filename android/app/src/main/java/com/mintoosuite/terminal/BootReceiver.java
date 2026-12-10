package com.mintoosuite.terminal;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/* after the phone restarts or the app is updated, bring the background service back if the user had it switched on. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        try { if ("android.intent.action.MY_PACKAGE_REPLACED".equals(intent.getAction())) { BotService.sp(ctx).edit().putLong("updAt", 0).commit(); } } catch (Exception ignored) { }
        try {
            if (BotService.isOn(ctx) || ("android.intent.action.MY_PACKAGE_REPLACED".equals(intent.getAction()) && BotService.sp(ctx).getBoolean("wasOn", false))) { BotService.start(ctx); } /* after an update the background run (and MSAATB with it) starts again by itself, even if the bots were stopped for the update */
            else if (PumpAlert.sp(ctx).getBoolean("on", false)) { /* pump / dump alerts come back by themselves after an update or a restart, like the bots (bots stay off) */
                Intent i = new Intent(ctx, BotService.class).setAction("com.mintoosuite.terminal.ALERTS");
                if (android.os.Build.VERSION.SDK_INT >= 26) { ctx.startForegroundService(i); } else { ctx.startService(i); }
            }
        } catch (Exception ignored) { }
        try { RemAlarm.schedule(ctx); } catch (Exception ignored) { }
    }
}
