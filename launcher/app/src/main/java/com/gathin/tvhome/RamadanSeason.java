package com.gathin.tvhome;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * One Ramadan, from the single start date every screen agrees on (docs/RAMADAN_PRAYER.md): the date picked on the
 * TV for that Hijri year, else the computed one (Umm al-Qura, moved by the Hijri adjustment). Day numbers, the last
 * ten nights, the Eid countdown and the Hijri date shown around the month all come from here. Pure Java.
 */
final class RamadanSeason {
    /** The countdown to Ramadan shows only this many days ahead. */
    static final int COUNTDOWN_DAYS = 60;
    /** How far the picker goes either side of the computed start. */
    static final int PICK_RANGE = 2;
    /** A stored date further than this from the computed one is taken for damage and ignored. */
    private static final int MAX_DRIFT = 6;

    final int year;
    final LocalDate computedStart, computedEid, start, eid;

    private RamadanSeason(int year, LocalDate computedStart, LocalDate computedEid, LocalDate start) {
        this.year = year;
        this.computedStart = computedStart;
        this.computedEid = computedEid;
        this.start = start;
        // Eid is expected on the calendar's date, kept to a month of 29 or 30 days from the start in force.
        LocalDate first = start.plusDays(29), last = start.plusDays(30);
        this.eid = computedEid.isBefore(first) ? first : computedEid.isAfter(last) ? last : computedEid;
    }

    /** The Hijri year whose Ramadan is running or comes next, from the adjusted Hijri date {year, month, day}. */
    static int targetYear(int[] ymd) {
        // The first days of Shawwal still belong to the month just ending: a later picked start runs into them, and
        // its Eid is greeted for RamadanStatus.EID_DAYS after that.
        boolean stillThisYear = ymd[1] < 10 || (ymd[1] == 10 && ymd[2] <= PICK_RANGE + 1 + RamadanStatus.EID_DAYS);
        return stillThisYear ? ymd[0] : ymd[0] + 1;
    }

    /** The one source of the first day of Ramadan. A pick counts only for the Hijri year it was made for. */
    static LocalDate ramadanStart(LocalDate computed, int year, String picked, int pickedYear) {
        if (picked == null || pickedYear != year) return computed;
        try {
            LocalDate d = LocalDate.parse(picked);
            return Math.abs(ChronoUnit.DAYS.between(computed, d)) <= MAX_DRIFT ? d : computed;
        } catch (DateTimeParseException e) {
            return computed;
        }
    }

    /**
     * @param calendarStart 1 Ramadan and {@code calendarEid} 1 Shawwal of {@code year} by the calendar, unadjusted
     * @param shift         the Hijri adjustment: a positive one brings every Hijri date that many days earlier
     */
    static RamadanSeason of(int year, LocalDate calendarStart, LocalDate calendarEid, int shift, String picked,
                            int pickedYear) {
        LocalDate computed = calendarStart.minusDays(shift);
        return new RamadanSeason(year, computed, calendarEid.minusDays(shift),
                ramadanStart(computed, year, picked, pickedYear));
    }

    /** The day of Ramadan, 1 to 30, or 0 outside it. */
    int day(LocalDate date) {
        if (date.isBefore(start) || !date.isBefore(eid)) return 0;
        return (int) ChronoUnit.DAYS.between(start, date) + 1;
    }

    enum Line { NONE, DAYS_LEFT, GREETING, DAY }

    /** What a one-line reminder says on {@code date}: the last {@link #COUNTDOWN_DAYS} days, day 1, or the day. */
    Line line(LocalDate date) {
        int day = day(date);
        if (day == 1) return Line.GREETING;
        if (day > 1) return Line.DAY;
        int left = daysToStart(date);
        return left >= 1 && left <= COUNTDOWN_DAYS ? Line.DAYS_LEFT : Line.NONE;
    }

    int daysToStart(LocalDate date) {
        return (int) ChronoUnit.DAYS.between(date, start);
    }

    int daysToEid(LocalDate date) {
        return (int) ChronoUnit.DAYS.between(date, eid);
    }

    /** Nights begin at Maghrib, so the 21st night is the evening of day 20. The night of Eid is not one of them. */
    boolean lastTen(LocalDate date, boolean afterMaghrib) {
        int d = day(date);
        if (d == 0) return false;
        if (afterMaghrib && daysToEid(date) == 1) return false;
        return d >= 21 || (d == 20 && afterMaghrib);
    }

    /**
     * The Hijri date to show for {@code date}: {@code calendar} ({year, month, day, weekday}, already adjusted),
     * except around Ramadan, where month and day follow {@link #start} and {@link #eid}. After Eid the count goes on
     * from {@link #eid}, each month 29 or 30 days, until a month starts on the calendar's own day, so no day is
     * repeated or skipped.
     *
     * @param later the calendar's (adjusted) first days of the months after Shawwal, in order
     */
    int[] hijri(LocalDate date, int[] calendar, LocalDate... later) {
        LocalDate from = start.isBefore(computedStart) ? start : computedStart;
        if (date.isBefore(from)) return calendar;
        if (date.isBefore(start)) {
            // Shaaban has at most 30 days: a start two days late after a 29-day Shaaban shows 30 twice.
            int left = daysToStart(date);
            int shaaban = (int) Math.min(30, 30 - left + Math.max(0, ChronoUnit.DAYS.between(computedStart, start)));
            return new int[]{year, 8, shaaban, calendar[3]};
        }
        int d = day(date);
        if (d > 0) return new int[]{year, 9, d, calendar[3]};
        LocalDate first = eid;
        int y = year, month = 10;
        for (LocalDate next : later) {
            LocalDate min = first.plusDays(29), max = first.plusDays(30);
            LocalDate shown = next.isBefore(min) ? min : next.isAfter(max) ? max : next;
            if (date.isBefore(shown)) {
                return new int[]{y, month, (int) ChronoUnit.DAYS.between(first, date) + 1, calendar[3]};
            }
            if (shown.equals(next)) return calendar;
            first = shown;
            if (++month > 12) {
                month = 1;
                y++;
            }
        }
        return calendar;
    }
}
