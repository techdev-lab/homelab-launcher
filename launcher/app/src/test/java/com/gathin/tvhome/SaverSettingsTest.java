package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.Test;

/** The Face and Colours cards of the screensaver section: side by side, chosen from a list opened by OK. */
public class SaverSettingsTest {
    private static String read(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static String screen() throws IOException {
        return read(new File("src/main/java/com/gathin/tvhome/LauncherSettingsActivity.java"));
    }

    @Test
    public void faceAndColoursOpenAListAndNeverStepWithArrows() throws IOException {
        String source = screen();
        assertFalse(source.contains("picker(SAVER"));
        assertTrue(source.contains("saverList(R.string.saver_face_label"));
        assertTrue(source.contains("saverList(R.string.saver_palette_label"));
        int start = source.indexOf("private void saverList(");
        String helper = source.substring(start, source.indexOf("\n    }\n", start));
        assertTrue(helper.contains(".list = true"));
        assertTrue(helper.contains("setSingleChoiceItems"));
        assertTrue(helper.contains("changed()"));
        assertFalse(helper.contains("recreate"));
    }

    @Test
    public void noLanguageStillSaysTheArrowsChooseTheFace() throws IOException {
        int seen = 0;
        for (File dir : new File("src/main/res").listFiles()) {
            File strings = new File(dir, "strings.xml");
            if (!dir.getName().startsWith("values") || !strings.isFile()) continue;
            for (String line : read(strings).split("\n")) {
                if (!line.contains("name=\"saver_face_hint\"")) continue;
                assertTrue(dir.getName(), line.contains("OK"));
                seen++;
            }
        }
        assertEquals(16, seen);
    }

    @Test
    public void arrowsOnTheTwoCardsMoveBetweenThemInBothDirections() {
        for (boolean rtl : new boolean[]{false, true}) {
            SettingsNav nav = new SettingsNav(new int[][]{{3, 3, 3, 3}}, rtl);
            int next = rtl ? SettingsNav.LEFT : SettingsNav.RIGHT;
            int back = rtl ? SettingsNav.RIGHT : SettingsNav.LEFT;
            SettingsNav.Spot face = new SettingsNav.Spot(0, 0), colours = new SettingsNav.Spot(0, 1);
            assertEquals(colours, nav.move(face, next));
            assertEquals(face, nav.move(colours, back));
            assertEquals(colours, nav.move(colours, next));
        }
    }
}
