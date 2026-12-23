package com.gathin.tvhome;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The city list of the prayer place picker (assets/cities.tsv), and the rule for how long a place picked on the TV
 * stays: until config.json names a different place. Pure Java, unit tested on the JVM.
 */
final class Cities {
    static final String ASSET = "cities.tsv";
    /** Regions in the order the picker lists them (R.array.region_names). */
    static final String[] REGIONS = {"middle_east", "africa", "europe", "asia", "americas", "oceania"};

    static final class City {
        final String region, countryCode, country, countryAr, name, nameAr, zone;
        final double lat, lng;

        private City(String[] f) {
            region = f[0];
            countryCode = f[1];
            country = f[2];
            countryAr = f[3];
            name = f[4];
            nameAr = f[5];
            lat = Double.parseDouble(f[6]);
            lng = Double.parseDouble(f[7]);
            zone = f[8];
        }

        /** What the preferences store. */
        String id() {
            return countryCode + "/" + name;
        }

        /** "City, Country" in Arabic or in English. */
        String label(boolean arabic) {
            return arabic ? nameAr + "\u060C " + countryAr : name + ", " + country;
        }
    }

    private Cities() {
    }

    /** Lines that are empty, comments or malformed are skipped. */
    static List<City> parse(String text) {
        List<City> out = new ArrayList<>();
        for (String line : text.split("\n")) {
            if (line.startsWith("#")) continue;
            String[] f = line.trim().split("\t");
            if (f.length != 9) continue;
            try {
                out.add(new City(f));
            } catch (NumberFormatException ignored) {
                // a bad coordinate drops that city only
            }
        }
        return out;
    }

    static City find(List<City> all, String id) {
        for (City c : all) if (c.id().equals(id)) return c;
        return null;
    }

    /** One region's cities, by country and then city. */
    static List<City> in(List<City> all, String region, boolean arabic) {
        List<City> out = new ArrayList<>();
        for (City c : all) if (c.region.equals(region)) out.add(c);
        java.text.Collator order = java.text.Collator.getInstance(new Locale(arabic ? "ar" : "en"));
        Collections.sort(out, (a, b) -> {
            int n = order.compare(arabic ? a.countryAr : a.country, arabic ? b.countryAr : b.country);
            return n != 0 ? n : order.compare(arabic ? a.nameAr : a.name, arabic ? b.nameAr : b.name);
        });
        return out;
    }

    /** config.json's prayer place as one string, "none" without a usable one. Names do not count. */
    static String configPlace(double lat, double lng) {
        return Interests.validPlace(lat, lng) ? String.format(Locale.ROOT, "%.4f,%.4f", lat, lng) : "none";
    }
}
