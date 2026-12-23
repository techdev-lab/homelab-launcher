package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;

public class FeedCacheTest {
    private static final long NOW = 10_000_000L;
    private static final long AT = NOW - 60_000L;

    @Rule
    public final TemporaryFolder tmp = new TemporaryFolder();

    private static Interests.Match match(String state) {
        return new Interests.Match("League", "ksa.1", "1", "2", "Home", "Away", "1", "0", state, "", NOW);
    }

    private static FeedCache.Snapshot snapshot() {
        FeedCache.Snapshot s = new FeedCache.Snapshot();
        s.weather = new Interests.Weather(31.4, 2);
        s.weatherKey = "w";
        s.matchesKey = "m";
        s.clubsKey = "c";
        s.weatherAtMs = s.matchesAtMs = s.clubsAtMs = AT;
        s.matches = Arrays.asList(match(Interests.Match.PRE), match(Interests.Match.LIVE));
        s.clubs = Arrays.asList(match(Interests.Match.POST));
        return s;
    }

    private static FeedCache.Snapshot decode(byte[] data, long now) {
        return FeedCache.decode(data, "w", "m", "c", now);
    }

    private static void assertEmpty(FeedCache.Snapshot s) {
        assertNull(s.weather);
        assertTrue(s.matches.isEmpty());
        assertTrue(s.clubs.isEmpty());
    }

    @Test
    public void recentDataComesBackWithItsFetchTime() throws IOException {
        FeedCache.Snapshot s = decode(FeedCache.encode(snapshot()), NOW);
        assertEquals(31.4, s.weather.tempC, 0);
        assertEquals(AT, s.weatherAtMs);
        assertEquals(AT, s.matchesAtMs);
        assertEquals(AT, s.clubsAtMs);
        assertEquals("Home", s.clubs.get(0).home);
    }

    @Test
    public void aMatchThatWasLiveIsNotRestored() throws IOException {
        FeedCache.Snapshot s = decode(FeedCache.encode(snapshot()), NOW);
        assertEquals(1, s.matches.size());
        assertEquals(Interests.Match.PRE, s.matches.get(0).state);
    }

    @Test
    public void staleDataIsDropped() throws IOException {
        assertEmpty(decode(FeedCache.encode(snapshot()), AT + FeedKeep.STALE_MS));
    }

    @Test
    public void aFetchTimeInTheFutureIsNotTrusted() throws IOException {
        assertEmpty(decode(FeedCache.encode(snapshot()), AT - 1));
    }

    @Test
    public void eachPartIsDroppedWhenItsKeyDiffersOrItsCardIsOff() throws IOException {
        byte[] data = FeedCache.encode(snapshot());
        assertEmpty(FeedCache.decode(data, "x", "x", "x", NOW));
        assertEmpty(FeedCache.decode(data, null, null, null, NOW));
        FeedCache.Snapshot s = FeedCache.decode(data, null, "m", null, NOW);
        assertNull(s.weather);
        assertFalse(s.matches.isEmpty());
        assertTrue(s.clubs.isEmpty());
    }

    @Test
    public void theKeyFollowsPlaceLeaguesAndLanguage() {
        Interests.Settings a = Interests.Settings.NONE;
        assertFalse(FeedCache.weatherKey(a, true).equals(FeedCache.weatherKey(a, false)));
        assertFalse(FeedCache.matchesKey(a, true).equals(FeedCache.matchesKey(a, false)));
        assertFalse(FeedCache.clubsKey(a, true).equals(FeedCache.clubsKey(a, false)));
    }

    @Test
    public void aCorruptFileGivesNothing() throws IOException {
        File f = tmp.newFile("feeds.bin");
        byte[] data = FeedCache.encode(snapshot());
        data[data.length / 2] ^= 1;
        Files.write(f.toPath(), data);
        assertEmpty(decode(FeedCache.load(f), NOW));
        Files.write(f.toPath(), Arrays.copyOf(data, 20));
        assertEmpty(decode(FeedCache.load(f), NOW));
        assertEmpty(decode(null, NOW));
    }

    @Test
    public void savingNothingRemovesTheFile() throws IOException {
        File f = new File(tmp.getRoot(), "feeds.bin");
        FeedCache.save(f, snapshot());
        FeedCache.save(f, snapshot());
        assertNotNull(decode(FeedCache.load(f), NOW).weather);
        FeedCache.save(f, new FeedCache.Snapshot());
        assertFalse(f.exists());
    }
}
