package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

public class CitiesTest {

    private static List<Cities.City> all() throws Exception {
        return Cities.parse(new String(Files.readAllBytes(new File("src/main/assets/" + Cities.ASSET).toPath()),
                StandardCharsets.UTF_8));
    }

    @Test
    public void everyLineIsAValidUniqueCity() throws Exception {
        List<String> lines = Files.readAllLines(new File("src/main/assets/" + Cities.ASSET).toPath());
        long wanted = lines.stream().filter(l -> !l.startsWith("#") && !l.isEmpty()).count();
        List<Cities.City> cities = all();
        assertEquals(wanted, cities.size());
        assertTrue(cities.size() >= 150);
        Set<String> ids = new HashSet<>(), places = new HashSet<>();
        for (Cities.City c : cities) {
            assertTrue(c.id(), ids.add(c.id()));
            assertTrue(c.id(), places.add(c.lat + "," + c.lng));
            assertTrue(c.id(), Interests.validPlace(c.lat, c.lng));
            assertTrue(c.id(), Arrays.asList(Cities.REGIONS).contains(c.region));
            ZoneId.of(c.zone);
            assertTrue(c.id(), !c.name.isEmpty() && !c.nameAr.isEmpty() && !c.countryAr.isEmpty());
        }
    }

    /** A wrong sign or swapped coordinates would move noon far from midday in the city's own zone. */
    @Test
    public void noonAndTheOrderOfTheTimesAreSaneInEveryCity() throws Exception {
        for (Cities.City c : all()) {
            ZonedDateTime day = ZonedDateTime.of(2026, 10, 28, 12, 0, 0, 0, ZoneId.of(c.zone));
            double tz = day.getOffset().getTotalSeconds() / 3600.0;
            double[] t = Prayer.times(2026, 10, 28, c.lat, c.lng, tz, false, Prayer.method("mwl"), 1, null);
            assertTrue(c.id() + " noon " + t[Prayer.DHUHR], t[Prayer.DHUHR] > 10.5 && t[Prayer.DHUHR] < 14.5);
            for (int i = 1; i < 6; i++) assertTrue(c.id(), t[i] > t[i - 1]);
        }
    }

    @Test
    public void findsByIdAndSortsARegion() throws Exception {
        assertNotNull(Cities.find(all(), "SA/Makkah"));
        List<Cities.City> oceania = Cities.in(all(), "oceania", false);
        assertEquals("AU", oceania.get(0).countryCode);
    }

    @Test
    public void thePickLastsUntilTheConfigPlaceChanges() {
        assertEquals("none", Cities.configPlace(Double.NaN, Double.NaN));
        assertEquals("none", Cities.configPlace(0, 0));
        assertEquals(Cities.configPlace(24.7136, 46.6753), Cities.configPlace(24.71360001, 46.6753));
        assertNotEquals(Cities.configPlace(24.7136, 46.6753), Cities.configPlace(30.0444, 31.2357));
    }
}
