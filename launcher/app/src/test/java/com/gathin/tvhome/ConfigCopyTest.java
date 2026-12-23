package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ConfigCopyTest {
    @Rule
    public final TemporaryFolder dir = new TemporaryFolder();

    private static void put(File f, String text) throws IOException {
        Files.write(f.toPath(), text.getBytes(StandardCharsets.UTF_8));
    }

    private static ConfigCopy.Result choose(File live, File kept) {
        return ConfigCopy.choose(live, kept, t -> t.startsWith("{") && t.endsWith("}"));
    }

    @Test
    public void brokenOrOversizedUsesTheLastGoodOneAndDeletingDropsIt() throws IOException {
        File live = dir.newFile("config.json"), kept = new File(dir.getRoot(), "kept.json");
        put(live, "{broken");
        assertNull("nothing kept yet", choose(live, kept).text);
        put(live, "{a}");
        assertTrue(choose(live, kept).fromFile);
        put(live, "{half");
        assertEquals("{a}", choose(live, kept).text);
        assertFalse(choose(live, kept).fromFile);
        put(live, "{" + new String(new char[ConfigRules.MAX_BYTES]).replace('\0', ' ') + "}");
        assertEquals("{a}", choose(live, kept).text);
        assertEquals("storage unavailable", "{a}", choose(null, kept).text);
        assertTrue(live.delete());
        assertNull(choose(live, kept).text);
        assertFalse(kept.exists());
    }
}
