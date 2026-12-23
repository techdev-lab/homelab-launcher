package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import java.time.LocalDate;

import org.junit.Test;

public class RamadanStatusTest {
    private static final RamadanSeason THIS = RamadanSeason.of(1448, LocalDate.of(2027, 2, 8),
            LocalDate.of(2027, 3, 10), 0, null, 0);
    private static final RamadanSeason NEXT = RamadanSeason.of(1449, LocalDate.of(2028, 1, 28),
            LocalDate.of(2028, 2, 26), 0, null, 0);

    private static void is(RamadanStatus.Kind kind, int number, LocalDate date) {
        RamadanStatus s = RamadanStatus.of(THIS, NEXT, date);
        assertEquals(date.toString(), kind, s.kind);
        assertEquals(date.toString(), number, s.number);
    }

    @Test
    public void countsDaysFarOutsideTheSixtyDayWindowToo() {
        is(RamadanStatus.Kind.COUNTDOWN, 200, LocalDate.of(2027, 2, 8).minusDays(200));
        is(RamadanStatus.Kind.COUNTDOWN, 48, LocalDate.of(2026, 12, 22));
    }

    @Test
    public void theDayBoundaries() {
        is(RamadanStatus.Kind.COUNTDOWN, 1, LocalDate.of(2027, 2, 7));
        is(RamadanStatus.Kind.DAY, 1, LocalDate.of(2027, 2, 8));
        is(RamadanStatus.Kind.DAY, 30, LocalDate.of(2027, 3, 9));
        is(RamadanStatus.Kind.EID, 1, LocalDate.of(2027, 3, 10));
        is(RamadanStatus.Kind.EID, 3, LocalDate.of(2027, 3, 12));
    }

    @Test
    public void afterEidItCountsToNextYearAcrossTheNewYear() {
        is(RamadanStatus.Kind.COUNTDOWN, 321, LocalDate.of(2027, 3, 13));
        is(RamadanStatus.Kind.COUNTDOWN, 28, LocalDate.of(2027, 12, 31));
        is(RamadanStatus.Kind.COUNTDOWN, 27, LocalDate.of(2028, 1, 1));
        assertEquals(NEXT.start, RamadanStatus.of(THIS, NEXT, LocalDate.of(2027, 3, 13)).start);
    }

    /** Eid is greeted three days whatever was picked, with the season chosen as on the TV, through targetYear. */
    @Test
    public void everyPickKeepsThreeDaysOfEid() {
        LocalDate first = LocalDate.of(2027, 2, 8);
        for (int length : new int[]{29, 30}) {
            LocalDate shawwal = first.plusDays(length);
            for (int pick : new int[]{-2, 0, 2}) {
                RamadanSeason mine = RamadanSeason.of(1448, first, shawwal, 0, first.plusDays(pick).toString(), 1448);
                int greeted = 0;
                for (LocalDate d = first.plusDays(20); d.isBefore(first.plusDays(50)); d = d.plusDays(1)) {
                    int[] hijri = d.isBefore(shawwal) ? new int[]{1448, 9, 20, 1}
                            : new int[]{1448, 10, (int) java.time.temporal.ChronoUnit.DAYS.between(shawwal, d) + 1, 1};
                    boolean still = RamadanSeason.targetYear(hijri) == 1448;
                    RamadanStatus s = RamadanStatus.of(still ? mine : NEXT, NEXT, d);
                    if (s.kind == RamadanStatus.Kind.EID) assertEquals(++greeted, s.number);
                }
                assertEquals("length " + length + ", pick " + pick, RamadanStatus.EID_DAYS, greeted);
            }
        }
    }
}
