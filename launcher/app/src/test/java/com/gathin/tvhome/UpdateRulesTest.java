package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Set;

import org.junit.Test;

public class UpdateRulesTest {

    @Test
    public void tagFormat() {
        for (String ok : new String[]{"4", "v4", "4.0", "v4.0.1", "4.0.1.2"}) assertTrue(ok, UpdateRules.validTag(ok));
        for (String bad : new String[]{null, "", "v4.0.1-beta", "4.0.1.2.3", "V4.0", "4.0/../x", "4.0 ", "4.0\n",
                "1234567890.0"}) {
            assertFalse(String.valueOf(bad), UpdateRules.validTag(bad));
        }
        assertTrue(UpdateRules.isNewer("v4.0.1", "4.0.0-online"));
        assertTrue(UpdateRules.isNewer("4.0.0.1", "4.0.0"));
        assertFalse(UpdateRules.isNewer("4.0", "4.0.0-online"));
        assertFalse(UpdateRules.isNewer("3.9.9", "4.0.0"));
        assertFalse(UpdateRules.isNewer("4.1.0", null));
        assertTrue(UpdateRules.isNewer("v4.1", "4-online"));
        assertFalse(UpdateRules.isNewer("v4", "4-online"));
        assertTrue(UpdateRules.isNewer("v4", "3.2.0-online"));
        assertFalse(UpdateRules.isNewer("v4.0.0", "4-online"));
    }

    @Test
    public void addressAndRedirectAllowlist() {
        assertEquals("https://github.com/techdev-lab/homelab-launcher/releases/download/v4.0.1/HomeLab-Launcher.apk",
                UpdateRules.apkUrl("", "v4.0.1"));
        assertNull(UpdateRules.apkUrl("", "../../evil"));
        assertTrue(UpdateRules.allowed("https://github.com/x", ""));
        assertTrue(UpdateRules.allowed("https://release-assets.githubusercontent.com/x?sig=a%2Bb", ""));
        for (String bad : new String[]{null, "http://github.com/x", "https://githubusercontent.com/x",
                "https://evilgithubusercontent.com/x", "https://github.com.evil.example/x",
                "https://evil.example/github.com", "https://github.com@evil.example/x",
                "https://user@github.com/x", "https://github.com:8443/x", "file:///sdcard/x.apk"}) {
            assertFalse(String.valueOf(bad), UpdateRules.allowed(bad, ""));
        }
        assertEquals(5, UpdateRules.MAX_REDIRECTS);
    }

    @Test
    public void sizeCapAndSpace() {
        assertFalse(UpdateRules.tooLarge(UpdateRules.MAX_APK_BYTES));
        assertTrue(UpdateRules.tooLarge(UpdateRules.MAX_APK_BYTES + 1));
        assertEquals(300, UpdateRules.spaceNeeded(100));
        assertEquals(3 * UpdateRules.MAX_APK_BYTES, UpdateRules.spaceNeeded(-1));
    }

    @Test
    public void refusals() {
        Set<String> a = Collections.singleton("a"), b = Collections.singleton("b"), none = Collections.emptySet();
        assertEquals(UpdateRules.Refusal.NONE, UpdateRules.refusal("p", 12, a, "p", 13, a));
        assertEquals(UpdateRules.Refusal.UNREADABLE, UpdateRules.refusal("p", 12, a, null, 0, none));
        assertEquals(UpdateRules.Refusal.OTHER_PACKAGE, UpdateRules.refusal("p", 12, a, "q", 13, a));
        assertEquals(UpdateRules.Refusal.NOT_NEWER, UpdateRules.refusal("p", 12, a, "p", 12, a));
        assertEquals(UpdateRules.Refusal.OTHER_SIGNER, UpdateRules.refusal("p", 12, a, "p", 13, b));
        assertEquals(UpdateRules.Refusal.OTHER_SIGNER, UpdateRules.refusal("p", 12, none, "p", 13, none));
    }

    @Test
    public void oncePerDay() {
        long day = UpdateRules.CHECK_EVERY_MS;
        assertTrue(UpdateRules.checkDue(0, 5));
        assertFalse(UpdateRules.checkDue(1000, 1000 + day - 1));
        assertTrue(UpdateRules.checkDue(1000, 1000 + day));
        assertTrue(UpdateRules.checkDue(1000, 500));
    }

    @Test
    public void dismissHidesThatVersionOnly() {
        assertTrue(UpdateRules.showNotice("v4.0.1", null, "4.0.0-online"));
        assertFalse(UpdateRules.showNotice("v4.0.1", "v4.0.1", "4.0.0-online"));
        assertTrue(UpdateRules.showNotice("v4.0.2", "v4.0.1", "4.0.0-online"));
        assertFalse(UpdateRules.showNotice("v4.0.1", null, "4.0.1-online"));
        assertFalse(UpdateRules.showNotice(null, null, "4.0.0"));
    }

    @Test
    public void testAddressGuard() {
        String lan = "http://test-host:8000";
        assertEquals(lan, UpdateRules.testBase(lan, true));
        assertEquals("", UpdateRules.testBase(lan, false));
        assertEquals("", UpdateRules.testBase("https://evil.example", true));
        assertEquals("", UpdateRules.testBase("http://h:8000/path", true));
        assertTrue(UpdateRules.allowed(lan + "/latest.json", lan));
        assertFalse(UpdateRules.allowed("https://github.com/x", lan));
    }

    /** Runs in both build types: a release build carries no test address, whatever was passed to Gradle. */
    @Test
    public void releaseBuildCannotBePointedElsewhere() throws Exception {
        if (!BuildConfig.DEBUG) assertEquals("", BuildConfig.UPDATE_TEST_URL);
        String gradle = new String(Files.readAllBytes(new File("build.gradle").toPath()), StandardCharsets.UTF_8);
        String release = gradle.substring(gradle.indexOf("        release {"), gradle.indexOf("    // Two builds"));
        assertFalse(release.contains("updateTestUrl"));
        assertFalse(release.contains("UPDATE_TEST_URL"));
    }

    @Test
    public void ramadanReminderLine() {
        RamadanSeason s = RamadanSeason.of(1448, LocalDate.of(2027, 2, 8), LocalDate.of(2027, 3, 10), 0, null, 0);
        assertEquals(RamadanSeason.Line.NONE, s.line(s.start.minusDays(61)));
        assertEquals(RamadanSeason.Line.DAYS_LEFT, s.line(s.start.minusDays(60)));
        assertEquals(RamadanSeason.Line.GREETING, s.line(s.start));
        assertEquals(RamadanSeason.Line.DAY, s.line(s.start.plusDays(1)));
        assertEquals(RamadanSeason.Line.NONE, s.line(s.eid));
    }

    @Test
    public void hijriEra() {
        assertEquals("x 1448 H", Hijri.withEra("x 1448 AH", "H"));
    }
}
