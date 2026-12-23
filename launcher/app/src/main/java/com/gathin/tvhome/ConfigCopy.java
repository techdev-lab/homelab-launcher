package com.gathin.tvhome;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Predicate;

/**
 * Which text of config.json is in force. The last one that parsed is kept in app-private storage and stands in while
 * the pushed file is there but broken or oversized. Deleting the file drops the copy too. Pure Java, unit tested.
 */
final class ConfigCopy {

    static final class Result {
        /** JSON that parses, or null for none. */
        final String text;
        /** True when it is the pushed file's own text, not the kept copy. */
        final boolean fromFile;

        private Result(String text, boolean fromFile) {
            this.text = text;
            this.fromFile = fromFile;
        }
    }

    private static final Result NOTHING = new Result(null, false);

    private ConfigCopy() {
    }

    /** {@code live} is null when external storage is unavailable: that is not a deletion, and the copy stands in. */
    static synchronized Result choose(File live, File kept, Predicate<String> parses) {
        if (live != null) {
            if (!live.exists()) {
                kept.delete();
                return NOTHING;
            }
            String text = read(live);
            if (text != null && parses.test(text)) {
                if (!text.equals(read(kept))) write(kept, text);
                return new Result(text, true);
            }
        }
        String old = read(kept);
        return old != null && parses.test(old) ? new Result(old, false) : NOTHING;
    }

    /** The file's text without a BOM, or null when it is missing, over the size limit or unreadable. */
    private static String read(File file) {
        if (!file.isFile()) return null;
        try (InputStream in = new FileInputStream(file)) {
            // Bounded by what is actually read, not by file.length(): another app may be writing the file right now.
            byte[] buf = new byte[ConfigRules.MAX_BYTES + 1];
            int n = 0, r;
            while (n < buf.length && (r = in.read(buf, n, buf.length - n)) > 0) n += r;
            if (n > ConfigRules.MAX_BYTES) return null;
            String text = new String(buf, 0, n, StandardCharsets.UTF_8);
            // Windows editors add a BOM.
            return text.startsWith("\uFEFF") ? text.substring(1) : text;
        } catch (IOException e) {
            return null;
        }
    }

    private static void write(File file, String text) {
        File tmp = new File(file.getPath() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            tmp.delete();
            return;
        }
        if (!tmp.renameTo(file)) {
            file.delete();
            if (!tmp.renameTo(file)) tmp.delete();
        }
    }
}
