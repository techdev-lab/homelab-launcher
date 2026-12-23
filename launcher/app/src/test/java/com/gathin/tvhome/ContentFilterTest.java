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
                "İsrail'in açıklaması", "Израиль заявил", "израильских", "إسرائيل", "اسرائيل", "الإسرائيلي", "وإسرائيل",
                "بإسرائيل", "للإسرائيليين", "إِسْرَائِيل", "اسرائیل", "تل أبيب", "بتل ابيب", "تل ابیب", "ישראל", "בישראל",
                "תל אביב", "以色列总理", "特拉維夫", "ข่าวอิสราเอลวันนี้", "Tel Aviv", "Tel-Aviv", "Тель-Авиве",
                "Maccabi Haifa", "Hapoel Be'er Sheva", "Beitar Jerusalem", "Maccabi Tel Aviv", "مكابي حيفا",
                "هبوعيل القدس"}) {
            assertTrue(s, ContentFilter.blocked(s));
        }
    }

    @Test
    public void otherTextPasses() {
        for (String s : new String[]{"", "Al Hilal", "Jerusalem", "القدس", "Gaza", "Haifa Wehbe concert", "Maccabi Sydney",
                "Disraeli biography", "Misrail", "Hotel Avivo", "Motel Aviva", "Eilatan", "إسراء", "إسرافيل", "فتل أبيه"}) {
            assertFalse(s, ContentFilter.blocked(s));
        }
        assertFalse(ContentFilter.blocked((String) null));
    }

    @Test
    public void foldingHostsAndFiles() {
        assertFalse(ContentFilter.blocked("فايلات"));
        assertFalse(ContentFilter.blocked("حذف فايلات الجهاز"));
        for (String s : new String[]{"إيلات", "وإيلات", "بإيلات", "Ізраїль", "Ізраїльський", "Isr\u00adael",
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
