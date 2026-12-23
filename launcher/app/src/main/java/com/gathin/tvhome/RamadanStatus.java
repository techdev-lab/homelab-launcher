package com.gathin.tvhome;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Where the year stands on one date, for the Ramadan card and the screensaver: days to Ramadan, the day of the month,
 * or Eid. All from {@link RamadanSeason}, so the two never disagree. Pure Java.
 */
final class RamadanStatus {
    /** Eid is greeted this many days, then the count to next year's Ramadan starts. */
    static final int EID_DAYS = 3;

    enum Kind { COUNTDOWN, DAY, EID }

    final Kind kind;
    /** Days left, the day of Ramadan, or the day of Eid. */
    final int number;
    /** The expected first day of the Ramadan counted to; in the month and at Eid, that month's first day. */
    final LocalDate start;

    private RamadanStatus(Kind kind, int number, LocalDate start) {
        this.kind = kind;
        this.number = number;
        this.start = start;
    }

    /** @param season the running or coming Ramadan, {@code next} the one a Hijri year after it */
    static RamadanStatus of(RamadanSeason season, RamadanSeason next, LocalDate date) {
        int day = season.day(date);
        if (day > 0) return new RamadanStatus(Kind.DAY, day, season.start);
        if (!date.isBefore(season.eid) && date.isBefore(season.eid.plusDays(EID_DAYS))) {
            return new RamadanStatus(Kind.EID, (int) ChronoUnit.DAYS.between(season.eid, date) + 1, season.start);
        }
        RamadanSeason coming = date.isBefore(season.start) ? season : next;
        return new RamadanStatus(Kind.COUNTDOWN, coming.daysToStart(date), coming.start);
    }
}
