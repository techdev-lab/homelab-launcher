package com.gathin.tvhome;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.io.File;

/**
 * The update, with its progress: check, "unknown apps" permission, download, checks, then the system's own confirm
 * dialog. Opened by the viewer only. The confirm dialog is started only while this screen is in front.
 */
public class UpdateActivity extends Activity {

    /** The screen on show, if any: the installer's answer goes to it. Main thread only. */
    private static UpdateActivity current;

    private final Handler main = new Handler(Looper.getMainLooper());
    private TextView status;
    private Button action;
    private ProgressBar progress;
    private boolean front, running, waitingPermission;
    private Intent pendingConfirm;
    private volatile boolean cancelled;
    private String tag;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(Language.wrap(base));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_update);
        status = findViewById(R.id.updateStatus);
        progress = findViewById(R.id.updateProgress);
        action = findViewById(R.id.updateAction);
        current = this;
        start();
    }

    private void start() {
        if (running) return;
        running = true;
        cancelled = false;
        waitingPermission = false;
        action.setVisibility(View.GONE);
        status.setText(R.string.update_checking);
        Context app = getApplicationContext();
        new Thread(() -> {
            String latest = ReleaseCheck.latestTag();
            main.post(() -> {
                if (cancelled || isFinishing()) return;
                if (latest == null) {
                    show(R.string.update_none);
                } else if (!UpdateRules.isNewer(latest, UpdatePrefs.installedName(app))) {
                    show(R.string.update_current);
                } else {
                    tag = latest;
                    // Asked before the download, so nothing is fetched that could not be installed.
                    if (getPackageManager().canRequestPackageInstalls()) download();
                    else askPermission();
                }
            });
        }, "TvHome.Update").start();
    }

    private void askPermission() {
        running = false;
        waitingPermission = true;
        status.setText(R.string.update_permission);
        button(R.string.update_permission_button, () -> {
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName())));
            } catch (ActivityNotFoundException | SecurityException e) {
                try {
                    startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
                } catch (ActivityNotFoundException | SecurityException e2) {
                    status.setText(R.string.update_permission_missing);
                }
            }
        });
    }

    private void download() {
        running = true;
        waitingPermission = false;
        action.setVisibility(View.GONE);
        percent(0);
        progress.setVisibility(View.VISIBLE);
        Context app = getApplicationContext();
        String wanted = tag;
        new Thread(() -> {
            try {
                Updater.clean(app);
                File apk = Updater.download(app, wanted, () -> cancelled,
                        n -> main.post(() -> percent(n)));
                Updater.verify(app, apk);
                if (cancelled) throw new Updater.Failure(R.string.update_cancelled);
                main.post(() -> {
                    progress.setVisibility(View.GONE);
                    status.setText(R.string.update_installing);
                });
                Updater.install(app, apk);
            } catch (Updater.Failure e) {
                Log.w("TvHome.Update", "update stopped: " + e.getCause());
                if (!cancelled) Updater.clean(app);
                main.post(() -> show(e.message));
            } catch (RuntimeException e) {
                Log.w("TvHome.Update", "update failed: " + e);
                main.post(() -> show(R.string.update_err_install));
            }
        }, "TvHome.Update").start();
    }

    private void percent(int n) {
        status.setText(getString(R.string.update_downloading, n));
        progress.setProgress(n);
    }

    /** An end state: the words and a button to try again. */
    private void show(int message) {
        running = false;
        progress.setVisibility(View.GONE);
        status.setText(message);
        button(R.string.update_retry, this::start);
    }

    private void button(int label, Runnable click) {
        action.setText(label);
        action.setOnClickListener(v -> click.run());
        action.setVisibility(View.VISIBLE);
        action.requestFocus();
    }

    static void confirm(Intent intent) {
        UpdateActivity a = current;
        if (a == null || intent == null) return;
        if (a.front) a.launch(intent);
        else a.pendingConfirm = intent;
    }

    static void failed(int message) {
        if (current != null) current.show(message);
    }

    private void launch(Intent confirm) {
        pendingConfirm = null;
        // Back from the dialog without an answer must not leave a dead screen.
        button(R.string.update_retry, this::start);
        running = false;
        try {
            startActivity(confirm);
        } catch (ActivityNotFoundException | SecurityException e) {
            show(R.string.update_err_install);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        front = true;
        if (pendingConfirm != null) launch(pendingConfirm);
        else if (waitingPermission && getPackageManager().canRequestPackageInstalls()) download();
    }

    @Override
    protected void onPause() {
        front = false;
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        cancelled = true;
        if (current == this) current = null;
        super.onDestroy();
    }
}
