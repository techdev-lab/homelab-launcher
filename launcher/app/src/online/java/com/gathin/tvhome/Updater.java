package com.gathin.tvhome;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.app.PendingIntent;
import android.os.Build;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

/**
 * Online build only: downloads the released APK, checks it against the installed app and hands it to the system
 * installer, which always asks on screen. Blocking calls; run them off the main thread.
 */
final class Updater {

    private static final String TAG = "TvHome.Update";
    private static final int TIMEOUT_MS = 15_000;

    static final class Failure extends Exception {
        final int message;

        Failure(int message, Throwable cause) {
            super(cause);
            this.message = message;
        }

        Failure(int message) {
            this(message, null);
        }
    }

    static void open(Context c) {
        c.startActivity(new Intent(c, UpdateActivity.class));
    }

    static String testBase() {
        return UpdateRules.testBase(BuildConfig.UPDATE_TEST_URL, BuildConfig.DEBUG);
    }

    private static File file(Context c) {
        return new File(c.getCacheDir(), "update.apk");
    }

    /** Removes the downloaded file and any session an earlier attempt left behind. */
    static void clean(Context c) {
        File f = file(c);
        if (f.exists() && !f.delete()) Log.w(TAG, "could not delete the old download");
        PackageInstaller installer = c.getPackageManager().getPackageInstaller();
        for (PackageInstaller.SessionInfo s : installer.getMySessions()) {
            try {
                installer.abandonSession(s.getSessionId());
            } catch (RuntimeException e) {
                Log.w(TAG, "stale session: " + e);
            }
        }
    }

    /** Downloads the APK of {@code tag} into the app's internal cache; redirects are followed by hand. */
    static File download(Context c, String tag, BooleanSupplier cancelled, IntConsumer percent) throws Failure {
        String base = testBase(), url = UpdateRules.apkUrl(base, tag);
        if (url == null) throw new Failure(R.string.update_err_download);
        File out = file(c);
        HttpURLConnection http = null;
        try {
            for (int hop = 0; ; hop++) {
                if (!UpdateRules.allowed(url, base)) throw new Failure(R.string.update_err_download);
                http = (HttpURLConnection) new URL(url).openConnection();
                http.setInstanceFollowRedirects(false);
                http.setConnectTimeout(TIMEOUT_MS);
                http.setReadTimeout(TIMEOUT_MS);
                http.setRequestProperty("User-Agent", "tvhome-launcher");
                http.setRequestProperty("Accept-Encoding", "identity");
                int code = http.getResponseCode();
                if (code == 200) break;
                String next = http.getHeaderField("Location");
                if (code < 300 || code > 399 || next == null || hop >= UpdateRules.MAX_REDIRECTS) {
                    throw new Failure(R.string.update_err_download);
                }
                url = new URL(new URL(url), next).toString();
                http.disconnect();
            }
            long length = http.getContentLengthLong();
            if (UpdateRules.tooLarge(length)) throw new Failure(R.string.update_err_size);
            if (c.getCacheDir().getUsableSpace() < UpdateRules.spaceNeeded(length)) {
                throw new Failure(R.string.update_err_space);
            }
            try (InputStream in = http.getInputStream(); OutputStream to = new FileOutputStream(out)) {
                byte[] buf = new byte[32 * 1024];
                long done = 0;
                int last = -1;
                for (int n; (n = in.read(buf)) > 0; ) {
                    if (cancelled.getAsBoolean()) throw new Failure(R.string.update_cancelled);
                    done += n;
                    if (UpdateRules.tooLarge(done)) throw new Failure(R.string.update_err_size);
                    to.write(buf, 0, n);
                    int p = length > 0 ? (int) (done * 100 / length) : 0;
                    if (p != last) percent.accept(last = p);
                }
                if (length > 0 && done != length) throw new Failure(R.string.update_err_download);
            }
            return out;
        } catch (IOException e) {
            throw new Failure(R.string.update_err_download, e);
        } finally {
            if (http != null) http.disconnect();
        }
    }

    /** Same package, a higher versionCode and the same signer as the installed app, or a Failure. */
    static void verify(Context c, File apk) throws Failure {
        PackageManager pm = c.getPackageManager();
        PackageInfo own, got;
        try {
            own = info(pm, c.getPackageName(), null);
        } catch (PackageManager.NameNotFoundException e) {
            throw new Failure(R.string.update_err_file, e);
        }
        try {
            got = info(pm, null, apk.getAbsolutePath());
        } catch (PackageManager.NameNotFoundException e) {
            got = null;
        }
        UpdateRules.Refusal r = UpdateRules.refusal(c.getPackageName(), code(own), signers(own),
                got == null ? null : got.packageName, got == null ? 0 : code(got), signers(got));
        switch (r) {
            case NONE:
                return;
            case OTHER_SIGNER:
                throw new Failure(R.string.update_err_signer);
            case NOT_NEWER:
                throw new Failure(R.string.update_err_older);
            default:
                throw new Failure(R.string.update_err_file);
        }
    }

    @SuppressWarnings("deprecation")
    private static PackageInfo info(PackageManager pm, String name, String path)
            throws PackageManager.NameNotFoundException {
        // The old flag too: some Android 9 builds leave signingInfo empty for a file.
        int flags = PackageManager.GET_SIGNATURES;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) flags |= PackageManager.GET_SIGNING_CERTIFICATES;
        return path == null ? pm.getPackageInfo(name, flags) : pm.getPackageArchiveInfo(path, flags);
    }

    @SuppressWarnings("deprecation")
    private static long code(PackageInfo p) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? p.getLongVersionCode() : p.versionCode;
    }

    @SuppressWarnings("deprecation")
    private static Set<String> signers(PackageInfo p) {
        Set<String> out = new HashSet<>();
        if (p == null) return out;
        Signature[] all = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            SigningInfo s = p.signingInfo;
            if (s != null) all = s.getApkContentsSigners();
        }
        if (all == null) all = p.signatures;
        if (all != null) for (Signature s : all) out.add(s.toCharsString());
        return out;
    }

    /** Copies the checked file into an installer session and commits it; {@link InstallReceiver} hears the answer. */
    static void install(Context c, File apk) throws Failure {
        PackageInstaller installer = c.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params =
                new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(c.getPackageName());
        params.setSize(apk.length());
        // Never silent: the system asks the viewer, also on the versions that would let an app update itself quietly.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED);
        }
        int id = -1;
        try {
            id = installer.createSession(params);
            try (PackageInstaller.Session session = installer.openSession(id)) {
                try (InputStream in = new FileInputStream(apk);
                     OutputStream to = session.openWrite("base.apk", 0, apk.length())) {
                    byte[] buf = new byte[32 * 1024];
                    for (int n; (n = in.read(buf)) > 0; ) to.write(buf, 0, n);
                    session.fsync(to);
                }
                // Mutable: the installer adds the status and the confirm intent. Explicit: only our receiver gets it.
                int flags = PendingIntent.FLAG_UPDATE_CURRENT;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) flags |= PendingIntent.FLAG_MUTABLE;
                session.commit(PendingIntent.getBroadcast(c, id, new Intent(c, InstallReceiver.class), flags)
                        .getIntentSender());
            }
        } catch (IOException | RuntimeException e) {
            if (id >= 0) {
                try {
                    installer.abandonSession(id);
                } catch (RuntimeException ignored) {
                    Log.w(TAG, "abandon failed");
                }
            }
            throw new Failure(R.string.update_err_install, e);
        } finally {
            if (!apk.delete()) Log.w(TAG, "could not delete the download");
        }
    }

    private Updater() {
    }
}
