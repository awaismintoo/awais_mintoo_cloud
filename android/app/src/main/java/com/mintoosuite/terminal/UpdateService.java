package com.mintoosuite.terminal;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.content.pm.ServiceInfo;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/* 3.1.9: the app installs its own update. It downloads the new version itself and hands it to Android's own installer
   (PackageInstaller), so the system box shows a working progress bar and never waits on Termux. */
public class UpdateService extends Service {
    static final String CH = "mw_upd319";
    static final int NID = 31901;

    @Override public IBinder onBind(Intent i) { return null; }

    private Notification note(String text) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CH) == null) {
            NotificationChannel ch = new NotificationChannel(CH, "App update", NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false); ch.setSound(null, null); nm.createNotificationChannel(ch);
        }
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CH) : new Notification.Builder(this);
        b.setSmallIcon(R.drawable.ic_stat).setContentTitle("MintooSuite update").setContentText(text).setOngoing(true);
        return b.build();
    }

    private void show(String text) {
        try { ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).notify(NID, note(text)); } catch (Throwable ignored) { }
    }

    @Override
    public int onStartCommand(Intent in, int flags, int id) {
        final String url = in == null ? null : in.getStringExtra("url");
        try {
            if (Build.VERSION.SDK_INT >= 34) { startForeground(NID, note("Getting the new version…"), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE); }
            else { startForeground(NID, note("Getting the new version…")); }
        } catch (Throwable t) { try { startForeground(NID, note("Getting the new version…")); } catch (Throwable ignored) { } }
        if (url == null || url.length() < 8) { stopSelf(); return START_NOT_STICKY; }
        new Thread(new Runnable() { @Override public void run() { work(url); } }).start();
        return START_NOT_STICKY;
    }

    private void status(String s) {
        try { getSharedPreferences("mw_upd", MODE_PRIVATE).edit().putString("st", s).putLong("at", System.currentTimeMillis()).commit(); } catch (Throwable ignored) { }
    }

    private void work(String url) {
        File f = new File(getCacheDir(), "update.apk");
        try {
            if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
                status("need_permission");
                show("Allow MintooSuite to install updates, then run the installer again");
                Intent s = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName()));
                s.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try { startActivity(s); } catch (Throwable ignored) { }
                stopSelf(); return;
            }
            status("downloading");
            String u = url; HttpURLConnection c = null;
            for (int hop = 0; hop < 6; hop++) {
                c = (HttpURLConnection) new URL(u).openConnection();
                c.setInstanceFollowRedirects(false); c.setConnectTimeout(20000); c.setReadTimeout(30000);
                int code = c.getResponseCode();
                if (code >= 300 && code < 400) { String loc = c.getHeaderField("Location"); c.disconnect(); if (loc == null) break; u = new URL(new URL(u), loc).toString(); continue; }
                break;
            }
            if (c == null || c.getResponseCode() != 200) { status("download_failed"); show("Update download failed. The installer will try the other way."); stopSelf(); return; }
            long total = c.getContentLengthLong(), got = 0; int last = -1;
            InputStream is = c.getInputStream(); OutputStream os = new FileOutputStream(f);
            byte[] buf = new byte[65536]; int n;
            while ((n = is.read(buf)) > 0) { os.write(buf, 0, n); got += n; if (total > 0) { int p = (int) (got * 100 / total); if (p / 5 != last) { last = p / 5; show("Getting the new version… " + p + "%"); } } }
            os.close(); is.close(); c.disconnect();
            if (f.length() < 3000000) { status("download_small"); show("Update download incomplete. The installer will try the other way."); stopSelf(); return; }
            status("installing"); show("Installing the new version…");
            PackageInstaller pi = getPackageManager().getPackageInstaller();
            PackageInstaller.SessionParams sp = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            sp.setAppPackageName(getPackageName());
            if (Build.VERSION.SDK_INT >= 31) { sp.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED); }
            int sid = pi.createSession(sp);
            PackageInstaller.Session s = pi.openSession(sid);
            InputStream in = new FileInputStream(f); OutputStream out = s.openWrite("base.apk", 0, f.length());
            while ((n = in.read(buf)) > 0) { out.write(buf, 0, n); }
            s.fsync(out); out.close(); in.close();
            Intent r = new Intent(this, UpdateResultReceiver.class);
            int fl = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
            PendingIntent pend = PendingIntent.getBroadcast(this, sid, r, fl);
            s.commit(pend.getIntentSender()); s.close();
            status("committed");
        } catch (Throwable t) {
            status("error: " + t.getClass().getSimpleName());
            show("Update could not start here. The installer will try the other way.");
            stopSelf();
        }
    }
}
