package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * The name lists that moved out of the code into res/values and res/values-ar: both languages must have the
 * full list in the right length, or the Hijri date and the prayer card come out empty or shifted.
 */
public class ResourcesTest {

    private static List<String> array(String folder, String name) throws Exception {
        File f = new File("src/main/res/" + folder + "/strings.xml");
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(f);
        NodeList arrays = doc.getElementsByTagName("string-array");
        List<String> out = new ArrayList<>();
        for (int i = 0; i < arrays.getLength(); i++) {
            Element a = (Element) arrays.item(i);
            if (!name.equals(a.getAttribute("name"))) continue;
            NodeList items = a.getElementsByTagName("item");
            for (int j = 0; j < items.getLength(); j++) out.add(items.item(j).getTextContent().trim());
        }
        return out;
    }

    private static void check(String name, int size) throws Exception {
        for (String folder : new String[]{"values", "values-ar", "values-fr", "values-es"}) {
            List<String> items = array(folder, name);
            assertEquals(folder + "/" + name, size, items.size());
            for (String s : items) assertFalse(folder + "/" + name + " has an empty item", s.isEmpty());
        }
    }

    @Test
    public void prayerNames() throws Exception {
        check("prayer_names", 6);
    }

    /** Launcher settings lists Prayer.METHODS by index: one name per method, in both languages. */
    @Test
    public void prayerMethodNames() throws Exception {
        check("prayer_method_names", Prayer.METHODS.length);
    }

    @Test
    public void hijriMonths() throws Exception {
        check("hijri_months", 12);
    }

    @Test
    public void hijriDays() throws Exception {
        check("hijri_days", 7);
    }

    /** The names of the plain strings in a folder; strings marked translatable="false" are skipped on request. */
    private static Set<String> stringNames(String folder, boolean translatableOnly) throws Exception {
        File f = new File("src/main/res/" + folder + "/strings.xml");
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(f);
        NodeList strings = doc.getElementsByTagName("string");
        Set<String> out = new TreeSet<>();
        for (int i = 0; i < strings.getLength(); i++) {
            Element s = (Element) strings.item(i);
            if (translatableOnly && "false".equals(s.getAttribute("translatable"))) continue;
            out.add(s.getAttribute("name"));
        }
        return out;
    }

    @Test
    public void everyTranslatableStringHasAnArabicVersion() throws Exception {
        Set<String> missing = new TreeSet<>(stringNames("values", true));
        missing.removeAll(stringNames("values-ar", false));
        assertTrue("values-ar is missing: " + missing, missing.isEmpty());
    }

    @Test
    public void regionNames() throws Exception {
        check("region_names", Cities.REGIONS.length);
    }

    /** French and Spanish are complete: every string and array, with the same placeholders. */
    @Test
    public void frenchAndSpanishAreComplete() throws Exception {
        Map<String, String> english = placeholders("values");
        for (String folder : new String[]{"values-fr", "values-es"}) {
            assertEquals(folder, english, placeholders(folder));
        }
    }

    /** Every offered language has all the strings; the two right-to-left ones share their layouts and mirror flags. */
    @Test
    public void everyOfferedLanguageIsComplete() throws Exception {
        for (String code : Language.CODES) {
            if ("en".equals(code)) continue;
            String folder = "values-" + ("id".equals(code) ? "in" : "sr-Latn".equals(code) ? "b+sr+Latn"
                    : code.startsWith("zh-") ? "zh-r" + code.substring(3) : code);
            Set<String> missing = new TreeSet<>(placeholders("values").keySet());
            missing.removeAll(placeholders(folder).keySet());
            assertTrue(folder + " is missing: " + missing, missing.isEmpty());
        }
    }

    @Test
    public void urduMirrorsLikeArabic() throws Exception {
        for (String f : new String[]{"layout%s/activity_main.xml", "layout%s/dream_clock.xml",
                "layout%s/item_input.xml", "values%s/bools.xml"}) {
            assertTrue(f, java.util.Arrays.equals(bytes(String.format(f, "-ar")), bytes(String.format(f, "-ur")))
                    || f.startsWith("values"));
        }
        assertTrue(new String(bytes("values-ur/bools.xml"), "UTF-8").contains("\"rtl_app_grid\">true"));
    }

    private static byte[] bytes(String path) throws Exception {
        return java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("src/main/res", path));
    }

    /** Name of every translatable string, array and plural, with the sorted format arguments it uses. */
    private static Map<String, String> placeholders(String folder) throws Exception {
        File f = new File("src/main/res/" + folder + "/strings.xml");
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(f);
        Map<String, String> out = new TreeMap<>();
        for (String tag : new String[]{"string", "string-array", "plurals"}) {
            NodeList nodes = doc.getElementsByTagName(tag);
            for (int i = 0; i < nodes.getLength(); i++) {
                Element e = (Element) nodes.item(i);
                if ("false".equals(e.getAttribute("translatable"))) continue;
                Matcher m = Pattern.compile("%(\\d\\$)?[sd]").matcher(e.getTextContent());
                Set<String> used = new TreeSet<>();
                while (m.find()) used.add(m.group());
                out.put(e.getAttribute("name"), used.toString());
            }
        }
        return out;
    }

    @Test
    public void missingStringIsCaught() throws Exception {
        assertFalse(stringNames("values-ar", false).contains("no_such_string"));
    }

    @Test
    public void missingArrayIsCaught() throws Exception {
        assertEquals(0, array("values", "no_such_array").size());
    }
}
