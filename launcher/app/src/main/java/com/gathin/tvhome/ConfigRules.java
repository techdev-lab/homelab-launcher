package com.gathin.tvhome;

/**
 * Checks for the config.json values that decide what the launcher starts. The file sits in external app storage, where
 * other apps can write it on Android 8 to 10, so it is not trusted: a value that fails here keeps the built-in one.
 * An empty string stays valid (it switches the feature off). Pure Java, unit tested on the JVM.
 */
final class ConfigRules {
    static final int MAX_BYTES = 64 * 1024;
    static final int MAX_SETTINGS_KEYS = 32;

    private ConfigRules() {
    }

    static String packageValue(String value, String fallback) {
        return value.isEmpty() || AppKeys.validPackage(value) ? value : fallback;
    }

    /**
     * An intent action. Android's own actions (install, delete, call, reset and so on) are refused except VIEW and
     * MAIN; vendor actions such as com.xgimi.action.hdmiPlayer pass.
     */
    static String action(String value, String fallback) {
        if (value.isEmpty()) return value;
        if (!value.matches("[A-Za-z0-9_.]{3,150}")) return fallback;
        boolean platform = value.startsWith("android.") || value.startsWith("com.android.internal.");
        return !platform || value.equals("android.intent.action.VIEW") || value.equals("android.intent.action.MAIN")
                ? value : fallback;
    }

    /** "package/class" or "package/.Class", never a component of the launcher itself. */
    static String component(String value, String ownPackage, String fallback) {
        if (value.isEmpty()) return value;
        if (!value.matches("[A-Za-z0-9_.]{3,150}/[A-Za-z0-9_.$]{1,200}")) return fallback;
        return value.substring(0, value.indexOf('/')).equals(ownPackage) ? fallback : value;
    }

    /** Remote keys that open Settings: a list naming Home, Back, the arrows, OK or Power is ignored as a whole. */
    static int[] settingsKeys(int[] keys, int[] fallback) {
        if (keys.length > MAX_SETTINGS_KEYS) return fallback;
        for (int key : keys) if (AppKeys.protectedKey(key)) return fallback;
        return keys;
    }
}
