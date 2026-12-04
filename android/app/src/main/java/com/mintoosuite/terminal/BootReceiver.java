package com.mintoosuite.terminal;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/* mw-v108: after the phone restarts or the app is updated, bring the background service back if the user had it switched on. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        try {
            if (BotService.isOn(ctx) || ("android.intent.action.MY_PACKAGE_REPLACED".equals(intent.getAction()) && BotService.sp(ctx).getBoolean("wasOn", false))) { BotService.start(ctx); } /* 667 owner: after an update the background run (and MSAATB with it) starts again by itself, even if the bots were stopped for the update */
        } catch (Exception ignored) { }
        try { RemAlarm.schedule(ctx); } catch (Exception ignored) { }
    }
}
