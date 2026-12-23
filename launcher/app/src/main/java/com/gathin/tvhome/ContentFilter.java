package com.gathin.tvhome;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The owner's product rule for online content: headlines, fixtures and leagues naming the excluded country, its
 * cities or its clubs are never shown or cached. Text is folded (accents, Arabic hamza and harakat removed) and the
 * terms are folded the same way, so one spelling covers its variants. Pure Java, unit tested.
 */
final class ContentFilter {
    /** Club prefixes that also exist elsewhere count only when one of that country's cities follows. */
    private static final String CITY = "(?:tel[\\s-]?aviv|haifa|netanya|petah[\\s-]?tikva|jerusalem|ashdod|"
            + "be'?er[\\s-]?sheva|herzliya|ramat[\\s-]?gan|rishon|sakhnin|reineh|kiryat[\\s-]?shmona)";

    /** Latin, Cyrillic, Hebrew: must start a word. */
    private static final Pattern WORDS = Pattern.compile("(?<![\\p{L}\\p{N}])(?:" + strip(
            "(?:israel|izrael|israil|израил|израел|ізраїл)\\p{L}*"
            + "|(?:tel[\\s-]?a[vw]i[vw]\\p{L}*|тель[\\s-]?авив\\p{L}*)"
            + "|(?:eilat|netanya|herzliya|ashdod|ashkelon|beersheba|be'er[\\s-]sheva|petah[\\s-]tikva|rishon[\\s-]le[\\s-]?zion"
            + "|ramat[\\s-]gan)(?![\\p{L}])"
            + "|(?:hapoel|beitar)(?![\\p{L}])")
            + "|(?:maccabi|bnei|ironi)[\\s-]+" + CITY + "(?![\\p{L}])"
            + "|" + strip("[והבלמשכ]{0,3}(?:ישראל\\p{L}*|תל[\\s-]אביב)|ביתר ירושלים|מכבי חיפה|הפועל באר שבע") + ")");

    /** Arabic and Urdu: the same, after the joined particles (and, with, to, the). */
    private static final Pattern ARABIC = Pattern.compile("(?<![\\p{L}\\p{N}])[" + strip("\u0648\u0641\u0628\u0643\u0644") + "]{0,3}(?:"
            + strip("\u0627\u0644") + ")?(?:" + strip("\u0625\u0633\u0631\u0627\u0626\u064a\u0644\\p{L}*|(?:\u062a\u0644[\\s-]?\u0623\u0628\u064a\u0628|\u0647\u0628\u0648\u0639\u064a\u0644|\u0647\u0627\u0628\u0648\u0639\u064a\u0644|\u0647\u0627\u0628\u0648\u064a\u0644|\u0628\u064a\u062a\u0627\u0631 \u0627\u0644\u0642\u062f\u0633"
            + "|(?:\u0645\u0643\u0627\u0628\u064a|\u0645\u0627\u0643\u0627\u0628\u064a) (?:\u062a\u0644 \u0623\u0628\u064a\u0628|\u062d\u064a\u0641\u0627|\u0646\u062a\u0627\u0646\u064a\u0627))(?!\\p{L})") + ")");

    /** Eilat takes no article, and no "fa" prefix: with it the word is "files". */
    private static final Pattern EILAT = Pattern.compile("(?<![\\p{L}\\p{N}])[" + strip("\u0648\u0628\u0643\u0644") + "]{0,3}"
            + strip("\u0625\u064a\u0644\u0627\u062a") + "(?!\\p{L})");

    /** Chinese and Thai are written without spaces, so these match anywhere. */
    private static final Pattern ANYWHERE = Pattern.compile(strip("以色列|特拉维夫|特拉維夫|อิสราเอล|เทลอาวีฟ"));

    private ContentFilter() {
    }

    static boolean blocked(String... texts) {
        for (String text : texts) {
            if (text == null || text.isEmpty()) continue;
            String t = fold(text);
            if (WORDS.matcher(t).find() || ARABIC.matcher(t).find() || EILAT.matcher(t).find()
                    || ANYWHERE.matcher(t).find()) return true;
        }
        return false;
    }

    /** ESPN's codes for that country's competitions ("isr.1", "isr.2"...). */
    static boolean blockedLeague(String code) {
        return code != null && code.toLowerCase(Locale.ROOT).startsWith("isr.");
    }

    /** A news source's host: its words are run together ("timesof..."), so the names match anywhere in it. */
    static boolean blockedHost(String host) {
        if (host == null || host.isEmpty()) return false;
        String h = java.net.IDN.toUnicode(host).toLowerCase(Locale.ROOT);
        return HOST.matcher(h).find() || blocked(h);
    }

    private static final Pattern HOST = Pattern.compile("israel|izrael|israil|tel-?a[vw]iv");

    private static String fold(String text) {
        return strip(text).toLowerCase(Locale.ROOT);
    }

    /** Also run on the terms above, which are written in lower case already (lowercasing would break "\\p{L}"). */
    private static String strip(String s) {
        // Only the combining marks of Latin, Cyrillic, Hebrew, Arabic and Thai text; Urdu yeh reads as Arabic yeh.
        return Normalizer.normalize(s, Normalizer.Form.NFKD).replaceAll("[\\p{Mn}\\p{Cf}\\u0640]", "")
                .replace('\u06cc', '\u064a');
    }
}
