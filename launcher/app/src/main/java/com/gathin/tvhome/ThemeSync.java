package com.gathin.tvhome;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Which on-TV choices a theme change clears. A new theme_revision token clears all of them; with the same token
 * only the choice whose config.json value changed is cleared. Pure Java, tested in ThemeSyncTest.
 */
final class ThemeSync {
    /** Preference keys, named like the config.json keys they override. */
    static final String[] KEYS = {"columns", "animations", "advanced_effects",
            Config.WALLPAPER_MODE_KEY, Config.BACKGROUND_COLOR_KEY};
    static final String ABSENT = "absent";

    /** What to remove from the preferences and the new baseline to store. */
    static final class Result {
        final List<String> clear;
        final String token;
        final String[] values;

        private Result(List<String> clear, String token, String[] values) {
            this.clear = clear;
            this.token = token;
            this.values = values;
        }
    }

    /**
     * @param seenToken  the stored token, or null when none is stored
     * @param seenValues the stored theme values, or null when none are stored
     * @param legacy     the "length@mtime:token" string of an older version, or null
     * @param token      the token on disk now, or {@link #ABSENT}
     * @param values     the values in config.json now, in {@link #KEYS} order; null when it is missing or unparsable
     * @return null when nothing is to be cleared or stored (the old baseline stays)
     */
    static Result decide(String seenToken, String[] seenValues, String legacy, String token, String[] values) {
        List<String> clear = new ArrayList<>();
        if (seenToken == null && legacy == null) {
            // First run: choices survive, unless a theme was already pushed or reset with a revision.
            if (!ABSENT.equals(token)) clear.addAll(Arrays.asList(KEYS));
            if (values == null) {
                values = new String[KEYS.length];
                Arrays.fill(values, "");
            }
            return new Result(clear, token, values);
        }
        if (seenToken == null) seenToken = legacy.substring(legacy.indexOf(':') + 1);
        if (values == null || (ABSENT.equals(token) && !ABSENT.equals(seenToken))) return null;
        if (!token.equals(seenToken)) {
            clear.addAll(Arrays.asList(KEYS));
        } else if (seenValues != null) {
            for (int i = 0; i < KEYS.length; i++) {
                if (!values[i].equals(seenValues[i])) clear.add(KEYS[i]);
            }
            if (clear.isEmpty()) return null;
        }
        return new Result(clear, token, values);
    }

    private ThemeSync() {
    }
}
