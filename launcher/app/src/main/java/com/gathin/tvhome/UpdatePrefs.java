package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;

/** What the update check remembers. Its own file: a config push and "Follow theme" do not touch it. */
final class UpdatePrefs {
    static final String AUTO = "auto", LAST_CHECK = "last_check", SEEN = "seen_tag", DISMISSED = "dismissed_tag";

    static SharedPreferences of(Context c) {
        return c.getSharedPreferences("update", Context.MODE_PRIVATE);
    }

    static String installedName(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    private UpdatePrefs() {
    }
}
