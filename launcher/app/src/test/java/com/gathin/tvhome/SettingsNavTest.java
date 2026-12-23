package com.gathin.tvhome;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

public class SettingsNavTest {
    // Section 0: [4,2] [3,3] [2,2]; section 1: [6]; section 2: nothing.
    private static final int[][] SPANS = {{4, 2, 3, 3, 2, 2}, {6}, {}};

    private static SettingsNav nav(boolean rtl) {
        return new SettingsNav(SPANS, rtl);
    }

    private static SettingsNav.Spot at(int section, int tile) {
        return new SettingsNav.Spot(section, tile);
    }

    @Test
    public void tilesArePackedIntoRowsOfSixColumns() {
        assertArrayEquals(new int[][]{{0, 1}, {2, 3}, {4, 5}}, SettingsNav.pack(SPANS[0]));
        assertArrayEquals(new int[][]{{0}, {1}}, SettingsNav.pack(new int[]{4, 3}));
        assertEquals(0, SettingsNav.pack(new int[0]).length);
    }

    @Test(expected = IllegalArgumentException.class)
    public void aTileWiderThanTheGridIsRejected() {
        SettingsNav.pack(new int[]{7});
    }

    @Test
    public void theKeyTowardTheRailReachesItFromEveryRow() {
        for (boolean rtl : new boolean[]{false, true}) {
            int back = rtl ? SettingsNav.RIGHT : SettingsNav.LEFT;
            SettingsNav nav = nav(rtl);
            assertEquals(at(0, 0), nav.move(at(0, 1), back));
            for (int first : new int[]{0, 2, 4}) assertEquals(at(0, SettingsNav.RAIL), nav.move(at(0, first), back));
            assertEquals(at(0, SettingsNav.RAIL), nav.move(at(0, SettingsNav.RAIL), back));
        }
    }

    @Test
    public void theEndEdgeStaysAndTheKeysMirror() {
        assertEquals(at(0, 1), nav(false).move(at(0, 1), SettingsNav.RIGHT));
        assertEquals(at(0, 1), nav(false).move(at(0, 0), SettingsNav.RIGHT));
        assertEquals(at(0, 1), nav(true).move(at(0, 0), SettingsNav.LEFT));
    }

    @Test
    public void verticalKeysFollowTheColumnAndStopAtTheEnds() {
        SettingsNav nav = nav(false);
        assertEquals(at(0, 2), nav.move(at(0, 0), SettingsNav.DOWN));
        assertEquals(at(0, 3), nav.move(at(0, 1), SettingsNav.DOWN));
        assertEquals(at(0, 5), nav.move(at(0, 3), SettingsNav.DOWN));
        assertEquals(at(0, 1), nav.move(at(0, 3), SettingsNav.UP));
        assertEquals(at(0, 0), nav.move(at(0, 0), SettingsNav.UP));
        assertEquals(at(0, 4), nav.move(at(0, 4), SettingsNav.DOWN));
    }

    @Test
    public void theRailRestoresTheLastTileOfEachSection() {
        SettingsNav nav = nav(false);
        nav.remember(0, 3);
        nav.remember(0, 99);
        assertEquals(at(0, 3), nav.move(at(0, SettingsNav.RAIL), SettingsNav.RIGHT));
        assertEquals(at(1, SettingsNav.RAIL), nav.move(at(0, SettingsNav.RAIL), SettingsNav.DOWN));
        assertEquals(at(2, SettingsNav.RAIL), nav.move(at(2, SettingsNav.RAIL), SettingsNav.RIGHT));
        assertEquals(at(2, SettingsNav.RAIL), nav.move(at(2, SettingsNav.RAIL), SettingsNav.DOWN));
    }

    @Test
    public void everyTileIsReachableOnBothScreens() {
        for (boolean rtl : new boolean[]{false, true}) {
            SettingsNav nav = nav(rtl);
            Set<SettingsNav.Spot> seen = new HashSet<>();
            ArrayDeque<SettingsNav.Spot> queue = new ArrayDeque<>();
            queue.add(at(0, SettingsNav.RAIL));
            while (!queue.isEmpty()) {
                SettingsNav.Spot spot = queue.poll();
                if (!seen.add(spot)) continue;
                for (int dir = 0; dir < 4; dir++) queue.add(nav.move(spot, dir));
            }
            assertEquals(3 + 6 + 1, seen.size());
        }
    }

    @Test
    public void verticalMovesAreReversibleOnBothScreens() {
        for (boolean rtl : new boolean[]{false, true}) {
            SettingsNav nav = new SettingsNav(new int[][]{{6, 3, 3, 2, 2, 2}}, rtl);
            assertEquals(at(0, 3), nav.move(at(0, 1), SettingsNav.DOWN));
            assertEquals(at(0, 1), nav.move(at(0, 3), SettingsNav.UP));
            // up then down, from a tile the column rule alone would not return to
            assertEquals(at(0, 1), nav.move(at(0, 4), SettingsNav.UP));
            assertEquals(at(0, 4), nav.move(at(0, 1), SettingsNav.DOWN));
            // two up, two down
            assertEquals(at(0, 1), nav.move(at(0, 4), SettingsNav.UP));
            assertEquals(at(0, 0), nav.move(at(0, 1), SettingsNav.UP));
            assertEquals(at(0, 1), nav.move(at(0, 0), SettingsNav.DOWN));
            assertEquals(at(0, 4), nav.move(at(0, 1), SettingsNav.DOWN));
            // a horizontal key forgets the way back
            assertEquals(at(0, 1), nav.move(at(0, 4), SettingsNav.UP));
            assertEquals(at(0, 2), nav.move(at(0, 1), rtl ? SettingsNav.LEFT : SettingsNav.RIGHT));
            assertEquals(at(0, 5), nav.move(at(0, 2), SettingsNav.DOWN));
        }
    }

    /** Full rows lead down and up in order. */
    @Test
    public void fullWidthRowsLeadDownInOrderOnBothScreens() {
        for (boolean rtl : new boolean[]{false, true}) {
            SettingsNav nav = new SettingsNav(new int[][]{{6, 6, 3, 3}}, rtl);
            assertEquals(at(0, 1), nav.move(at(0, 0), SettingsNav.DOWN));
            assertEquals(at(0, 0), nav.move(at(0, 1), SettingsNav.UP));
            assertEquals(at(0, 1), nav.move(at(0, 2), SettingsNav.UP));
            assertEquals(at(0, 1), nav.move(at(0, 3), SettingsNav.UP));
            int back = rtl ? SettingsNav.RIGHT : SettingsNav.LEFT;
            assertEquals(at(0, SettingsNav.RAIL), nav.move(at(0, 0), back));
            assertEquals(at(0, SettingsNav.RAIL), nav.move(at(0, 1), back));
        }
    }

    /** The head of the Look section: wallpapers; language and plain colour; home look, clock and text size. */
    @Test
    public void theLookSectionHeadMovesByColumnOnBothScreens() {
        int[] look = {6, 3, 3, 2, 2, 2};
        assertArrayEquals(new int[][]{{0}, {1, 2}, {3, 4, 5}}, SettingsNav.pack(look));
        for (boolean rtl : new boolean[]{false, true}) {
            SettingsNav nav = new SettingsNav(new int[][]{look}, rtl);
            assertEquals(at(0, 1), nav.move(at(0, 0), SettingsNav.DOWN));
            assertEquals(at(0, 3), nav.move(at(0, 1), SettingsNav.DOWN));
            assertEquals(at(0, 5), nav.move(at(0, 2), SettingsNav.DOWN));
            assertEquals(at(0, 1), nav.move(at(0, 3), SettingsNav.UP));
            assertEquals(at(0, 2), nav.move(at(0, 5), SettingsNav.UP));
            assertEquals(at(0, 2), nav.move(at(0, 1), rtl ? SettingsNav.LEFT : SettingsNav.RIGHT));
        }
    }

    @Test
    public void anOpenTileStepsAndStopsAtBothEnds() {
        assertEquals(1, SettingsNav.step(0, 3, SettingsNav.RIGHT, false));
        assertEquals(1, SettingsNav.step(0, 3, SettingsNav.LEFT, true));
        assertEquals(0, SettingsNav.step(0, 3, SettingsNav.LEFT, false));
        assertEquals(2, SettingsNav.step(2, 3, SettingsNav.RIGHT, false));
        assertEquals(1, SettingsNav.step(1, 3, SettingsNav.UP, false));
    }

    @Test
    public void okTwiceOnAnUnlistedValueSavesNothing() {
        assertFalse(SettingsNav.saves(-1, -1));
        assertFalse(SettingsNav.saves(2, 2));
        assertTrue(SettingsNav.saves(-1, SettingsNav.step(-1, 4, SettingsNav.RIGHT, false)));
        assertEquals(0, SettingsNav.step(-1, 4, SettingsNav.LEFT, false));
        assertEquals(-1, SettingsNav.step(-1, 4, SettingsNav.UP, false));
    }
}
