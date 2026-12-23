package com.gathin.tvhome;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class ThemeSyncTest {
    private static final String[] SEEN = {"5", "true", "", "serene", ""};

    @Test
    public void pushThatChangesOnlyOtherKeysClearsNothing() {
        // An app_keys-only push: same token, same five values.
        assertNull(ThemeSync.decide("r1", SEEN, null, "r1", SEEN.clone()));
        assertNull(ThemeSync.decide("absent", SEEN, null, "absent", SEEN.clone()));
    }

    @Test
    public void oneChangedValueClearsOnlyThatChoice() {
        String[] now = {"6", "true", "", "serene", ""};
        ThemeSync.Result r = ThemeSync.decide("r1", SEEN, null, "r1", now);
        assertEquals(Collections.singletonList("columns"), r.clear);
        assertArrayEquals(now, r.values);
    }

    @Test
    public void newTokenClearsAll() {
        assertEquals(Arrays.asList(ThemeSync.KEYS), ThemeSync.decide("r1", SEEN, null, "r2", SEEN).clear);
        assertEquals(Arrays.asList(ThemeSync.KEYS), ThemeSync.decide("absent", SEEN, null, "r1", SEEN).clear);
    }

    @Test
    public void missingOrBadConfigKeepsTheBaseline() {
        assertNull(ThemeSync.decide("r1", SEEN, null, "r1", null));
        assertNull(ThemeSync.decide("r1", SEEN, null, "r2", null));
        assertNull(ThemeSync.decide(null, null, "10@20:r1", "r1", null));
    }

    @Test
    public void vanishedTokenKeepsTheBaseline() {
        assertNull(ThemeSync.decide("r1", SEEN, null, "absent", new String[]{"6", "true", "", "serene", ""}));
    }

    @Test
    public void oldFormatSeedsWithoutClearing() {
        for (String token : new String[]{"r1", "absent"}) {
            ThemeSync.Result r = ThemeSync.decide(null, null, "10@20:" + token, token, SEEN);
            assertEquals(Collections.emptyList(), r.clear);
            assertEquals(token, r.token);
            assertArrayEquals(SEEN, r.values);
        }
    }

    @Test
    public void oldFormatWithANewerTokenClearsAll() {
        assertEquals(Arrays.asList(ThemeSync.KEYS), ThemeSync.decide(null, null, "absent:r1", "r2", SEEN).clear);
    }

    @Test
    public void firstRunKeepsChoicesUnlessATokenIsThere() {
        assertEquals(Collections.emptyList(), ThemeSync.decide(null, null, null, "absent", SEEN).clear);
        assertEquals(Arrays.asList(ThemeSync.KEYS), ThemeSync.decide(null, null, null, "r1", SEEN).clear);
        assertArrayEquals(new String[]{"", "", "", "", ""},
                ThemeSync.decide(null, null, null, "absent", null).values);
    }
}
