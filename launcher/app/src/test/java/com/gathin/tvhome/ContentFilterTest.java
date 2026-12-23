package com.gathin.tvhome;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.Test;

public class ContentFilterTest {
    @Test
    public void mentionsAreBlockedInEveryShippedLanguage() {
        for (String s : new String[]{"Israel wins", "ISRAELI minister", "Israël et ses voisins", "israelí", "Izraelski",
                "İsrail'in açıklaması", "Израиль заявил", "израильских", "\u0625\u0633\u0631\u0627\u0626\u064a\u0644", "\u0627\u0633\u0631\u0627\u0626\u064a\u0644", "\u0627\u0644\u0625\u0633\u0631\u0627\u0626\u064a\u0644\u064a", "\u0648\u0625\u0633\u0631\u0627\u0626\u064a\u0644",
                "\u0628\u0625\u0633\u0631\u0627\u0626\u064a\u0644", "\u0644\u0644\u0625\u0633\u0631\u0627\u0626\u064a\u0644\u064a\u064a\u0646", "\u0625\u0650\u0633\u0652\u0631\u064e\u0627\u0626\u0650\u064a\u0644", "\u0627\u0633\u0631\u0627\u0626\u06cc\u0644", "\u062a\u0644 \u0623\u0628\u064a\u0628", "\u0628\u062a\u0644 \u0627\u0628\u064a\u0628", "\u062a\u0644 \u0627\u0628\u06cc\u0628", "ישראל", "בישראל",
                "תל אביב", "以色列总理", "特拉維夫", "ข่าวอิสราเอลวันนี้", "Tel Aviv", "Tel-Aviv", "Тель-Авиве",
                "Maccabi Haifa", "Hapoel Be'er Sheva", "Beitar Jerusalem", "Maccabi Tel Aviv", "\u0645\u0643\u0627\u0628\u064a \u062d\u064a\u0641\u0627",
                "\u0647\u0628\u0648\u0639\u064a\u0644 \u0627\u0644\u0642\u062f\u0633"}) {
            assertTrue(s, ContentFilter.blocked(s));
        }
    }

    @Test
    public void otherTextPasses() {
        for (String s : new String[]{"", "Al Hilal", "Jerusalem", "\u0627\u0644\u0642\u062f\u0633", "Gaza", "Haifa Wehbe concert", "Maccabi Sydney",
                "Disraeli biography", "Misrail", "Hotel Avivo", "Motel Aviva", "Eilatan", "\u0625\u0633\u0631\u0627\u0621", "\u0625\u0633\u0631\u0627\u0641\u064a\u0644", "\u0641\u062a\u0644 \u0623\u0628\u064a\u0647"}) {
            assertFalse(s, ContentFilter.blocked(s));
        }
        assertFalse(ContentFilter.blocked((String) null));
    }

    @Test
    public void foldingHostsAndFiles() {
        assertFalse(ContentFilter.blocked("\u0641\u0627\u064a\u0644\u0627\u062a"));
        assertFalse(ContentFilter.blocked("\u062d\u0630\u0641 \u0641\u0627\u064a\u0644\u0627\u062a \u0627\u0644\u062c\u0647\u0627\u0632"));
        for (String s : new String[]{"\u0625\u064a\u0644\u0627\u062a", "\u0648\u0625\u064a\u0644\u0627\u062a", "\u0628\u0625\u064a\u0644\u0627\u062a", "Ізраїль", "Ізраїльський", "Isr\u00adael",
                "Is\u2060rael", "\uff29\uff53\uff52\uff41\uff45\uff4c"}) {
            assertTrue(s, ContentFilter.blocked(s));
        }
        assertTrue(ContentFilter.blockedHost("timesofisrael.com"));
        assertTrue(ContentFilter.blockedHost("israelhayom.com"));
        assertFalse(ContentFilter.blockedHost("aljazeera.net"));
        assertFalse(ContentFilter.blockedHost(""));
    }

    @Test
    public void hijriAndRamadanUseThePlacesDate() throws IOException {
        String src = new String(Files.readAllBytes(new File("src/main/java/com/gathin/tvhome/RamadanNow.java").toPath()),
                StandardCharsets.UTF_8);
        assertFalse(src.contains("LocalDate.now()") || src.contains("Hijri.today("));
    }

    @Test
    public void leagueCodesAreRefused() {
        assertTrue(ContentFilter.blockedLeague("isr.1"));
        assertFalse(Interests.validLeague("isr.1"));
        assertTrue(Interests.validLeague("ksa.1"));
    }

    @Test
    public void shippedResourcesAndAssetsCarryNoMention() throws IOException {
        List<Path> files = new ArrayList<>();
        for (String root : new String[]{"src/main/assets", "src/main/res", "src/online/res"}) {
            if (!new File(root).isDirectory()) continue;
            try (Stream<Path> walk = Files.walk(new File(root).toPath())) {
                files.addAll(walk.filter(p -> p.toString().matches(".*\\.(xml|tsv|json|txt)"))
                        .collect(Collectors.toList()));
            }
        }
        assertTrue(files.stream().anyMatch(p -> p.endsWith("cities.tsv")));
        assertTrue(files.stream().filter(p -> p.endsWith("strings.xml")).count() >= 16);
        for (Path p : files) {
            int line = 0;
            for (String s : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                line++;
                assertFalse(p + ":" + line, ContentFilter.blocked(s) || s.contains("isr."));
            }
        }
    }
}
