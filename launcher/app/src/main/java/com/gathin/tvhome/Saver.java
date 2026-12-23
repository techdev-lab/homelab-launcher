package com.gathin.tvhome;

/** The screensaver's choices: which face, which palette, the rotation and the burn-in drift. Pure Java. */
final class Saver {
    static final String CLASSIC = "classic", DIGITAL = "digital", ANALOG = "analog", MAKKAH = "makkah",
            MADINAH = "madinah", LANTERNS = "lanterns";
    /** Classic first: it is the default, so an upgrade keeps the screensaver it had. */
    static final String[] FACES = {CLASSIC, DIGITAL, ANALOG, MAKKAH, MADINAH, LANTERNS};
    /** What "rotate" goes through: the drawn faces. Classic is a layout of its own and stays a fixed choice. */
    private static final String[] ROTATION = {DIGITAL, ANALOG, MAKKAH, MADINAH, LANTERNS};
    static final String NIGHT = "night", EMERALD = "emerald", CREAM = "cream";
    static final String[] PALETTES = {NIGHT, EMERALD, CREAM};
    static final int ROTATE_MINUTES = 10;
    /** The farthest the picture moves from the middle, in the 1280x720 design: under the faces' own margins. */
    static final float DRIFT_X = 24f, DRIFT_Y = 14f;

    private Saver() {
    }

    static String face(String chosen) {
        for (String f : FACES) if (f.equals(chosen)) return f;
        return CLASSIC;
    }

    static String palette(String chosen) {
        for (String p : PALETTES) if (p.equals(chosen)) return p;
        return NIGHT;
    }

    /** The face on screen {@code minutes} after the screensaver started. */
    static String faceAt(String chosen, boolean rotate, long minutes) {
        String face = face(chosen);
        if (!rotate) return face;
        int start = 0;
        for (int i = 0; i < ROTATION.length; i++) if (ROTATION[i].equals(face)) start = i;
        return ROTATION[(int) ((start + Math.max(0, minutes) / ROTATE_MINUTES) % ROTATION.length)];
    }

    /** Burn-in: where the picture sits in minute {@code minute}. Two periods that do not line up. */
    static float driftX(long minute) {
        return (float) (DRIFT_X * Math.sin(2 * Math.PI * (minute % 17) / 17.0));
    }

    static float driftY(long minute) {
        return (float) (DRIFT_Y * Math.sin(2 * Math.PI * (minute % 11) / 11.0));
    }
}
