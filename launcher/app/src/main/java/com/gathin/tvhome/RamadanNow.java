package com.gathin.tvhome;

import android.icu.util.IslamicCalendar;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** The platform calendar (ICU) behind {@link RamadanSeason}: what every screen asks for today's Ramadan and Hijri date. */
final class RamadanNow {

    private RamadanNow() {
    }

    /** The Ramadan the card and the picker are about: the running one, else the next. */
    static RamadanSeason season(Interests.Settings s) {
        return season(s, RamadanSeason.targetYear(
                Hijri.on(s.today(System.currentTimeMillis()), s.hijriShift)));
    }

    private static RamadanSeason season(Interests.Settings s, int year) {
        return RamadanSeason.of(year, gregorian(year, 9), gregorian(year, 10), s.hijriShift, s.ramadanPick,
                s.ramadanPickYear);
    }

    /** Today's days-to-Ramadan, day of Ramadan or Eid: the card and the screensaver both ask this. */
    static RamadanStatus status(Interests.Settings s, LocalDate date) {
        RamadanSeason season = season(s);
        return RamadanStatus.of(season, season(s, season.year + 1), date);
    }

    /** {year, month, day, weekday} of today by the calendar, the adjustment and the picked Ramadan start. */
    static int[] hijri(Interests.Settings s) {
        LocalDate date = s.today(System.currentTimeMillis());
        int[] today = Hijri.on(date, s.hijriShift);
        // From Shaaban it is this year's Ramadan; before that, last year's, whose count may still be settling.
        int year = today[1] >= 8 ? today[0] : today[0] - 1;
        LocalDate[] later = new LocalDate[8];
        for (int i = 0; i < later.length; i++) {
            int month = 11 + i;
            later[i] = gregorian(month > 12 ? year + 1 : year, month > 12 ? month - 12 : month)
                    .minusDays(s.hijriShift);
        }
        return season(s, year).hijri(date, today, later);
    }

    /** The Gregorian date of the first day of a Hijri month (1-12), by Umm al-Qura. */
    private static LocalDate gregorian(int year, int month) {
        IslamicCalendar c = new IslamicCalendar();
        c.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
        c.clear();
        c.set(IslamicCalendar.EXTENDED_YEAR, year);
        c.set(IslamicCalendar.MONTH, month - 1);
        c.set(IslamicCalendar.DAY_OF_MONTH, 1);
        c.set(IslamicCalendar.HOUR_OF_DAY, 12);
        return Instant.ofEpochMilli(c.getTimeInMillis()).atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
