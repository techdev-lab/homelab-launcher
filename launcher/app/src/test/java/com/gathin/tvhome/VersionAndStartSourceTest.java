package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.junit.Test;

public class VersionAndStartSourceTest {

    private static String main() throws IOException {
        return new String(Files.readAllBytes(Paths.get("src/main/java/com/gathin/tvhome/MainActivity.java")),
                StandardCharsets.UTF_8);
    }

    @Test
    public void shownVersionDropsTheFlavorSuffix() {
        assertEquals("4.0.2", UpdateRules.displayVersion("4.0.2-online"));
        assertEquals("4.0.2", UpdateRules.displayVersion("4.0.2-offline"));
        assertEquals("4.0.2", UpdateRules.displayVersion("4.0.2"));
        assertEquals("?", UpdateRules.displayVersion(null));
        assertEquals("?", UpdateRules.displayVersion(""));
    }

    @Test
    public void refusedStartsAreCaught() throws IOException {
        assertFalse(main().contains("catch (ActivityNotFoundException e)"));
    }

    @Test
    public void vendorSettingsMustBeExported() throws IOException {
        assertTrue(main().contains("vendor.activityInfo.exported"));
    }

    @Test
    public void storageReceiverIsRegisteredAndReleased() throws IOException {
        String source = main();
        assertTrue(source.contains("registerReceiver(storageReceiver, storageFilter"));
        assertTrue(source.contains("unregisterReceiver(storageReceiver)"));
    }

    @Test
    public void settingsMarkHiddenRowsOnBothSides() throws IOException {
        String source = new String(Files.readAllBytes(Paths.get(
                "src/main/java/com/gathin/tvhome/LauncherSettingsActivity.java")), StandardCharsets.UTF_8);
        assertTrue(source.contains("showMore(moreAbove, scrolls && topRow > 0)"));
        assertTrue(source.contains("showMore(moreMark, scrolls && last < n - 1)"));
    }
}
