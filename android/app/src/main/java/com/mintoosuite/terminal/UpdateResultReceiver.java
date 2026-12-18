package com.mintoosuite.terminal;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;

/* 3.1.9: result of the self-update. Shows Android's confirm box when needed; after success reopens MintooSuite on Home. */
public class UpdateResultReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent in) {
        if (in == null) { return; }
        int st = in.getIntExtra(PackageInstaller.EXTRA_STATUS, -999);
        try { c.getSharedPreferences("mw_upd", Context.MODE_PRIVATE).edit().putString("st", "result " + st).putLong("at", System.currentTimeMillis()).commit(); } catch (Throwable ignored) { }
        if (st == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent confirm = in.getParcelableExtra(Intent.EXTRA_INTENT);
            if (confirm != null) { confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); try { c.startActivity(confirm); } catch (Throwable ignored) { } }
            return;
        }
        if (st == PackageInstaller.STATUS_SUCCESS) {
            try { Intent m = new Intent(c, MainActivity.class); m.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP); c.startActivity(m); } catch (Throwable ignored) { }
        }
        try { c.stopService(new Intent(c, UpdateService.class)); } catch (Throwable ignored) { }
    }
}
