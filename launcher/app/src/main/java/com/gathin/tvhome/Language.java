package com.gathin.tvhome;

import android.app.LocaleManager;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The language a component that Android starts on its own (the screensaver) should use. The home screen gets its
 * language from MainActivity.attachBaseContext and from Android's per-app language; a DreamService gets neither,
 * so without this it follows the TV's system language and shows English on an Arabic home screen.
 */
final class Language {

    /** The languages config.json and Launcher settings can ask for: one per translated values folder. */
    static final String[] CODES = {"ar", "en", "ca", "de", "es", "fr", "id", "pl", "pt", "ru", "sr-Latn", "th", "tr",
            "ur", "zh-CN", "zh-TW"};

    private Language() {
    }

    /**
     * The entry of {@link #CODES} a tag stands for, or null. Takes BCP 47 tags ("fr-FR", "zh-Hant"), resource
     * qualifiers ("zh-rCN", "b+sr+Latn") and the legacy code Android still reports for Indonesian ("in"). Serbian
     * is translated in Latin script only.
     */
    static String canonical(String tag) {
        if (tag == null) return null;
        if (tag.startsWith("b+")) tag = tag.substring(2).replace('+', '-');
        if (!tag.matches("[A-Za-z]{2,3}([-_][A-Za-z0-9]+)*")) return null;
        String[] parts = tag.split("[-_]");
        String code = parts[0];
        List<String> rest = Arrays.asList(parts).subList(1, parts.length);
        if ("in".equals(code)) code = "id";
        if ("sr".equals(code)) return rest.contains("Latn") ? "sr-Latn" : null;
        if ("zh".equals(code)) {
            boolean traditional = !rest.contains("Hans") && (rest.contains("Hant") || rest.contains("TW")
                    || rest.contains("rTW") || rest.contains("HK") || rest.contains("MO"));
            return traditional ? "zh-TW" : "zh-CN";
        }
        for (String c : CODES) if (c.equals(code)) return c;
        return null;
    }

    static boolean supported(String code) {
        return canonical(code) != null;
    }

    /** The settings choice for a tag in force: "fr-FR" is "fr"; anything else is "system". */
    static String choice(String tag) {
        String code = canonical(tag);
        return code == null ? "system" : code;
    }

    /**
     * The language tag to use, or null to keep the TV's language. config.json "language" ({@link #CODES}) wins, then
     * the launcher's own Android 13+ language (cmd locale set-app-locales), then the TV's.
     */
    static String pick(String configLanguage, String appLocaleTag) {
        if (supported(configLanguage)) return canonical(configLanguage);
        if (appLocaleTag != null && !appLocaleTag.isEmpty()) return appLocaleTag;
        return null;
    }

    /**
     * Text as a literal in a TextClock/DateFormat pattern: quoted, with a quote inside doubled. Empty stays empty,
     * because an empty quoted pair would print one apostrophe.
     */
    static String quote(String text) {
        return text.isEmpty() ? "" : "'" + text.replace("'", "''") + "'";
    }

    /** The base context with that language applied (its resources, so layout-ar and values-ar come with it). */
    static Context wrap(Context base) {
        String tag = pick(Config.language(base), appLocaleTag(base));
        if (tag == null) return base;
        Locale locale = Locale.forLanguageTag(tag);
        // Date and number formatting reads the process default, not the context's locale (as in MainActivity).
        Locale.setDefault(locale);
        Configuration c = new Configuration(base.getResources().getConfiguration());
        c.setLocale(locale);
        return base.createConfigurationContext(c);
    }

    static String appLocaleTag(Context base) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null;
        LocaleManager manager = base.getSystemService(LocaleManager.class);
        if (manager == null) return null;
        LocaleList locales = manager.getApplicationLocales();
        return locales.isEmpty() ? null : locales.get(0).toLanguageTag();
    }
}
