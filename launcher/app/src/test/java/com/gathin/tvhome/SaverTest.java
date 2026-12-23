package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SaverTest {

    @Test
    public void anUpgradeOrAnUnknownValueKeepsTheClassicFace() {
        assertEquals(Saver.CLASSIC, Saver.face(""));
        assertEquals(Saver.CLASSIC, Saver.face(null));
        assertEquals(Saver.CLASSIC, Saver.face("x"));
        assertEquals(Saver.LANTERNS, Saver.face("lanterns"));
        assertEquals(Saver.NIGHT, Saver.palette(null));
        assertEquals(Saver.CREAM, Saver.palette("cream"));
    }

    @Test
    public void withoutRotateTheFaceStays() {
        assertEquals(Saver.ANALOG, Saver.faceAt(Saver.ANALOG, false, 1000));
    }

    @Test
    public void rotateChangesEveryTenMinutesAndWraps() {
        assertEquals(Saver.MADINAH, Saver.faceAt(Saver.MADINAH, true, 9));
        assertEquals(Saver.LANTERNS, Saver.faceAt(Saver.MADINAH, true, 10));
        assertEquals(Saver.DIGITAL, Saver.faceAt(Saver.MADINAH, true, 20));
        assertEquals(Saver.DIGITAL, Saver.faceAt(Saver.CLASSIC, true, 0));
        assertEquals(Saver.DIGITAL, Saver.faceAt(Saver.DIGITAL, true, 50));
    }

    @Test
    public void theDriftMovesAndStaysInsideTheMargin() {
        for (long m = 0; m < 400; m++) {
            assertTrue(Math.abs(Saver.driftX(m)) <= Saver.DRIFT_X);
            assertTrue(Math.abs(Saver.driftY(m)) <= Saver.DRIFT_Y);
            assertTrue(Saver.driftX(m) != Saver.driftX(m + 1) || Saver.driftY(m) != Saver.driftY(m + 1));
        }
    }
}
