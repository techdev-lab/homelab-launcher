package com.gathin.tvhome;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;

import org.junit.Test;

public class RamadanSeasonTest {
    private static final int YEAR = 1448;
    private static final LocalDate FIRST = LocalDate.of(2027, 2, 8);

    /** A calendar month of {@code length} days starting on {@link #FIRST}. */
    private static RamadanSeason season(int length, int shift, Integer pick) {
        return RamadanSeason.of(YEAR, FIRST, FIRST.plusDays(length), shift,
                pick == null ? null : FIRST.minusDays(shift).plusDays(pick).toString(), YEAR);
    }

    private static int[] calendar(int month, int day) {
        return new int[]{YEAR, month, day, 1};
    }

    @Test
    public void offsetsMoveTheComputedStart() {
        for (int shift = -1; shift <= 1; shift++) {
            RamadanSeason s = season(30, shift, null);
            assertEquals(FIRST.minusDays(shift), s.start);
            assertEquals(FIRST.plusDays(30 - shift), s.eid);
            assertEquals(1, s.day(s.start));
            assertEquals(0, s.day(s.start.minusDays(1)));
        }
    }

    @Test
    public void picksAcrossTheLastDaysOfShaabanAndDayOne() {
        for (int pick : new int[]{-2, 0, 2}) {
            RamadanSeason s = season(30, 0, pick);
            assertEquals(FIRST.plusDays(pick), s.start);
            assertEquals(1, s.day(s.start));
            assertEquals(0, s.day(s.start.minusDays(1)));
            assertEquals(1, s.daysToStart(s.start.minusDays(1)));
            assertArrayEquals(calendar(9, 1), s.hijri(s.start, calendar(9, 1 + pick)));
            assertEquals(8, s.hijri(s.start.minusDays(1), calendar(pick > 0 ? 9 : 8, 29))[1]);
        }
        // Picked two days late: the calendar already says Ramadan, the screen still says Shaaban.
        assertArrayEquals(calendar(8, 30), season(30, 0, 2).hijri(FIRST.plusDays(1), calendar(9, 2)));
    }

    @Test
    public void lastTenNightsBeginAtMaghribOfDayTwenty() {
        RamadanSeason s = season(30, 0, null);
        assertFalse(s.lastTen(FIRST.plusDays(19), false));
        assertTrue(s.lastTen(FIRST.plusDays(19), true));
        assertTrue(s.lastTen(FIRST.plusDays(20), false));
        assertFalse(s.lastTen(FIRST.plusDays(18), true));
        assertTrue("night 30", s.lastTen(FIRST.plusDays(28), true));
        assertFalse("night of Eid", s.lastTen(FIRST.plusDays(29), true));
        assertFalse("night of Eid, 29 days", season(29, 0, null).lastTen(FIRST.plusDays(28), true));
    }

    @Test
    public void twentyNineAndThirtyDaysToEid() {
        for (int length : new int[]{29, 30}) {
            for (int pick : new int[]{-2, 0, 2}) {
                RamadanSeason s = season(length, 0, pick);
                int days = (int) (s.eid.toEpochDay() - s.start.toEpochDay());
                assertTrue(days == 29 || days == 30);
                assertEquals(1, s.daysToEid(s.eid.minusDays(1)));
                assertEquals(days, s.day(s.eid.minusDays(1)));
                assertEquals(0, s.day(s.eid));
                assertArrayEquals(calendar(10, 1), s.hijri(s.eid, calendar(9, 30), s.eid.plusDays(29)));
            }
            assertEquals(FIRST.plusDays(length), season(length, 0, null).eid);
        }
    }

    @Test
    public void everyDayFromRamadanOnFollowsTheOneBefore() {
        for (int length : new int[]{29, 30}) {
            for (int other : new int[]{29, 30}) {
                for (int pick : new int[]{-2, 0, 2}) {
                    RamadanSeason s = season(length, 0, pick);
                    // Calendar month starts: Shawwal, then eight months of "other" and alternating lengths.
                    LocalDate[] starts = new LocalDate[9];
                    starts[0] = FIRST.plusDays(length);
                    for (int i = 1; i < starts.length; i++) {
                        starts[i] = starts[i - 1].plusDays(i % 2 == 1 ? other : 59 - other);
                    }
                    LocalDate[] later = java.util.Arrays.copyOfRange(starts, 1, starts.length);
                    int[] last = null;
                    for (LocalDate d = s.start; d.isBefore(starts[7]); d = d.plusDays(1)) {
                        int[] real = byCalendar(d, length, starts);
                        int[] now = s.hijri(d, real, later);
                        if (last != null) {
                            String at = length + "/" + other + "/" + pick + " " + d;
                            if (now[1] == last[1]) {
                                assertEquals(at, last[2] + 1, now[2]);
                            } else {
                                assertEquals(at, last[1] % 12 + 1, now[1]);
                                assertEquals(at, 1, now[2]);
                                assertTrue(at, last[2] == 29 || last[2] == 30);
                            }
                        }
                        last = now;
                        if (!d.isBefore(starts[5])) assertArrayEquals("settled", real, now);
                    }
                }
            }
        }
    }

    private static int[] byCalendar(LocalDate d, int length, LocalDate[] starts) {
        if (d.isBefore(FIRST)) return calendar(8, 30 - (int) (FIRST.toEpochDay() - d.toEpochDay()) + 1);
        if (d.isBefore(starts[0])) return calendar(9, (int) (d.toEpochDay() - FIRST.toEpochDay()) + 1);
        int i = 0;
        while (i + 1 < starts.length && !d.isBefore(starts[i + 1])) i++;
        int month = 10 + i;
        return new int[]{month > 12 ? YEAR + 1 : YEAR, month > 12 ? month - 12 : month,
                (int) (d.toEpochDay() - starts[i].toEpochDay()) + 1, 1};
    }

    @Test
    public void aPickExpiresWithItsYear() {
        String pick = FIRST.plusDays(1).toString();
        assertEquals(FIRST.plusDays(1), RamadanSeason.ramadanStart(FIRST, YEAR, pick, YEAR));
        LocalDate next = FIRST.plusDays(354);
        assertEquals(next, RamadanSeason.ramadanStart(next, YEAR + 1, pick, YEAR));
        assertEquals(FIRST, RamadanSeason.ramadanStart(FIRST, YEAR, "soon", YEAR));
        assertEquals(YEAR, RamadanSeason.targetYear(calendar(8, 29)));
        assertEquals(YEAR, RamadanSeason.targetYear(calendar(10, 2)));
        assertEquals(YEAR, RamadanSeason.targetYear(calendar(10, 6)));
        assertEquals(YEAR + 1, RamadanSeason.targetYear(calendar(10, 7)));
    }

    @Test
    public void farFromRamadanTheCalendarDateIsUntouched() {
        int[] c = calendar(5, 12);
        assertArrayEquals(c, season(30, 0, 2).hijri(FIRST.minusDays(100), c));
    }
}
