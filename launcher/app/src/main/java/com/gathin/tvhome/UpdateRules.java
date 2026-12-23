package com.gathin.tvhome;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.regex.Pattern;

/** The rules of the self-update (online build). Pure Java so JVM tests can run them without Android. */
final class UpdateRules {

    static final String RELEASES = "https://github.com/techdev-lab/homelab-launcher/releases/download/";
    static final String LATEST_API = "https://api.github.com/repos/techdev-lab/homelab-launcher/releases/latest";
    static final String APK_NAME = "HomeLab-Launcher.apk";
    static final int MAX_REDIRECTS = 5;
    /** The release APK is a few MB; anything near this is not ours. */
    static final long MAX_APK_BYTES = 40L * 1024 * 1024;
    static final long CHECK_EVERY_MS = 24L * 60 * 60 * 1000;

    private static final Pattern TAG = Pattern.compile("v?[0-9]{1,9}(\\.[0-9]{1,9}){0,3}");
    private static final Pattern TEST_BASE = Pattern.compile("http://[A-Za-z0-9][A-Za-z0-9.-]*:\\d{1,5}");

    static boolean validTag(String tag) {
        return tag != null && TAG.matcher(tag).matches();
    }

    /** The installed versionName as Settings shows it: without the flavor suffix; "?" when unknown. */
    static String displayVersion(String installedName) {
        if (installedName == null || installedName.isEmpty()) return "?";
        int dash = installedName.indexOf('-');
        return dash < 0 ? installedName : installedName.substring(0, dash);
    }

    /** True when {@code tag} is valid and newer than the installed versionName ("4.0.0-online"). */
    static boolean isNewer(String tag, String installedName) {
        if (!validTag(tag) || installedName == null) return false;
        int dash = installedName.indexOf('-');
        String installed = dash < 0 ? installedName : installedName.substring(0, dash);
        if (!validTag(installed)) return false;
        String[] a = strip(tag).split("\\."), b = strip(installed).split("\\.");
        for (int i = 0; i < 4; i++) {
            int x = i < a.length ? Integer.parseInt(a[i]) : 0;
            int y = i < b.length ? Integer.parseInt(b[i]) : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    private static String strip(String tag) {
        return tag.startsWith("v") ? tag.substring(1) : tag;
    }

    /**
     * The LAN base a test build reads from, or "" for GitHub. Only a debuggable build may have one; release builds
     * also get an empty constant from Gradle, so this is the second lock.
     */
    static String testBase(String configured, boolean debug) {
        return debug && configured != null && TEST_BASE.matcher(configured).matches() ? configured : "";
    }

    static String latestUrl(String testBase) {
        return testBase.isEmpty() ? LATEST_API : testBase + "/latest.json";
    }

    /** Null when the tag is not a version: nothing else ever goes into the address. */
    static String apkUrl(String testBase, String tag) {
        if (!validTag(tag)) return null;
        return testBase.isEmpty() ? RELEASES + tag + "/" + APK_NAME : testBase + "/" + APK_NAME;
    }

    /**
     * Whether a request (the first or a redirect) may go to {@code url}: HTTPS to github.com or
     * *.githubusercontent.com; in a test build only the test server itself.
     */
    static boolean allowed(String url, String testBase) {
        if (url == null) return false;
        if (!testBase.isEmpty()) return url.startsWith(testBase + "/");
        try {
            URI u = new URI(url);
            String host = u.getHost();
            if (!"https".equalsIgnoreCase(u.getScheme()) || host == null || u.getUserInfo() != null) return false;
            if (u.getPort() != -1 && u.getPort() != 443) return false;
            host = host.toLowerCase(Locale.ROOT);
            return host.equals("github.com") || host.endsWith(".githubusercontent.com");
        } catch (URISyntaxException e) {
            return false;
        }
    }

    static boolean tooLarge(long bytes) {
        return bytes > MAX_APK_BYTES;
    }

    /** Three times the file: the download, the installer's staged copy and the installed one. Unknown size: the cap. */
    static long spaceNeeded(long contentLength) {
        return 3 * (contentLength > 0 ? contentLength : MAX_APK_BYTES);
    }

    enum Refusal { NONE, UNREADABLE, OTHER_PACKAGE, NOT_NEWER, OTHER_SIGNER }

    /** Why a downloaded APK must not be installed. Signers are the certificates, one text each. */
    static Refusal refusal(String ownPackage, long ownCode, java.util.Set<String> ownSigners,
                           String apkPackage, long apkCode, java.util.Set<String> apkSigners) {
        if (apkPackage == null) return Refusal.UNREADABLE;
        if (!apkPackage.equals(ownPackage)) return Refusal.OTHER_PACKAGE;
        if (apkCode <= ownCode) return Refusal.NOT_NEWER;
        if (ownSigners.isEmpty() || !ownSigners.equals(apkSigners)) return Refusal.OTHER_SIGNER;
        return Refusal.NONE;
    }

    /** At most one automatic check a day; a clock set back does not stop the checks. */
    static boolean checkDue(long lastMs, long nowMs) {
        return lastMs <= 0 || nowMs < lastMs || nowMs - lastMs >= CHECK_EVERY_MS;
    }

    /** The home notice: a newer version than the running one, not dismissed for that very tag. */
    static boolean showNotice(String seenTag, String dismissedTag, String installedName) {
        return isNewer(seenTag, installedName) && !seenTag.equals(dismissedTag);
    }

    private UpdateRules() {
    }
}
