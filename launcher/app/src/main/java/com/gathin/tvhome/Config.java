package com.gathin.tvhome;

import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Color;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The launcher's settings: the values in res/values/config.xml, with an optional overlay read from
 * {@code config.json} in the app's external files directory
 * ({@code /sdcard/Android/data/com.gathin.tvhome/files/}). Every key in the JSON is optional and an
 * unknown or badly typed key is ignored, so a theme can change the dock and the look without a rebuild:
 * {@code tools/theme.sh themes/<name>} pushes a theme folder there and restarts Home.
 *
 * Read once in {@link MainActivity#onCreate}; nothing here touches the network.
 */
final class Config {
    private static final String TAG = "TvHome.Config";
    static final String FILE_NAME = "config.json";
    static final String WALLPAPER_NAME = "wallpaper.jpg";
    static final String SETTINGS_NAME = "launcher_settings";
    /** Clubs picked on the TV, "929,817"; kept across theme pushes (they are the viewer's, not the theme's). */
    static final String FAVORITE_TEAMS_KEY = "favorite_teams";
    /** Wallpaper set picked on the TV (Wallpapers modes); a theme push or "Follow theme" clears it. */
    static final String WALLPAPER_MODE_KEY = "wallpaper_mode";
    /** Plain background colour picked on the TV (an ARGB int); cleared with the other look choices. */
    static final String BACKGROUND_COLOR_KEY = "background_color";
    /** Launcher language picked on the TV: "system" or one of Language.CODES; wins over config.json "language". */
    static final String LANGUAGE_KEY = "language";
    /** Strip text size picked on the TV (StripSize): kept across theme pushes, like the clubs. */
    static final String TEXT_SIZE_KEY = "text_size";
    /** Look options picked on the TV (DockStyle, TileShape, ClockStyle): kept across theme pushes, like the text size. */
    static final String DOCK_STYLE_KEY = "dock_style", TILE_CORNERS_KEY = "tile_corners", CLOCK_STYLE_KEY = "clock_style";
    /** Apps hidden on the TV, a comma list (HiddenApps); wins over the theme's "hidden_apps", kept across theme pushes. */
    static final String HIDDEN_APPS_KEY = "hidden_apps";
    /** Method (a Prayer.METHODS key or "auto") and Asr madhhab (Prayer.MADHHABS) picked on the TV; win over config. */
    static final String PRAYER_METHOD_KEY = "prayer_method", ASR_KEY = "asr_method";
    /** Prayer place picked on the TV (Cities id) and config.json's place at that moment (Cities.configPlace). */
    static final String PRAYER_PLACE_KEY = "prayer_place", PRAYER_PLACE_CONFIG_KEY = "prayer_place_config";
    /** The six names "prayer_adjust" takes, in Prayer's order. */
    static final String[] PRAYER_TIME_KEYS = {"fajr", "sunrise", "dhuhr", "asr", "maghrib", "isha"};
    /** Which strip cards show, picked on the TV: prayer, weather, football leagues, favourite clubs, Ramadan. */
    static final String[] CARD_KEYS = {"card_prayer", "card_weather", "card_football", "card_clubs", "card_ramadan"};
    /** The "Makkah live" card (off by default) and the picked Ramadan start with its Hijri year. On-TV only: a theme push never clears them. */
    static final String CARD_LIVE_KEY = "card_live", RAMADAN_START_KEY = "ramadan_start",
            RAMADAN_START_YEAR_KEY = "ramadan_start_year";
    /** The screensaver picked on the TV (Saver): face, palette, rotate. On-TV only: a theme push never clears them. */
    static final String SAVER_FACE_KEY = "saver_face", SAVER_PALETTE_KEY = "saver_palette",
            SAVER_ROTATE_KEY = "saver_rotate";
    /** Hijri date shift in days and prayer alert minutes picked on the TV (HijriShift, PrayerAlert); win over config.json. */
    static final String HIJRI_SHIFT_KEY = "hijri_offset_days", PRAYER_ALERT_KEY = "prayer_alert_minutes";
    /** Layout options picked on the TV (DigitStyle, WallpaperDim): kept across theme pushes, like the look options. */
    static final String DIGITS_KEY = "digits", WALLPAPER_DIM_KEY = "wallpaper_dim", DOCK_POSITION_KEY = "dock_position";
    /** Remote buttons picked on the TV (KeyFilter): whether the key service filters keys; wins over config.json, kept across theme pushes. */
    static final String KEY_FILTER_KEY = "key_filter";
    /** The Scenes look (docs/BATCH_S_SCENES.md) picked on the TV: look, scenes on, seconds, follow the sun, top scrim. Kept across theme pushes. */
    static final String HOME_LOOK_KEY = "home_look", SCENES_KEY = "scenes", SCENE_SECONDS_KEY = "scene_seconds",
            SCENE_FOLLOW_SUN_KEY = "scene_follow_sun", SCENE_SCRIM_KEY = "scene_scrim";
    private static final String THEME_REVISION_NAME = "theme_revision";
    /** Written by 3.2.0 and earlier as "length@mtime:token"; read once to migrate, then removed. */
    private static final String THEME_SIGNATURE_KEY = "theme_signature";
    /** The last theme_revision token and theme values seen (ThemeSync). */
    private static final String THEME_TOKEN_KEY = "theme_token", THEME_SEEN_PREFIX = "theme_seen_";

    final List<String> dockApps;
    /** Grid apps fill the dock slots dock_apps leaves free (config.xml, fill_dock); on by default, false leaves the slots empty. */
    final boolean fillDock;
    final List<String> hiddenApps;
    final String liveTvPackage;
    final String liveTvAction;
    final String sourcePanelService;
    final String sourcePanelAction;
    final String inputAction;
    final int columns;
    final boolean animations;
    final boolean advancedEffects;
    /** Small-memory gate (SmallMemory): the TV is low-RAM or has about 2 GB or less. Later batches read it. */
    final boolean smallMemory;
    /** What Android reported as total memory, in bytes; 0 when it could not be read. */
    final long totalMemBytes;
    final int rowsBelowDock;
    final boolean shamsiDate;
    /** Calmer motion for weak GPUs (config.xml, reduced_motion): stiff spring, short fades, no replay. */
    final boolean reducedMotion;
    final String vpnApp;
    final boolean showHomeSettingsShortcut;
    /** Background colour behind everything, #RRGGBB; black unless a theme says otherwise. */
    final int backgroundColor;
    /** Time-of-day backdrop, 0 to 100 (config.xml, sky_intensity); 0 keeps the plain background. */
    final int skyIntensity;
    /** Remote keycodes that open Settings through HomeKeyService (config.xml, settings_key_keycodes). */
    final int[] settingsKeycodes;
    /** The Settings button opens the quick settings panel instead of the TV's Settings (settings_key_panel). */
    final boolean settingsKeyPanel;
    /** Full-screen picture behind the launcher, or null for the plain colour. */
    final File wallpaper;
    /** Whether the overlay file was present and parsed. */
    final boolean overlayApplied;
    /** Festive skin from a theme (festival, festival_until, greeting, accent_color); {@link Festival#NONE} if none. */
    final Festival festival;
    /** Language, Hijri date and the interests strip (language, hijri_date, prayer_*, sports_*, news_feeds, weather). */
    final Interests.Settings interests;
    /**
     * Remote keycode to app package, handled while Home is in front (config.json "app_keys", e.g.
     * {"190": "com.google.android.youtube.tv"}). The Chromecast remote's YouTube button sends 190
     * (KEYCODE_BUTTON_3), which only the disabled stock launcher answered.
     */
    final Map<Integer, String> appKeys;
    /**
     * Pictures to rotate through (config.json "wallpaper_mode": "rotate", files in wallpapers/ next to config.json),
     * sorted by name; empty unless rotating. "plain" shows no picture, "fixed" (or no key) the single wallpaper.jpg.
     */
    final List<File> wallpapers;
    /** Minutes per picture while rotating (config.json "wallpaper_interval_min", 1 to 240, default 5). */
    final int wallpaperMinutes;
    /** The wallpaper mode in force (Wallpapers.mode): plain, fixed, rotate, homelab or serene. */
    final String wallpaperMode;
    /** Text size of the interests strip (StripSize): small, medium or large. */
    final String textSize;
    /** Plate behind the dock (DockStyle), tile corners (TileShape) and header clock (ClockStyle); the defaults are the 2.9 look. */
    final String dockStyle, tileCorners, clockStyle;
    /** Digits on the home screen (DigitStyle) and the veil over a wallpaper picture in percent (WallpaperDim). */
    final String digits;
    final int wallpaperDim;
    /** Where the dock is (DockPosition): bottom, as in 2.9, or a column on the right. */
    final String dockPosition;
    /** Whether the key service filters the remote's keys (KeyFilter): on, as in 2.9, or off. */
    final String keyFilter;
    /** The home look (HomeLook) and the Scenes look settings (SceneList, SceneRotation, SceneScrim). */
    final String homeLook, sceneScrim;
    final List<String> scenes;
    final int sceneSeconds;
    final boolean sceneFollowSun;

    private Config(List<String> dockApps, boolean fillDock, List<String> hiddenApps, String liveTvPackage,
                   String liveTvAction, String sourcePanelService, String sourcePanelAction, String inputAction,
                   int columns, int rowsBelowDock, boolean animations, boolean advancedEffects,
                   boolean smallMemory, long totalMemBytes,
                   boolean shamsiDate, boolean reducedMotion, String vpnApp,
                   boolean showHomeSettingsShortcut, int backgroundColor, int skyIntensity,
                   int[] settingsKeycodes, boolean settingsKeyPanel, File wallpaper, boolean overlayApplied,
                   Festival festival, Interests.Settings interests, Map<Integer, String> appKeys,
                   List<File> wallpapers, int wallpaperMinutes, String wallpaperMode,
                   String textSize, String dockStyle, String tileCorners, String clockStyle,
                   String digits, int wallpaperDim, String dockPosition, String keyFilter,
                   String homeLook, List<String> scenes, int sceneSeconds, boolean sceneFollowSun, String sceneScrim) {
        this.dockApps = Collections.unmodifiableList(dockApps);
        this.fillDock = fillDock;
        this.hiddenApps = Collections.unmodifiableList(hiddenApps);
        this.liveTvPackage = liveTvPackage;
        this.liveTvAction = liveTvAction;
        this.sourcePanelService = sourcePanelService;
        this.sourcePanelAction = sourcePanelAction;
        this.inputAction = inputAction;
        this.columns = columns;
        this.rowsBelowDock = rowsBelowDock;
        this.animations = animations;
        this.advancedEffects = advancedEffects;
        this.smallMemory = smallMemory;
        this.totalMemBytes = totalMemBytes;
        this.shamsiDate = shamsiDate;
        this.reducedMotion = reducedMotion;
        this.vpnApp = vpnApp;
        this.showHomeSettingsShortcut = showHomeSettingsShortcut;
        this.backgroundColor = backgroundColor;
        this.skyIntensity = skyIntensity;
        this.settingsKeycodes = settingsKeycodes;
        this.settingsKeyPanel = settingsKeyPanel;
        this.wallpaper = wallpaper;
        this.overlayApplied = overlayApplied;
        this.festival = festival;
        this.interests = interests;
        this.appKeys = Collections.unmodifiableMap(appKeys);
        this.wallpapers = Collections.unmodifiableList(wallpapers);
        this.wallpaperMinutes = wallpaperMinutes;
        this.wallpaperMode = wallpaperMode;
        this.textSize = textSize;
        this.dockStyle = dockStyle;
        this.tileCorners = tileCorners;
        this.clockStyle = clockStyle;
        this.digits = digits;
        this.wallpaperDim = wallpaperDim;
        this.dockPosition = dockPosition;
        this.keyFilter = keyFilter;
        this.homeLook = homeLook;
        this.scenes = Collections.unmodifiableList(scenes);
        this.sceneSeconds = sceneSeconds;
        this.sceneFollowSun = sceneFollowSun;
        this.sceneScrim = sceneScrim;
    }

    /** The folder the theme tools push into; null when external storage is unavailable. */
    static File dir(Context ctx) {
        return ctx.getExternalFilesDir(null);
    }

    static Config load(Context ctx) {
        Resources res = ctx.getResources();
        List<String> dock = new ArrayList<>(Arrays.asList(res.getStringArray(R.array.dock_apps)));
        boolean fillDock = res.getBoolean(R.bool.fill_dock);
        List<String> hidden = new ArrayList<>(Arrays.asList(res.getStringArray(R.array.hidden_apps)));
        String liveTv = res.getString(R.string.live_tv_package).trim();
        String liveTvAction = res.getString(R.string.live_tv_action).trim();
        String panelService = res.getString(R.string.source_panel_service).trim();
        String panelAction = res.getString(R.string.source_panel_action).trim();
        String inputAction = res.getString(R.string.input_action).trim();
        int columns = res.getInteger(R.integer.columns);
        int rowsBelow = res.getInteger(R.integer.rows_below_dock);
        boolean animations = res.getBoolean(R.bool.animations);
        boolean advancedDefault = res.getBoolean(R.bool.advanced_effects);
        Boolean advancedFromTheme = null;
        boolean shamsi = res.getBoolean(R.bool.shamsi_date);
        boolean reducedMotion = res.getBoolean(R.bool.reduced_motion);
        String vpn = res.getString(R.string.vpn_app).trim();
        boolean homeSettings = res.getBoolean(R.bool.show_home_settings_shortcut);
        int background = ctx.getColor(R.color.theme_ground);
        int skyIntensity = res.getInteger(R.integer.sky_intensity);
        int[] settingsKeycodes = res.getIntArray(R.array.settings_key_keycodes);
        boolean settingsKeyPanel = res.getBoolean(R.bool.settings_key_panel);
        boolean applied = false;

        File dir = dir(ctx);
        File file = dir != null ? new File(dir, FILE_NAME) : null;
        ConfigCopy.Result found = text(ctx, dir);
        JSONObject json = parse(found.text);
        if (json != null) {
            applied = true;
            dock = stringList(json, "dock_apps", dock);
            fillDock = bool(json, "fill_dock", fillDock);
            hidden = stringList(json, "hidden_apps", hidden);
            liveTv = ConfigRules.packageValue(string(json, "live_tv_package", liveTv), liveTv);
            liveTvAction = ConfigRules.action(string(json, "live_tv_action", liveTvAction), liveTvAction);
            panelService = ConfigRules.component(string(json, "source_panel_service", panelService),
                    ctx.getPackageName(), panelService);
            panelAction = ConfigRules.action(string(json, "source_panel_action", panelAction), panelAction);
            inputAction = ConfigRules.action(string(json, "input_action", inputAction), inputAction);
            columns = integer(json, "columns", columns, 1, 8);
            rowsBelow = integer(json, "rows_below_dock", rowsBelow, 0, 3);
            animations = bool(json, "animations", animations);
            if (json.opt("advanced_effects") instanceof Boolean) advancedFromTheme = json.optBoolean("advanced_effects");
            shamsi = bool(json, "shamsi_date", shamsi);
            reducedMotion = bool(json, "reduced_motion", reducedMotion);
            vpn = ConfigRules.packageValue(string(json, "vpn_app", vpn), vpn);
            homeSettings = bool(json, "show_home_settings_shortcut", homeSettings);
            background = color(json, "background_color", background);
            skyIntensity = integer(json, "sky_intensity", skyIntensity, 0, 100);
            settingsKeycodes = ConfigRules.settingsKeys(intArray(json, "settings_key_keycodes", settingsKeycodes), settingsKeycodes);
            settingsKeyPanel = bool(json, "settings_key_panel", settingsKeyPanel);
        }
        // A new theme_revision, or a changed theme value, invalidates the matching choices made on the TV
        // (ThemeSync). An edit to any other key keeps them.
        SharedPreferences choices = ctx.getSharedPreferences(SETTINGS_NAME, Context.MODE_PRIVATE);
        // The kept copy is not a push: ThemeSync sees only what is in the file now.
        syncThemeChoices(choices, dir, found.fromFile ? json : null);
        int chosenColumns = choices.getInt("columns", columns);
        if (chosenColumns >= 4 && chosenColumns <= 7) columns = chosenColumns;
        animations = choices.getBoolean("animations", animations);
        // Heavy effects: the TV's choice, then config.json, then the small-memory gate (SmallMemory).
        ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
        long totalMem = 0;
        boolean lowRam = false;
        if (am != null) {
            ActivityManager.MemoryInfo mem = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mem);
            totalMem = mem.totalMem;
            lowRam = am.isLowRamDevice();
        }
        boolean small = SmallMemory.isSmall(lowRam, totalMem);
        boolean advancedEffects = SmallMemory.resolve(
                choices.contains("advanced_effects") ? choices.getBoolean("advanced_effects", false) : null,
                advancedFromTheme, small, advancedDefault);
        if (choices.contains(BACKGROUND_COLOR_KEY)) background = 0xFF000000 | choices.getInt(BACKGROUND_COLOR_KEY, background);
        File wallpaper = dir != null ? new File(dir, WALLPAPER_NAME) : null;
        if (wallpaper != null && !(wallpaper.isFile() && wallpaper.length() > 0)) wallpaper = null;
        // A theme can also switch the wallpaper off while the file is still there.
        if (json != null && json.has("wallpaper") && !bool(json, "wallpaper", true)) wallpaper = null;
        String wallMode = Wallpapers.mode(choices.getString(WALLPAPER_MODE_KEY, ""),
                json == null ? "" : string(json, "wallpaper_mode", ""), json != null, wallpaper != null);
        List<File> rotation = new ArrayList<>();
        if (Wallpapers.PLAIN.equals(wallMode)) wallpaper = null;
        else if (Wallpapers.ROTATE.equals(wallMode) && dir != null) rotation = Wallpapers.list(new File(dir, Wallpapers.DIR_NAME));
        else if (Wallpapers.builtIn(wallMode)) rotation = BuiltInWallpapers.list(ctx, wallMode);
        int wallMinutes = json == null ? 5 : integer(json, "wallpaper_interval_min", 5, 1, 240);
        // A festive skin comes only from a theme; config.xml has no festival.
        Festival festival = json == null ? Festival.NONE : Festival.parse(string(json, "festival", ""),
                string(json, "festival_until", ""), string(json, "greeting", ""), string(json, "accent_color", ""));

        // Apps hidden on the TV (HiddenAppsActivity) win over the theme's list, like the clubs; no choice: the theme's list.
        List<String> hiddenNow = HiddenApps.effective(
                choices.contains(HIDDEN_APPS_KEY) ? choices.getString(HIDDEN_APPS_KEY, "") : null, hidden);
        return new Config(dock, fillDock, hiddenNow, liveTv, liveTvAction, panelService, panelAction, inputAction,
                Math.max(1, columns), Math.max(0, rowsBelow), animations, advancedEffects, small, totalMem,
                shamsi, reducedMotion, vpn, homeSettings, background,
                Math.max(0, Math.min(100, skyIntensity)), settingsKeycodes, settingsKeyPanel, wallpaper, applied,
                festival, interests(ctx, json, choices), appKeys(json), rotation, wallMinutes, wallMode,
                StripSize.pick(choices.getString(TEXT_SIZE_KEY, ""), json == null ? "" : string(json, "text_size", "")),
                DockStyle.pick(choices.getString(DOCK_STYLE_KEY, ""), json == null ? "" : string(json, "dock_style", "")),
                TileShape.pick(choices.getString(TILE_CORNERS_KEY, ""), json == null ? "" : string(json, "tile_corners", "")),
                ClockStyle.pick(choices.getString(CLOCK_STYLE_KEY, ""), json == null ? "" : string(json, "clock_style", "")),
                DigitStyle.pick(choices.getString(DIGITS_KEY, ""), json == null ? "" : string(json, "digits", "")),
                WallpaperDim.pick(tvInt(choices, WALLPAPER_DIM_KEY), wholeNumber(json, WALLPAPER_DIM_KEY)),
                DockPosition.pick(choices.getString(DOCK_POSITION_KEY, ""), json == null ? "" : string(json, "dock_position", "")),
                KeyFilter.pick(choices.getString(KEY_FILTER_KEY, ""), json == null ? "" : string(json, "key_filter", "")),
                HomeLook.pick(choices.getString(HOME_LOOK_KEY, ""), json == null ? "" : string(json, "home_look", "")),
                scenesOn(json, choices),
                SceneRotation.pick(tvInt(choices, SCENE_SECONDS_KEY), wholeNumber(json, SCENE_SECONDS_KEY)),
                SceneSun.follow(tvBool(choices, SCENE_FOLLOW_SUN_KEY), jsonBool(json, "scene_follow_sun")),
                SceneScrim.pick(choices.getString(SCENE_SCRIM_KEY, ""), json == null ? "" : string(json, "scene_scrim", "")));
    }

    private static Boolean tvBool(SharedPreferences choices, String key) {
        try {
            return choices.contains(key) ? choices.getBoolean(key, false) : null;
        } catch (ClassCastException e) {
            return null;
        }
    }

    /** A boolean from config.json, or null when the key is missing or not a boolean. */
    private static Boolean jsonBool(JSONObject json, String key) {
        Object v = json == null ? null : json.opt(key);
        return v instanceof Boolean ? (Boolean) v : null;
    }

    /** The scenes that are on: the TV's comma list, else config.json "scenes", else all of them (SceneList keeps the order). */
    private static List<String> scenesOn(JSONObject json, SharedPreferences choices) {
        String tv = null;
        try {
            if (choices.contains(SCENES_KEY)) tv = choices.getString(SCENES_KEY, "");
        } catch (ClassCastException e) {
            // a stored value of the wrong type is ignored
        }
        List<String> theme = json != null && json.opt("scenes") instanceof JSONArray
                ? stringList(json, "scenes", new ArrayList<>()) : null;
        return SceneList.pick(tv, theme);
    }

    /**
     * Default: the YouTube button. A theme's "app_keys" object replaces the whole map ({} turns it off). A key can also
     * be mapped to "ignore" (swallowed); the rules, and the keys that can never be mapped, are in {@link AppKeys}.
     */
    private static Map<Integer, String> appKeys(JSONObject json) {
        Object v = json == null ? null : json.opt("app_keys");
        if (!(v instanceof JSONObject)) return AppKeys.parse(null);
        JSONObject o = (JSONObject) v;
        Map<String, Object> raw = new LinkedHashMap<>();
        for (Iterator<String> it = o.keys(); it.hasNext(); ) {
            String k = it.next();
            raw.put(k, o.opt(k));
        }
        return AppKeys.parse(raw);
    }

    /** The interests keys; absent or bad values switch that part off. Nothing here fetches anything. */
    private static Interests.Settings interests(Context ctx, JSONObject json, SharedPreferences choices) {
        Cities.City city = pickedCity(ctx, json, choices);
        // Without a config.json a picked city still gets the TV's other choices (method, Asr, cards).
        Interests.Settings theme = themeInterests(city != null && json == null ? new JSONObject() : json, choices, city);
        if (city != null) theme = theme.withPlace(city.nameAr, city.name, city.lat, city.lng).withZone(city.zone);
        return theme.withTvChoices(choices.getString(RAMADAN_START_KEY, null),
                choices.getInt(RAMADAN_START_YEAR_KEY, 0), choices.getBoolean(CARD_LIVE_KEY, false));
    }

    /** The place picked on the TV while config.json still names the place it named then; a stale choice is removed. */
    private static Cities.City pickedCity(Context ctx, JSONObject json, SharedPreferences choices) {
        String id = choices.getString(PRAYER_PLACE_KEY, "");
        if (id.isEmpty()) return null;
        String now = configPlace(json);
        if (!now.equals(choices.getString(PRAYER_PLACE_CONFIG_KEY, ""))) {
            choices.edit().remove(PRAYER_PLACE_KEY).remove(PRAYER_PLACE_CONFIG_KEY).apply();
            return null;
        }
        return Cities.find(cities(ctx), id);
    }

    private static String configPlace(JSONObject json) {
        return json == null ? "none" : Cities.configPlace(number(json, "prayer_lat"), number(json, "prayer_lng"));
    }

    /** config.json's place now, stored beside a pick so a later change of it can be told apart. */
    static String configPlace(Context ctx) {
        return configPlace(parse(text(ctx, dir(ctx)).text));
    }

    static List<Cities.City> cities(Context ctx) {
        try (InputStream in = ctx.getAssets().open(Cities.ASSET)) {
            java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) bytes.write(buf, 0, n);
            return Cities.parse(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
        } catch (java.io.IOException e) {
            Log.w(TAG, Cities.ASSET + ": " + e);
            return new ArrayList<>();
        }
    }

    private static Interests.Settings themeInterests(JSONObject json, SharedPreferences choices,
                                                     Cities.City city) {
        // Clubs picked on the TV (LauncherSettings > Favourite clubs) win over the theme's favorite_teams.
        List<String> clubs = choices.contains(FAVORITE_TEAMS_KEY)
                ? Interests.clubIds(choices.getString(FAVORITE_TEAMS_KEY, ""))
                : json == null ? new ArrayList<>() : Interests.clubIds(idList(json, "favorite_teams"));
        if (!Feeds.AVAILABLE) clubs = new ArrayList<>();
        int rotate = json == null ? Interests.CLUB_ROTATE_DEFAULT_S : integer(json, "club_rotate_seconds",
                Interests.CLUB_ROTATE_DEFAULT_S, Interests.CLUB_ROTATE_MIN_S, Interests.CLUB_ROTATE_MAX_S);
        if (json == null) {
            if (clubs.isEmpty()) return Interests.Settings.NONE;
            return new Interests.Settings("system", false, "", "", Double.NaN, Double.NaN, new ArrayList<>(),
                    new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), Feeds.AVAILABLE, new ArrayList<>(),
                    clubs, rotate).withCards(true, true, true, choices.getBoolean(CARD_KEYS[3], true));
        }
        String lang = choices.getString(LANGUAGE_KEY, "");
        if (!"system".equals(lang)) lang = Language.supported(lang) ? Language.canonical(lang) : language(json);
        String country = city == null ? "" : city.countryCode, region = city == null ? "" : city.region;
        String tvMethod = choices.getString(PRAYER_METHOD_KEY, ""), configMethod = string(json, "prayer_method", "");
        String madhhab = Prayer.madhhabInForce(choices.getString(ASR_KEY, ""), string(json, "asr_method", ""), country);
        return new Interests.Settings(lang, bool(json, "hijri_date", false),
                string(json, "prayer_city", ""), string(json, "prayer_city_en", ""),
                number(json, "prayer_lat"), number(json, "prayer_lng"),
                stringList(json, "sports_leagues", new ArrayList<>()),
                stringList(json, "sports_teams", new ArrayList<>()),
                stringList(json, "news_feeds", new ArrayList<>()),
                stringList(json, "news_feeds_en", new ArrayList<>()),
                // The offline build has no network, so the key cannot switch it on there.
                Feeds.AVAILABLE && bool(json, "weather", true),
                leagueGroups(json, "sports_cards"), clubs, rotate).withCards(
                choices.getBoolean(CARD_KEYS[0], true), choices.getBoolean(CARD_KEYS[1], true),
                choices.getBoolean(CARD_KEYS[2], true), choices.getBoolean(CARD_KEYS[3], true))
                .withPrayer(Prayer.methodInForce(tvMethod, configMethod, country, region), Prayer.asrFactor(madhhab),
                        prayerAdjust(json))
                .withChoiceNames(madhhab, Prayer.methodIsAuto(tvMethod, configMethod))
                .withCalendar(HijriShift.pick(tvInt(choices, HIJRI_SHIFT_KEY), wholeNumber(json, HIJRI_SHIFT_KEY)),
                        PrayerAlert.pick(tvInt(choices, PRAYER_ALERT_KEY), wholeNumber(json, PRAYER_ALERT_KEY)),
                        choices.getBoolean(CARD_KEYS[4], true));
    }

    /** A whole number picked on the TV, or null when none is stored (or the stored value is not a number). */
    private static Integer tvInt(SharedPreferences choices, String key) {
        try {
            return choices.contains(key) ? choices.getInt(key, 0) : null;
        } catch (ClassCastException e) {
            return null;
        }
    }

    /** A whole number from config.json, or null when the key is missing, not a number or not whole. */
    private static Integer wholeNumber(JSONObject json, String key) {
        Object v = json == null ? null : json.opt(key);
        if (!(v instanceof Integer || v instanceof Long)) return null;
        long l = ((Number) v).longValue();
        return l < Integer.MIN_VALUE || l > Integer.MAX_VALUE ? null : (int) l;
    }

    /** "prayer_adjust": {"fajr": 2, "isha": -1, ...}; whole minutes, anything else is ignored (Prayer clamps to 30). */
    static int[] prayerAdjust(JSONObject json) {
        int[] out = new int[6];
        JSONObject o = json == null ? null : json.optJSONObject("prayer_adjust");
        for (int i = 0; o != null && i < PRAYER_TIME_KEYS.length; i++) {
            Object v = o.opt(PRAYER_TIME_KEYS[i]);
            if (v instanceof Integer || v instanceof Long) out[i] = (int) Math.max(-60, Math.min(60, ((Number) v).longValue()));
        }
        return out;
    }

    /** Team ids may be written as strings ("929") or numbers (929); both are read as text. */
    private static List<String> idList(JSONObject o, String key) {
        JSONArray a = o.optJSONArray(key);
        List<String> out = new ArrayList<>();
        for (int i = 0; a != null && i < a.length(); i++) {
            Object item = a.opt(i);
            if (item instanceof String) out.add(((String) item).trim());
            else if (item instanceof Integer || item instanceof Long) out.add(String.valueOf(item));
        }
        return out;
    }

    /** "sports_cards": up to 4 groups of up to 8 valid league codes; bad entries are dropped, empty groups too. */
    static List<List<String>> leagueGroups(JSONObject o, String key) {
        List<List<String>> out = new ArrayList<>();
        JSONArray a = o.optJSONArray(key);
        for (int i = 0; a != null && i < a.length() && out.size() < 4; i++) {
            JSONArray g = a.optJSONArray(i);
            List<String> codes = new ArrayList<>();
            for (int j = 0; g != null && j < g.length() && codes.size() < 8; j++) {
                String c = g.optString(j, "").trim();
                if (Interests.validLeague(c) && !codes.contains(c)) codes.add(c);
            }
            if (!codes.isEmpty()) out.add(codes);
        }
        return out;
    }

    private static String language(JSONObject json) {
        String l = string(json, "language", "system");
        return Language.supported(l) ? Language.canonical(l) : "system";
    }

    /**
     * Only the language, read before the activity has its resources (MainActivity.attachBaseContext), so the
     * whole screen, layout-ar included, comes up in that language. "system" leaves the TV's language.
     */
    static String language(Context ctx) {
        String chosen = ctx.getSharedPreferences(SETTINGS_NAME, Context.MODE_PRIVATE).getString(LANGUAGE_KEY, "");
        if ("system".equals(chosen)) return chosen;
        if (Language.supported(chosen)) return Language.canonical(chosen);
        File dir = dir(ctx);
        JSONObject json = parse(text(ctx, dir).text);
        return json == null ? "system" : language(json);
    }

    private static double number(JSONObject o, String key) {
        Object v = o.opt(key);
        return v instanceof Number ? ((Number) v).doubleValue() : Double.NaN;
    }

    private static void syncThemeChoices(SharedPreferences choices, File dir, JSONObject json) {
        String token = revisionToken(dir == null ? null : new File(dir, THEME_REVISION_NAME));
        String seenToken = choices.getString(THEME_TOKEN_KEY, null);
        String legacy = choices.getString(THEME_SIGNATURE_KEY, null);
        String[] seen = new String[ThemeSync.KEYS.length];
        for (int i = 0; i < seen.length; i++) seen[i] = choices.getString(THEME_SEEN_PREFIX + ThemeSync.KEYS[i], null);
        ThemeSync.Result result = ThemeSync.decide(seenToken, seen[0] == null ? null : seen, legacy,
                token, themeValues(json));
        if (result == null) return;
        SharedPreferences.Editor editor = choices.edit();
        for (String key : result.clear) editor.remove(key);
        editor.putString(THEME_TOKEN_KEY, result.token).remove(THEME_SIGNATURE_KEY);
        for (int i = 0; i < result.values.length; i++) editor.putString(THEME_SEEN_PREFIX + ThemeSync.KEYS[i], result.values[i]);
        editor.commit();
    }

    /**
     * The theme's values in ThemeSync.KEYS order, as the launcher reads them ("" when missing or not usable);
     * null when config.json is missing or cannot be parsed.
     */
    private static String[] themeValues(JSONObject json) {
        if (json == null) return null;
        int columns = integer(json, "columns", 0, 1, 8);
        Boolean animations = jsonBool(json, "animations");
        Boolean advanced = jsonBool(json, "advanced_effects");
        int background = color(json, "background_color", 0);   // a parsed colour is opaque, so never 0
        return new String[]{
                columns == 0 ? "" : String.valueOf(columns),
                animations == null ? "" : animations.toString(),
                advanced == null ? "" : advanced.toString(),
                string(json, "wallpaper_mode", ""),
                background == 0 ? "" : String.valueOf(background)};
    }

    private static String revisionToken(File file) {
        if (file == null || !file.isFile() || file.length() > 64) return "absent";
        try (InputStream in = new FileInputStream(file)) {
            byte[] bytes = new byte[(int) file.length()];
            int n = in.read(bytes);
            return n > 0 ? new String(bytes, 0, n, StandardCharsets.US_ASCII) : "absent";
        } catch (Exception ignored) {
            return "absent";
        }
    }

    /** Reads and parses the overlay; any problem means "no overlay", never a crash on the home screen. */
    private static final String KEPT_NAME = "config.last.json";

    /** config.json in force: the pushed file, else the last one that parsed while the file is broken (ConfigCopy). */
    private static ConfigCopy.Result text(Context ctx, File dir) {
        return ConfigCopy.choose(dir == null ? null : new File(dir, FILE_NAME), new File(ctx.getFilesDir(), KEPT_NAME),
                t -> parse(t) != null);
    }

    private static JSONObject parse(String text) {
        if (text == null) return null;
        try {
            return new JSONObject(text);
        } catch (Exception | StackOverflowError e) {   // thousands of nested brackets overflow the parser
            Log.w(TAG, "ignoring " + FILE_NAME + ": " + e.getClass().getSimpleName());
            return null;
        }
    }

    private static String string(JSONObject o, String key, String fallback) {
        Object v = o.opt(key);
        return v instanceof String ? ((String) v).trim() : fallback;
    }

    private static boolean bool(JSONObject o, String key, boolean fallback) {
        Object v = o.opt(key);
        return v instanceof Boolean ? (Boolean) v : fallback;
    }

    private static int integer(JSONObject o, String key, int fallback, int min, int max) {
        Object v = o.opt(key);
        if (!(v instanceof Number)) return fallback;
        int i = ((Number) v).intValue();
        return i < min || i > max ? fallback : i;
    }

    private static int color(JSONObject o, String key, int fallback) {
        Object v = o.opt(key);
        if (!(v instanceof String)) return fallback;
        try {
            int c = Color.parseColor(((String) v).trim());
            return c | 0xFF000000;   // always opaque: the window behind is black anyway
        } catch (RuntimeException e) {   // parseColor("") throws an index error, not IllegalArgumentException
            return fallback;
        }
    }

    /** Positive keycodes only (vendor remotes use codes in the thousands); a list with anything else in it is ignored as a whole. */
    private static int[] intArray(JSONObject o, String key, int[] fallback) {
        Object v = o.opt(key);
        if (!(v instanceof JSONArray)) return fallback;
        JSONArray a = (JSONArray) v;
        int[] out = new int[a.length()];
        for (int i = 0; i < a.length(); i++) {
            Object item = a.opt(i);
            if (!(item instanceof Number)) return fallback;
            out[i] = ((Number) item).intValue();
            if (out[i] < 1) return fallback;
        }
        return out;
    }

    private static List<String> stringList(JSONObject o, String key, List<String> fallback) {
        Object v = o.opt(key);
        if (!(v instanceof JSONArray)) return fallback;
        JSONArray a = (JSONArray) v;
        List<String> out = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) {
            Object item = a.opt(i);
            if (item instanceof String && !((String) item).trim().isEmpty()) out.add(((String) item).trim());
        }
        return out;
    }
}
