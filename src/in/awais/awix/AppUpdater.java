package in.awais.awix;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

public final class AppUpdater {
    private static final String VERSION_URL = "https://raw.githubusercontent.com/XAVRON-DEV/Awix/main/version.json";
    private static final String ALLOWED_PREFIX_REPO = "https://github.com/XAVRON-DEV/Awix/";
    private static final String ALLOWED_PREFIX_CDN = "https://objects.githubusercontent.com/";

    private static volatile boolean checkedOnStart = false;
    private static boolean pendingInstall = false;

    public static String currentVersionName(Activity a) {
        try {
            PackageInfo pi = a.getPackageManager().getPackageInfo(a.getPackageName(), 0);
            return pi.versionName != null ? pi.versionName : "3.0";
        } catch (Exception e) {
            return "3.0";
        }
    }

    public static int currentVersionCode(Activity a) {
        try {
            PackageInfo pi = a.getPackageManager().getPackageInfo(a.getPackageName(), 0);
            return pi.versionCode;
        } catch (Exception e) {
            return 1;
        }
    }

    public static void checkOnStartup(Activity a) {
        if (checkedOnStart) {
            return;
        }
        checkedOnStart = true;
        check(a, true);
    }

    public static void resumePendingInstall(Activity a) {
        if (pendingInstall && (Build.VERSION.SDK_INT < 26 || a.getPackageManager().canRequestPackageInstalls())) {
            pendingInstall = false;
            triggerInstall(a);
        }
    }

    public static void check(final Activity activity, final boolean silent) {
        if (!silent) {
            Toast.makeText(activity, "Checking for updates...", Toast.LENGTH_SHORT).show();
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                try {
                    conn = openConnection(VERSION_URL + "?t=" + System.currentTimeMillis());
                    if (conn.getResponseCode() != 200) {
                        throw new IllegalStateException("HTTP " + conn.getResponseCode());
                    }
                    String body = readText(conn.getInputStream());
                    JSONObject json = new JSONObject(body);
                    final int remoteCode = json.getInt("versionCode");
                    final String remoteName = json.optString("versionName", String.valueOf(remoteCode));
                    final String apkUrl = json.getString("apkUrl");
                    final String notes = json.optString("notes", "Bug fixes and improvements.");
                    final int localCode = currentVersionCode(activity);
                    final String localName = currentVersionName(activity);

                    if (!apkUrl.startsWith(ALLOWED_PREFIX_REPO) && !apkUrl.startsWith(ALLOWED_PREFIX_CDN)) {
                        throw new SecurityException("Invalid update URL");
                    }

                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (activity.isFinishing()) {
                                return;
                            }
                            if (remoteCode > localCode) {
                                showUpdateDialog(activity, remoteName, apkUrl, notes);
                            } else if (!silent) {
                                Toast.makeText(activity, "You are on the latest version (V" + localName + ")", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                } catch (Exception e) {
                    if (!silent) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!activity.isFinishing()) {
                                    Toast.makeText(activity, "Could not check update. Check internet.", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                } finally {
                    if (conn != null) {
                        conn.disconnect();
                    }
                }
            }
        }).start();
    }

    private static void showUpdateDialog(final Activity a, final String remoteName, final String apkUrl, String notes) {
        final Dialog dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        int accent = ThemeStore.accent(a);
        int onAccent = ThemeStore.contrastOn(accent);
        float d = a.getResources().getDisplayMetrics().density;

        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(0xFF1C1C1F, Math.round(22 * d), 0xFF2C2C2E, d));
        int p = Math.round(20 * d);
        box.setPadding(p, p, p, p);

        TextView tag = new TextView(a);
        tag.setText("NEW UPDATE");
        tag.setTextColor(accent);
        tag.setTextSize(11);
        tag.setTypeface(null, Typeface.BOLD);
        box.addView(tag);

        TextView title = new TextView(a);
        title.setText("Awix V" + remoteName + " Available");
        title.setTextColor(Color.WHITE);
        title.setTextSize(19);
        title.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
        tlp.topMargin = Math.round(4 * d);
        title.setLayoutParams(tlp);
        box.addView(title);

        TextView body = new TextView(a);
        body.setText(notes);
        body.setTextColor(0xFF8E8E93);
        body.setTextSize(14);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = Math.round(10 * d);
        body.setLayoutParams(blp);
        box.addView(body);

        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = Math.round(18 * d);
        row.setLayoutParams(rlp);

        TextView later = btn(a, "Later", 0xFF2A2A2E, Color.WHITE, d);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, Math.round(44 * d), 1f);
        llp.rightMargin = Math.round(8 * d);
        later.setLayoutParams(llp);
        later.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        row.addView(later);

        TextView now = btn(a, "Update Now", accent, onAccent, d);
        now.setLayoutParams(new LinearLayout.LayoutParams(0, Math.round(44 * d), 1.4f));
        now.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                downloadAndInstall(a, apkUrl, remoteName);
            }
        });
        row.addView(now);
        box.addView(row);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(Math.round(320 * d), -2);
        }
        dialog.show();
    }

    private static void downloadAndInstall(final Activity a, final String apkUrl, final String versionName) {
        final Dialog dlg = new Dialog(a);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dlg.setCancelable(false);
        float d = a.getResources().getDisplayMetrics().density;

        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(0xFF1C1C1F, Math.round(20 * d), 0xFF2C2C2E, d));
        int p = Math.round(20 * d);
        box.setPadding(p, p, p, p);

        TextView title = new TextView(a);
        title.setText("Downloading Awix V" + versionName);
        title.setTextColor(Color.WHITE);
        title.setTextSize(16);
        title.setTypeface(null, Typeface.BOLD);
        box.addView(title);

        final ProgressBar bar = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, -2);
        plp.topMargin = Math.round(14 * d);
        bar.setLayoutParams(plp);
        box.addView(bar);

        final TextView status = new TextView(a);
        status.setText("Starting download...");
        status.setTextColor(0xFF8E8E93);
        status.setTextSize(12);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.topMargin = Math.round(8 * d);
        status.setLayoutParams(slp);
        box.addView(status);

        dlg.setContentView(box);
        if (dlg.getWindow() != null) {
            dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dlg.getWindow().setLayout(Math.round(300 * d), -2);
        }
        dlg.show();

        new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                try {
                    conn = openConnection(apkUrl);
                    int code = conn.getResponseCode();
                    if (code != 200) {
                        throw new IllegalStateException("HTTP " + code);
                    }
                    int total = conn.getContentLength();
                    File tmp = new File(a.getCacheDir(), "awix-update.tmp");
                    File out = new File(a.getCacheDir(), "awix-update.apk");

                    InputStream in = conn.getInputStream();
                    FileOutputStream fos = new FileOutputStream(tmp);
                    byte[] buf = new byte[8192];
                    int read;
                    long downloaded = 0;
                    int lastPct = -1;
                    while ((read = in.read(buf)) != -1) {
                        fos.write(buf, 0, read);
                        downloaded += read;
                        if (total > 0) {
                            final int pct = (int) ((downloaded * 100L) / total);
                            if (pct != lastPct) {
                                lastPct = pct;
                                final long kb = downloaded / 1024;
                                final long totalKb = total / 1024;
                                a.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        bar.setIndeterminate(false);
                                        bar.setProgress(pct);
                                        status.setText(pct + "% (" + kb + " / " + totalKb + " KB)");
                                    }
                                });
                            }
                        }
                    }
                    fos.flush();
                    fos.close();
                    in.close();

                    if (tmp.length() < 50000) {
                        throw new IllegalStateException("Invalid APK size");
                    }
                    if (out.exists()) {
                        out.delete();
                    }
                    if (!tmp.renameTo(out)) {
                        throw new IllegalStateException("Could not prepare update");
                    }

                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (dlg.isShowing()) {
                                dlg.dismiss();
                            }
                            triggerInstall(a);
                        }
                    });
                } catch (Exception e) {
                    a.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (dlg.isShowing()) {
                                dlg.dismiss();
                            }
                            Toast.makeText(a, "Update download failed. Try again.", Toast.LENGTH_SHORT).show();
                        }
                    });
                } finally {
                    if (conn != null) {
                        conn.disconnect();
                    }
                }
            }
        }).start();
    }

    private static void triggerInstall(final Activity a) {
        if (Build.VERSION.SDK_INT >= 26 && !a.getPackageManager().canRequestPackageInstalls()) {
            showInstallPermissionDialog(a);
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(ApkProvider.UPDATE_URI, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            a.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(a, "Unable to launch package installer", Toast.LENGTH_SHORT).show();
        }
    }

    private static void showInstallPermissionDialog(final Activity a) {
        final Dialog dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        int accent = ThemeStore.accent(a);
        float d = a.getResources().getDisplayMetrics().density;

        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(0xFF1C1C1F, Math.round(20 * d), 0xFF2C2C2E, d));
        int p = Math.round(20 * d);
        box.setPadding(p, p, p, p);

        TextView title = new TextView(a);
        title.setText("Allow App Updates");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        box.addView(title);

        TextView body = new TextView(a);
        body.setText("Enable 'Allow from this source' once so Awix can install updates directly.");
        body.setTextColor(0xFF8E8E93);
        body.setTextSize(14);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = Math.round(10 * d);
        body.setLayoutParams(blp);
        box.addView(body);

        TextView go = btn(a, "Open Settings", accent, ThemeStore.contrastOn(accent), d);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-1, Math.round(44 * d));
        glp.topMargin = Math.round(16 * d);
        go.setLayoutParams(glp);
        go.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                pendingInstall = true;
                Intent i = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + a.getPackageName()));
                a.startActivity(i);
            }
        });
        box.addView(go);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(Math.round(310 * d), -2);
        }
        dialog.show();
    }

    private static HttpURLConnection openConnection(String urlStr) throws Exception {
        String current = urlStr;
        for (int hop = 0; hop < 6; hop++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "Awix-Updater");
            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null) {
                    throw new IllegalStateException("Redirect without location");
                }
                current = loc;
                continue;
            }
            return conn;
        }
        throw new IllegalStateException("Too many redirects");
    }

    private static String readText(InputStream in) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) != -1) {
            baos.write(buf, 0, n);
        }
        in.close();
        return new String(baos.toByteArray(), "UTF-8");
    }

    private static TextView btn(Activity a, String text, int bg, int fg, float d) {
        TextView tv = new TextView(a);
        tv.setText(text);
        tv.setTextColor(fg);
        tv.setTextSize(14);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(roundRect(bg, Math.round(20 * d), 0, d));
        return tv;
    }

    private static GradientDrawable roundRect(int color, int radiusPx, int stroke, float d) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(radiusPx);
        if (stroke != 0) {
            gd.setStroke(Math.round(d), stroke);
        }
        return gd;
    }
}
