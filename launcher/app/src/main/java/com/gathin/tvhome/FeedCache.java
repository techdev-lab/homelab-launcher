package com.gathin.tvhome;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.CRC32;

/**
 * The last good weather and football results on disk, so they survive the process being killed. Each of the three
 * parts carries the wall-clock time it was fetched and a key of what it was fetched for. A part is restored only
 * when its key still matches and {@link FeedKeep} still accepts its age; a match that was live is never restored.
 * Pure Java, unit tested.
 */
final class FeedCache {
    private static final int MAGIC = 0x46454544;   // "FEED"
    private static final int VERSION = 1;
    private static final int MAX_BYTES = 512 * 1024;
    private static final int MAX_MATCHES = 2000;

    /** One stored copy; a part with no data is null or empty. */
    static final class Snapshot {
        String weatherKey = "", matchesKey = "", clubsKey = "";
        long weatherAtMs, matchesAtMs, clubsAtMs;
        Interests.Weather weather;
        List<Interests.Match> matches = Collections.emptyList();
        List<Interests.Match> clubs = Collections.emptyList();
    }

    private FeedCache() {
    }

    static String weatherKey(Interests.Settings s, boolean arabic) {
        return arabic + "|" + s.prayerLat + "|" + s.prayerLng;
    }

    static String matchesKey(Interests.Settings s, boolean arabic) {
        return arabic + "|" + s.leaguesToFetch() + "|" + s.sportsTeams;
    }

    static String clubsKey(Interests.Settings s, boolean arabic) {
        return arabic + "|" + s.favoriteTeams;
    }

    static byte[] encode(Snapshot s) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeInt(MAGIC);
        out.writeInt(VERSION);
        out.writeBoolean(s.weather != null);
        if (s.weather != null) {
            out.writeUTF(s.weatherKey);
            out.writeLong(s.weatherAtMs);
            out.writeDouble(s.weather.tempC);
            out.writeInt(s.weather.code);
        }
        write(out, s.matchesKey, s.matchesAtMs, s.matches);
        write(out, s.clubsKey, s.clubsAtMs, s.clubs);
        CRC32 crc = new CRC32();
        crc.update(bytes.toByteArray());
        out.writeLong(crc.getValue());
        return bytes.toByteArray();
    }

    private static void write(DataOutputStream out, String key, long atMs, List<Interests.Match> list)
            throws IOException {
        int n = Math.min(list.size(), MAX_MATCHES);
        out.writeInt(n);
        if (n == 0) return;
        out.writeUTF(key);
        out.writeLong(atMs);
        for (Interests.Match m : list.subList(0, n)) {
            for (String f : new String[]{m.league, m.code, m.homeId, m.awayId, m.home, m.away, m.homeScore,
                    m.awayScore, m.state, m.clock}) {
                out.writeUTF(f);
            }
            out.writeLong(m.startMillis);
        }
    }

    /**
     * The parts of {@code data} that may still be shown. A null key means that card is off. Anything unreadable
     * gives an empty snapshot.
     */
    static Snapshot decode(byte[] data, String weatherKey, String matchesKey, String clubsKey, long nowMs) {
        Snapshot s = new Snapshot();
        if (data == null || data.length < 16 || data.length > MAX_BYTES) return s;
        CRC32 crc = new CRC32();
        crc.update(data, 0, data.length - 8);
        try {
            if (new DataInputStream(new ByteArrayInputStream(data, data.length - 8, 8)).readLong() != crc.getValue()) {
                return s;
            }
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(data, 0, data.length - 8));
            if (in.readInt() != MAGIC || in.readInt() != VERSION) return s;
            if (in.readBoolean()) {
                String key = in.readUTF();
                long at = in.readLong();
                Interests.Weather w = new Interests.Weather(in.readDouble(), in.readInt());
                if (usable(weatherKey, key, at, nowMs)) {
                    s.weather = w;
                    s.weatherKey = key;
                    s.weatherAtMs = at;
                }
            }
            Snapshot part = new Snapshot();
            List<Interests.Match> m = read(in, part, matchesKey, nowMs);
            if (!m.isEmpty()) {
                s.matches = m;
                s.matchesKey = matchesKey;
                s.matchesAtMs = part.matchesAtMs;
            }
            part = new Snapshot();
            List<Interests.Match> c = read(in, part, clubsKey, nowMs);
            if (!c.isEmpty()) {
                s.clubs = c;
                s.clubsKey = clubsKey;
                s.clubsAtMs = part.matchesAtMs;
            }
            return s;
        } catch (IOException e) {
            return new Snapshot();
        }
    }

    /** One match list; its fetch time goes into {@code at.matchesAtMs}. Live matches are left out. */
    private static List<Interests.Match> read(DataInputStream in, Snapshot at, String wantedKey, long nowMs)
            throws IOException {
        int n = in.readInt();
        if (n < 0 || n > MAX_MATCHES) throw new IOException("bad count");
        List<Interests.Match> out = new ArrayList<>();
        if (n == 0) return out;
        String key = in.readUTF();
        at.matchesAtMs = in.readLong();
        boolean ok = usable(wantedKey, key, at.matchesAtMs, nowMs);
        for (int i = 0; i < n; i++) {
            String[] f = new String[10];
            for (int j = 0; j < f.length; j++) f[j] = in.readUTF();
            long start = in.readLong();
            // A stored score and minute are old by now: showing them as live would be wrong.
            if (ok && !Interests.Match.LIVE.equals(f[8]) && !ContentFilter.blockedLeague(f[1])
                    && !ContentFilter.blocked(f[0], f[4], f[5])) {
                out.add(new Interests.Match(f[0], f[1], f[2], f[3], f[4], f[5], f[6], f[7], f[8], f[9], start));
            }
        }
        return out;
    }

    private static boolean usable(String wantedKey, String key, long atMs, long nowMs) {
        return wantedKey != null && wantedKey.equals(key) && FeedKeep.keepPrevious(true, true, true, atMs, nowMs);
    }

    /** The file's bytes, or null when it is missing, too large or unreadable. */
    static byte[] load(File file) {
        try {
            return file.isFile() && file.length() <= MAX_BYTES ? Files.readAllBytes(file.toPath()) : null;
        } catch (IOException e) {
            return null;
        }
    }

    /** Replaces the file (write beside it, then rename); an empty snapshot deletes it. */
    static synchronized void save(File file, Snapshot s) {
        File tmp = new File(file.getPath() + ".tmp");
        if (s.weather == null && s.matches.isEmpty() && s.clubs.isEmpty()) {
            file.delete();
            tmp.delete();
            return;
        }
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(encode(s));
        } catch (IOException e) {
            // No copy is better than an outdated one.
            file.delete();
            tmp.delete();
            return;
        }
        if (!tmp.renameTo(file)) {
            file.delete();
            if (!tmp.renameTo(file)) tmp.delete();
        }
    }
}
