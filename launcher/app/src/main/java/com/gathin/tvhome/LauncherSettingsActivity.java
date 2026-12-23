package com.gathin.tvhome;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.util.Log;
import java.util.Scanner;
import android.app.LocaleManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.LocaleList;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Remote-friendly settings owned by the launcher; system settings stay one press away. A rail of sections and a grid of tiles,
 * one setting to a tile (docs/SETTINGS_GLASS.md). A switch flips on OK. A tile with several values opens on OK, Left and
 * Right preview, OK saves and Back cancels, so nothing changes just by moving. Places and keys are decided by
 * {@link SettingsNav}; every tile saves what it always saved.
 */
// The supportsRtl flag is off, so the screen mirrors itself by hand for Arabic and Urdu (the rtl field): the gravities are explicit.
@SuppressLint("RtlHardcoded")
public final class LauncherSettingsActivity extends Activity {
    private SharedPreferences choices;
    private static final int CLUBS_REQUEST = 1, HIDDEN_APPS_REQUEST = 2;
    private int columns;
    private boolean animations;
    private boolean advancedEffects;
    /** The read-only "Memory: small (1938 MiB)" line shown with the Motion row. */
    private String memoryLine = "";
    private String language;
    private String wallMode;
    private int backgroundColor;
    private boolean[] cards;
    private String textSize;
    /** Look options (docs/LOOK_OPTIONS.md): the plate behind the dock, the tile corners and the header clock. */
    private String dockStyle, tileCorners, clockStyle;
    private String madhhab;
    private int hijriShift, prayerAlertMinutes, clubSeconds;
    private boolean live;
    /** Layout options (docs/LAYOUT_OPTIONS.md): the digits and the veil over a wallpaper picture in percent. */
    private String digits, dockPosition;
    /** Whether the key service filters the remote's keys (docs/KEY_FILTER.md): on or off. */
    private String keyFilter;
    /** The home look and the Scenes look (docs/BATCH_S_SCENES.md). */
    private String homeLook, sceneScrim;
    private List<String> scenesOn;
    private int sceneSeconds;
    private boolean sceneSun;
    private int wallpaperDim;
    private String saverFace, saverPalette;
    private boolean saverRotate;
    private float density;
    private boolean rtl;

    /** The chips for the prayer alert: minutes, 0 is off. Any other value in config.json still works, it just has no chip. */
    private static final int[] ALERT_CHOICES = {0, 5, 10, 15};

    private static final String[] WALL_SETS = {Wallpapers.HOMELAB, Wallpapers.SERENE, Wallpapers.KIDS,
            Wallpapers.ISLAMIC};
    private static final String MOTION_CALM = "calm", MOTION_LIVELY = "lively", MOTION_OFF = "off";
    private static final String[] MOTIONS = {MOTION_CALM, MOTION_LIVELY, MOTION_OFF};

    private static final int LOOK = 0, DOCK = 1, PRAYER = 2, MOTION = 3, SAVER = 4, SYSTEM = 5, SECTIONS = 6;
    private static final int GAP_DP = 10, TILE_DP = 92, TALL_DP = 120;
    private static final int THUMB_W_DP = 192, THUMB_H_DP = 64;
    private static final int ROW_MARGIN_DP = 4;
    private static final int INK = 0xFF1B1A3F, CREAM = 0xFFFFF1CF, PAPER = 0xFFFFF8F0, SOFT = 0xFFD5D1F2;
    /** One colour per section, in order; a further section starts over. */
    private static final int[] RAIL_COLOURS = {0xFFFF8A75, 0xFFFFC94D, 0xFF5FD9B0, 0xFF6EC5FF, 0xFFF29BD0, 0xFFC9B6FF};
    private static final String STATE_SECTION = "settings_section", STATE_TILES = "settings_tiles",
            STATE_ON_RAIL = "settings_on_rail";
    /** The wallpaper pictures of the sets, decoded once for the life of the process: small bitmaps. */
    private static final Bitmap[] THUMBS = new Bitmap[WALL_SETS.length];

    /** One setting on screen. A picker has {@code count} values; a switch or an action has none and answers OK by itself. */
    private static final class Tile {
        final int span;
        final LinearLayout view;
        TextView name, value;
        /** Shown only while the tile has the focus: what OK does here. */
        TextView cue;
        /** OK opens a list in a dialog. */
        boolean list;
        String hint;
        int count;
        IntSupplier current;
        IntConsumer save;
        /** Draws value {@code index}: the saved one, or the one being previewed. */
        IntConsumer show;
        Runnable bind;

        Tile(int span, LinearLayout view) {
            this.span = span;
            this.view = view;
        }
    }

    private final List<List<Tile>> sections = new ArrayList<>();
    private final List<LinearLayout> sectionViews = new ArrayList<>();
    private final List<LinearLayout> railItems = new ArrayList<>();
    private final String[] sectionTitles = new String[SECTIONS], sectionHints = new String[SECTIONS];
    private SettingsNav nav;
    private int activeSection = -1;
    /** The open picker, the value it previews, and whether OK went down while it was open. */
    private Tile open;
    /** The configuration as of the last {@link #refresh}. */
    private Config loaded;
    private int preview;
    private boolean okDown;
    private ScrollView sectionScroll;
    private ImageView moreAbove, moreMark;
    /** The first row of the visible section that is on screen; the sections scroll by whole rows (RowWindow). */
    private int topRow;
    private FrameLayout sectionHost;
    private TextView explainLine, sectionTitle;
    private Typeface plain, medium;
    /** The value of the "Check for updates" tile and the state of its running check. */
    private TextView updateChoice;
    private final List<ImageView> thumbViews = new ArrayList<>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean updateChecking;
    private long updateStartedAt;
    /** Id of the current check: a reply or timeout that carries an older id is ignored. */
    private int updateRequest;
    private Runnable updateTimeout;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(Language.wrap(base));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_launcher_settings);
        getWindow().setBackgroundDrawable(null);   // the screen paints its own ground; one full layer less
        density = getResources().getDisplayMetrics().density;
        rtl = getResources().getBoolean(R.bool.rtl_app_grid);
        plain = rtl ? getResources().getFont(R.font.plex_arabic) : Typeface.DEFAULT;
        medium = rtl ? getResources().getFont(R.font.plex_arabic_medium) : Typeface.create("sans-serif-medium", Typeface.NORMAL);
        choices = getSharedPreferences(Config.SETTINGS_NAME, MODE_PRIVATE);
        Config config = Config.load(this);
        columns = config.columns;
        animations = config.animations;
        advancedEffects = config.animations && config.advancedEffects;
        memoryLine = getString(R.string.memory_line, SmallMemory.describe(config.smallMemory, config.totalMemBytes));
        // The language in force: the TV choice or config.json, else the app language Android keeps for the launcher.
        String inForce = Language.pick(Config.language(this), Language.appLocaleTag(this));
        language = Language.choice(inForce);
        wallMode = config.wallpaperMode;
        backgroundColor = config.backgroundColor;
        Interests.Settings s = config.interests;
        cards = new boolean[]{s.showPrayer, s.showWeather, s.showSports, s.showClubs, s.showRamadan};
        live = s.showLive;
        hijriShift = s.hijriShift;
        prayerAlertMinutes = s.prayerAlertMinutes;
        clubSeconds = s.clubRotateSeconds;
        textSize = config.textSize;
        dockStyle = config.dockStyle;
        tileCorners = config.tileCorners;
        clockStyle = config.clockStyle;
        digits = config.digits;
        wallpaperDim = config.wallpaperDim;
        dockPosition = config.dockPosition;
        keyFilter = config.keyFilter;
        homeLook = config.homeLook;
        scenesOn = new ArrayList<>(config.scenes);
        sceneSeconds = config.sceneSeconds;
        sceneSun = config.sceneFollowSun;
        sceneScrim = config.sceneScrim;
        madhhab = s.madhhab;
        saverFace = Saver.face(choices.getString(Config.SAVER_FACE_KEY, ""));
        saverPalette = Saver.palette(choices.getString(Config.SAVER_PALETTE_KEY, ""));
        saverRotate = choices.getBoolean(Config.SAVER_ROTATE_KEY, false);

        sectionScroll = findViewById(R.id.sectionScroll);
        moreAbove = findViewById(R.id.moreAbove);
        moreMark = findViewById(R.id.moreMark);
        explainLine = findViewById(R.id.explainLine);
        sectionTitle = findViewById(R.id.sectionTitle);
        for (TextView t : new TextView[]{explainLine, sectionTitle}) t.setGravity(side() | Gravity.TOP);
        explainLine.setTypeface(plain);
        sectionTitle.setTypeface(medium);
        sectionHost = findViewById(R.id.sectionHost);
        // Room for the rows to be scrolled to the top whatever is below them (the scroll is set by alignRows, not by focus).
        sectionHost.setPadding(0, dp(ROW_MARGIN_DP), 0, getResources().getDisplayMetrics().heightPixels);
        sectionHost.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> alignRows(getCurrentFocus()));
        sectionScroll.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> alignRows(getCurrentFocus()));
        if (rtl) {
            // The rail is at the right edge on the mirrored screen.
            LinearLayout root = findViewById(R.id.settingsRoot);
            View rail = findViewById(R.id.rail), content = findViewById(R.id.content);
            LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) content.getLayoutParams();
            p.leftMargin = 0;
            p.rightMargin = dp(18);
            root.removeView(rail);
            root.addView(rail);
        }
        for (int i = 0; i < SECTIONS; i++) sections.add(new ArrayList<>());
        buildRail();
        buildLook();
        buildDock();
        buildPrayer();
        buildMotion();
        buildSaver();
        buildSystem();
        buildGrid();
        findViewById(R.id.settingsRoot).getViewTreeObserver()
                .addOnGlobalFocusChangeListener((oldFocus, newFocus) -> focusMoved(newFocus));
        nav.remember(LOOK, 1);   // the screen opens on the language
        int section = LOOK;
        boolean onRail = false;
        if (state != null) {
            int[] tiles = state.getIntArray(STATE_TILES);
            if (tiles != null) for (int i = 0; i < Math.min(tiles.length, SECTIONS); i++) nav.remember(i, tiles[i]);
            section = Math.max(0, Math.min(state.getInt(STATE_SECTION), SECTIONS - 1));
            onRail = state.getBoolean(STATE_ON_RAIL);
        }
        showSection(section);
        refresh();
        focus(new SettingsNav.Spot(section, onRail ? SettingsNav.RAIL : nav.last(section)));
        loadThumbnails();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        int[] tiles = new int[SECTIONS];
        for (int i = 0; i < SECTIONS; i++) tiles[i] = nav.last(i);
        out.putIntArray(STATE_TILES, tiles);
        out.putInt(STATE_SECTION, activeSection);
        out.putBoolean(STATE_ON_RAIL, railItems.contains(getCurrentFocus()));
    }

    // ---- the sections ----------------------------------------------------------------------------

    private void buildRail() {
        int[] titles = {R.string.settings_section_look, R.string.settings_section_dock, R.string.settings_section_prayer,
                R.string.settings_section_motion, R.string.settings_section_saver,
                R.string.settings_section_system};
        int[] hintTexts = {R.string.settings_section_look_hint, R.string.settings_section_dock_hint,
                R.string.settings_section_prayer_hint, R.string.settings_section_motion_hint,
                R.string.settings_section_saver_hint, R.string.settings_section_system_hint};
        int[] icons = {R.drawable.ic_rail_look, R.drawable.ic_rail_dock, R.drawable.ic_rail_prayer,
                R.drawable.ic_rail_motion, R.drawable.ic_rail_saver,
                R.drawable.ic_rail_system};
        LinearLayout rail = findViewById(R.id.rail);
        TextView title = text(20, medium, PAPER);
        title.setText(R.string.launcher_settings);
        title.setPadding(dp(6), 0, dp(6), dp(12));
        rail.addView(title, match(ViewGroup.LayoutParams.WRAP_CONTENT));
        for (int i = 0; i < SECTIONS; i++) {
            sectionTitles[i] = getString(titles[i]);
            sectionHints[i] = getString(hintTexts[i]);
            LinearLayout item = new LinearLayout(this);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(8), dp(6), dp(8), dp(6));
            item.setBackgroundResource(R.drawable.settings_rail_item_bg);
            focusable(item);
            ImageView icon = new ImageView(this);
            icon.setImageResource(icons[i]);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setPadding(dp(7), dp(7), dp(7), dp(7));   // 18dp glyph in a 32dp tile
            icon.setBackground(rounded(RAIL_COLOURS[i % RAIL_COLOURS.length], 0, 0, 10));
            TextView label = text(18, plain, SOFT);
            label.setText(sectionTitles[i]);
            label.setMaxLines(2);
            label.setTextColor(onFocus(SOFT));
            label.setDuplicateParentStateEnabled(true);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(32), dp(32));
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            labelParams.leftMargin = labelParams.rightMargin = dp(8);
            if (rtl) {
                item.addView(label, labelParams);
                item.addView(icon, iconParams);
            } else {
                item.addView(icon, iconParams);
                item.addView(label, labelParams);
            }
            final int section = i;
            item.setOnClickListener(v -> {
                showSection(section);
                focus(new SettingsNav.Spot(section, nav.last(section)));
            });
            LinearLayout.LayoutParams p = match(ViewGroup.LayoutParams.WRAP_CONTENT);
            p.bottomMargin = dp(4);
            rail.addView(item, p);
            railItems.add(item);
        }
    }

    private void buildLook() {
        wallpaperTile();
        languageTile();
        colourTile();
        // A list, not an in-place picker: OK shows every look, as for the city and the prayer method.
        String[] looks = names(R.string.home_look_classic, R.string.home_look_scenes, R.string.home_look_oled);
        action(LOOK, 2, getString(R.string.home_look_label),
                getString(R.string.home_look_hint) + " " + getString(R.string.scenes_credit),
                () -> looks[Math.max(0, indexIn(HomeLook.ALL, homeLook))], () -> chooseHomeLook(looks)).list = true;
        picker(LOOK, 2, R.string.clock_style_label, getString(R.string.clock_style_hint),
                names(R.string.clock_style_plain, R.string.clock_style_glass),
                () -> indexIn(ClockStyle.ALL, clockStyle), i -> {
                    clockStyle = ClockStyle.ALL[i];
                    put(Config.CLOCK_STYLE_KEY, clockStyle);
                });
        picker(LOOK, 2, R.string.text_size_label, getString(R.string.text_size_hint),
                names(R.string.text_size_small, R.string.text_size_medium, R.string.text_size_large),
                () -> indexIn(StripSize.ALL, textSize), i -> {
                    textSize = StripSize.ALL[i];
                    // The viewer's choice, like the clubs: a theme push does not clear it.
                    put(Config.TEXT_SIZE_KEY, textSize);
                });
        picker(LOOK, 2, R.string.tile_corners_label, getString(R.string.tile_corners_hint),
                names(R.string.tile_corners_normal, R.string.tile_corners_soft),
                () -> indexIn(TileShape.ALL, tileCorners), i -> {
                    tileCorners = TileShape.ALL[i];
                    put(Config.TILE_CORNERS_KEY, tileCorners);
                });
        picker(LOOK, 2, R.string.wallpaper_dim_label, getString(R.string.wallpaper_dim_hint),
                WallpaperDim.CHOICES.length, i -> getString(R.string.wallpaper_dim_percent, WallpaperDim.CHOICES[i]),
                () -> indexIn(WallpaperDim.CHOICES, wallpaperDim),
                () -> getString(R.string.wallpaper_dim_percent, wallpaperDim), i -> {
                    wallpaperDim = WallpaperDim.CHOICES[i];
                    choices.edit().putInt(Config.WALLPAPER_DIM_KEY, wallpaperDim).apply();
                });
        // Digits show a sample of what they draw.
        picker(LOOK, 2, R.string.digits_label, getString(R.string.digits_hint), DigitStyle.ALL.length,
                i -> (DigitStyle.ARABIC.equals(DigitStyle.ALL[i]) ? Hijri.arabicDigits("123") : "123") + "  "
                        + getString(DigitStyle.ARABIC.equals(DigitStyle.ALL[i]) ? R.string.digits_arabic : R.string.digits_latin),
                () -> indexIn(DigitStyle.ALL, digits), null, i -> {
                    digits = DigitStyle.ALL[i];
                    put(Config.DIGITS_KEY, digits);
                });
        buildScenes();
    }

    /** The Scenes look (docs/BATCH_S_SCENES.md): which scenes, how long each, the sun and the top scrim. */
    private void buildScenes() {
        picker(LOOK, 2, R.string.scene_seconds_label, getString(R.string.scene_seconds_hint), SceneRotation.CHOICES.length,
                i -> getString(R.string.scene_seconds_value, SceneRotation.CHOICES[i]),
                () -> indexIn(SceneRotation.CHOICES, sceneSeconds),
                () -> getString(R.string.scene_seconds_value, sceneSeconds), i -> {
                    sceneSeconds = SceneRotation.CHOICES[i];
                    choices.edit().putInt(Config.SCENE_SECONDS_KEY, sceneSeconds).apply();
                });
        toggle(LOOK, 2, getString(R.string.scene_sun_label), getString(R.string.scene_sun_hint), () -> sceneSun, () -> {
            sceneSun = !sceneSun;
            choices.edit().putBoolean(Config.SCENE_FOLLOW_SUN_KEY, sceneSun).apply();
            changed();
        });
        picker(LOOK, 2, R.string.scene_scrim_label, getString(R.string.scene_scrim_hint),
                names(R.string.scrim_off, R.string.scrim_auto, R.string.scrim_on),
                () -> indexIn(SceneScrim.ALL, sceneScrim), i -> {
                    sceneScrim = SceneScrim.ALL[i];
                    put(Config.SCENE_SCRIM_KEY, sceneScrim);
                });
        int[] sceneNames = {R.string.scene_night, R.string.scene_fog, R.string.scene_golden, R.string.scene_dawn,
                R.string.scene_water};
        for (int i = 0; i < SceneList.ALL.length; i++) {
            final String id = SceneList.ALL[i];
            toggle(LOOK, 2, getString(R.string.scenes_label) + " · " + getString(sceneNames[i]),
                    getString(R.string.scenes_hint), () -> scenesOn.contains(id), () -> {
                List<String> next = new ArrayList<>(scenesOn);
                if (next.contains(id)) {
                    if (next.size() == 1) return;   // one scene always stays on
                    next.remove(id);
                } else {
                    next.add(id);
                }
                scenesOn = SceneList.enabled(next);
                put(Config.SCENES_KEY, SceneList.toCsv(scenesOn));
                changed();
            });
        }
    }

    private void buildDock() {
        // The dock position shows a little drawing of the screen, mirrored on the Arabic one like the real screen.
        Tile position = picker(DOCK, 3, R.string.dock_position_label, getString(R.string.dock_position_hint),
                names(R.string.dock_position_bottom, R.string.dock_position_side),
                () -> indexIn(DockPosition.ALL, dockPosition), i -> {
                    dockPosition = DockPosition.ALL[i];
                    put(Config.DOCK_POSITION_KEY, dockPosition);
                });
        DockPreview[] drawings = new DockPreview[DockPosition.ALL.length];
        for (int i = 0; i < drawings.length; i++) {
            drawings[i] = new DockPreview(this, DockPosition.ALL[i], rtl);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(80), dp(45));
            p.gravity = side();
            p.topMargin = dp(6);
            position.view.addView(drawings[i], p);
        }
        IntConsumer words = position.show;
        position.show = i -> {
            words.accept(i);
            for (int k = 0; k < drawings.length; k++) drawings[k].setVisibility(k == Math.max(0, i) ? View.VISIBLE : View.GONE);
        };
        // The look options: the viewer's choices, like the text size, so a theme push does not clear them.
        picker(DOCK, 3, R.string.dock_style_label, getString(R.string.dock_style_hint),
                names(R.string.dock_style_band, R.string.dock_style_floating),
                () -> indexIn(DockStyle.ALL, dockStyle), i -> {
                    dockStyle = DockStyle.ALL[i];
                    put(Config.DOCK_STYLE_KEY, dockStyle);
                });
        picker(DOCK, 2, R.string.columns_label, getString(R.string.columns_hint), 4, i -> String.valueOf(i + 4),
                () -> columns >= 4 && columns <= 7 ? columns - 4 : -1, () -> String.valueOf(columns), i -> {
                    columns = i + 4;
                    choices.edit().putInt("columns", columns).apply();
                });
        // Matches need the network: the offline build has no INTERNET, so the tile would promise nothing.
        if (Feeds.AVAILABLE) {
            action(DOCK, 2, null, getString(R.string.favorite_clubs_hint, Interests.MAX_CLUBS, clubSeconds),
                    () -> getString(R.string.favorite_clubs_state, loaded.interests.favoriteTeams.size(),
                            Interests.MAX_CLUBS),
                    () -> startActivityForResult(new Intent(this, ClubsActivity.class), CLUBS_REQUEST));
        }
        action(DOCK, 2, null, getString(R.string.hidden_apps_hint),
                () -> getString(R.string.hidden_apps_state, loaded.hiddenApps.size()),
                () -> startActivityForResult(new Intent(this, HiddenAppsActivity.class), HIDDEN_APPS_REQUEST));
        int[] cardNames = {R.string.card_prayer, R.string.card_weather, R.string.card_football, R.string.card_clubs,
                R.string.card_ramadan};
        for (int i = 0; i < Config.CARD_KEYS.length; i++) {
            final int index = i;
            // Weather, football and clubs come from the network: the offline build has none of them.
            if (i > 0 && i < 4 && !Feeds.AVAILABLE) continue;
            toggle(DOCK, 2, getString(cardNames[i]), getString(R.string.cards_hint), () -> cards[index], () -> {
                cards[index] = !cards[index];
                choices.edit().putBoolean(Config.CARD_KEYS[index], cards[index]).apply();
                changed();
            });
        }
        toggle(DOCK, 2, getString(R.string.card_live), getString(R.string.cards_hint), () -> live, () -> {
            live = !live;
            choices.edit().putBoolean(Config.CARD_LIVE_KEY, live).apply();
            changed();
        });
    }

    private void buildPrayer() {
        action(PRAYER, SettingsNav.COLUMNS, getString(R.string.city_label), getString(R.string.city_hint),
                this::cityLabel, this::chooseRegion);
        action(PRAYER, 3, getString(R.string.prayer_method_label), getString(R.string.prayer_method_hint), () -> {
            Interests.Settings s = loaded.interests;
            int m = methodIndex(s.prayerMethodKey);
            String name = m >= 0 ? getResources().getStringArray(R.array.prayer_method_names)[m] : s.prayerMethodKey;
            return s.methodAuto ? getString(R.string.prayer_method_auto_value, name) : name;
        }, this::choosePrayerMethod);
        // A list, like the method: four names side by side do not fit a Left/Right card.
        String[] madhhabs = names(R.string.asr_hanafi, R.string.asr_maliki, R.string.asr_shafii, R.string.asr_hanbali);
        action(PRAYER, 3, getString(R.string.asr_label), getString(R.string.prayer_method_hint),
                () -> madhhabs[indexIn(Prayer.MADHHABS, loaded.interests.madhhab)],
                () -> new AlertDialog.Builder(this)
                        .setTitle(R.string.asr_label)
                        .setSingleChoiceItems(DialogRows.of(this, madhhabs, true),
                                indexIn(Prayer.MADHHABS, loaded.interests.madhhab), (dialog, which) -> {
                                    madhhab = Prayer.MADHHABS[which];
                                    // Like the clubs: the viewer's choice, kept when a theme is pushed.
                                    put(Config.ASR_KEY, madhhab);
                                    dialog.dismiss();
                                    changed();
                                })
                        .show()).list = true;
        // Prayer alert and Hijri date shift: the viewer's choices, kept when a theme is pushed, like the Asr convention.
        picker(PRAYER, 2, R.string.prayer_alert_label, getString(R.string.prayer_alert_hint), ALERT_CHOICES.length,
                i -> alertLabel(ALERT_CHOICES[i]), () -> indexIn(ALERT_CHOICES, prayerAlertMinutes),
                () -> alertLabel(prayerAlertMinutes), i -> {
                    prayerAlertMinutes = ALERT_CHOICES[i];
                    choices.edit().putInt(Config.PRAYER_ALERT_KEY, prayerAlertMinutes).apply();
                });
        picker(PRAYER, 2, R.string.hijri_shift_label, getString(R.string.hijri_shift_hint),
                HijriShift.MAX - HijriShift.MIN + 1, i -> signed(HijriShift.MIN + i),
                () -> hijriShift - HijriShift.MIN, () -> signed(hijriShift), i -> {
                    hijriShift = HijriShift.MIN + i;
                    choices.edit().putInt(Config.HIJRI_SHIFT_KEY, hijriShift).apply();
                });
        action(PRAYER, 2, getString(R.string.ramadan_start_label), getString(R.string.ramadan_start_hint),
                this::ramadanLabel, this::chooseRamadanStart);
    }

    private void buildMotion() {
        Tile motion = picker(MOTION, 6, R.string.motion_label, getString(R.string.motion_hint) + " " + memoryLine,
                names(R.string.motion_calm, R.string.motion_lively, R.string.motion_off),
                () -> indexIn(MOTIONS, motion()), i -> { });
        // "Lively" asks first, so this tile saves through setMotion, which refreshes by itself.
        motion.save = i -> setMotion(MOTIONS[i]);
    }

    /** The screensaver: what it looks like, and a full screen preview. The TV still has to be told to use it. */
    private void buildSaver() {
        // Lists, not Left/Right tiles: the two cards sit side by side, so an arrow on a closed card moves to the other one.
        saverList(R.string.saver_face_label, R.string.saver_face_hint, Saver.FACES,
                names(R.string.saver_face_classic, R.string.saver_face_digital, R.string.saver_face_analog,
                        R.string.saver_face_makkah, R.string.saver_face_madinah, R.string.saver_face_lanterns),
                () -> saverFace, chosen -> {
                    saverFace = chosen;
                    put(Config.SAVER_FACE_KEY, saverFace);
                });
        saverList(R.string.saver_palette_label, R.string.saver_palette_hint, Saver.PALETTES,
                names(R.string.saver_palette_night, R.string.saver_palette_emerald, R.string.saver_palette_cream),
                () -> saverPalette, chosen -> {
                    saverPalette = chosen;
                    put(Config.SAVER_PALETTE_KEY, saverPalette);
                });
        toggle(SAVER, 3, getString(R.string.saver_rotate_label), getString(R.string.saver_rotate_hint),
                () -> saverRotate, () -> {
            saverRotate = !saverRotate;
            choices.edit().putBoolean(Config.SAVER_ROTATE_KEY, saverRotate).apply();
            changed();
        });
        action(SAVER, 3, null, getString(R.string.saver_preview_hint), () -> getString(R.string.saver_preview),
                () -> startActivity(new Intent(this, SaverPreviewActivity.class)));
    }

    /** A screensaver card: OK opens the list, OK on a row saves and closes it; focus stays on the card. */
    private void saverList(int nameRes, int hintRes, String[] values, String[] labels, Supplier<String> current,
                           Consumer<String> save) {
        action(SAVER, 3, getString(nameRes), getString(hintRes), () -> labels[indexIn(values, current.get())],
                () -> new AlertDialog.Builder(this)
                        .setTitle(nameRes)
                        .setSingleChoiceItems(DialogRows.of(this, labels, true), indexIn(values, current.get()),
                                (dialog, which) -> {
                                    save.accept(values[which]);
                                    dialog.dismiss();
                                    changed();
                                })
                        .show()).list = true;
    }

    /** The remote's keys and the buttons that are not preferences. */
    private void buildSystem() {
        picker(SYSTEM, 6, R.string.key_filter_label, getString(R.string.key_filter_hint),
                names(R.string.key_filter_on, R.string.key_filter_home, R.string.key_filter_off),
                () -> indexIn(KeyFilter.ALL, keyFilter), i -> {
                    keyFilter = KeyFilter.ALL[i];
                    // The viewer's choice, like the text size: a theme push does not clear it. The key service listens.
                    put(Config.KEY_FILTER_KEY, keyFilter);
                });
        toggle(SYSTEM, 3, getString(R.string.follow_theme), getString(R.string.follow_theme_hint),
                () -> !hasOnTvChoices(), () -> {
            if (!hasOnTvChoices()) return;
            choices.edit().remove("columns").remove("animations").remove("advanced_effects")
                    .remove(Config.WALLPAPER_MODE_KEY).remove(Config.BACKGROUND_COLOR_KEY).apply();
            Config current = Config.load(this);
            columns = current.columns;
            animations = current.animations;
            advancedEffects = current.animations && current.advancedEffects;
            wallMode = current.wallpaperMode;
            backgroundColor = current.backgroundColor;
            changed();
        });
        action(SYSTEM, 3, null, getString(R.string.home_settings_help), () -> getString(R.string.home_settings), () -> {
            Toast.makeText(this, R.string.home_settings_help, Toast.LENGTH_LONG).show();
            open(new Intent(Settings.ACTION_HOME_SETTINGS));
        });
        action(SYSTEM, 3, null, getString(R.string.tv_settings_hint), () -> getString(R.string.tv_settings),
                () -> open(new Intent(Settings.ACTION_SETTINGS)));
        // Check for updates: the online build asks GitHub off the main thread (ReleaseCheck); the offline build has no
        // network, so the tile only tells where the releases live. Same answer shape on both builds.
        Tile update = action(SYSTEM, 3,
                getString(R.string.version_label, UpdateRules.displayVersion(UpdatePrefs.installedName(this))),
                getString(R.string.check_updates_hint), null, this::checkUpdates);
        updateChoice = update.value;
        updateChoice.setText(R.string.check_updates);
        if (ReleaseCheck.available()) {
            SharedPreferences prefs = UpdatePrefs.of(this);
            toggle(SYSTEM, 3, getString(R.string.update_auto), getString(R.string.update_auto_hint),
                    () -> prefs.getBoolean(UpdatePrefs.AUTO, true), () -> {
                prefs.edit().putBoolean(UpdatePrefs.AUTO, !prefs.getBoolean(UpdatePrefs.AUTO, true)).apply();
                changed();
            });
        }
        action(SYSTEM, 3, null, getString(R.string.licenses_hint), () -> getString(R.string.licenses), this::showLicenses);
    }

    /** The licence texts shipped in assets/licenses, in one page the arrows scroll. */
    private void showLicenses() {
        StringBuilder all = new StringBuilder();
        String[] files = {"NOTICE.md", "LICENSE", "FONT-LICENSE-OFL.txt", "FONT-LICENSE-IBMPLEXSANSARABIC-OFL.txt",
                "FONT-LICENSE-ANTONIO-OFL.txt", "LICENSE-APACHE-2.0.txt"};
        for (String name : files) {
            try (InputStream in = getAssets().open("licenses/" + name);
                    Scanner text = new Scanner(in, "UTF-8").useDelimiter("\\A")) {
                all.append("———— ").append(name).append(" ————\n\n").append(text.next()).append("\n\n");
            } catch (IOException e) {
                Log.w("tvhome", "licence text missing: " + name, e);
            }
        }
        TextView body = new TextView(this);
        body.setText(all);
        body.setTextSize(13);
        body.setTextDirection(View.TEXT_DIRECTION_LTR);
        body.setPadding(dp(24), dp(12), dp(24), dp(12));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(body);
        scroll.setFocusable(true);
        new AlertDialog.Builder(this).setTitle(R.string.licenses).setView(scroll)
                .setPositiveButton(android.R.string.ok, null).show();
        scroll.requestFocus();
    }

    // ---- tiles -----------------------------------------------------------------------------------

    private Tile tile(int section, int span, String name, String hint, int heightDp) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14), dp(10), dp(14), dp(10));
        box.setMinimumHeight(dp(heightDp));
        box.setBackgroundResource(R.drawable.settings_tile_bg);
        focusable(box);
        Tile t = new Tile(span, box);
        t.hint = hint;
        if (name != null) {
            t.name = text(18, plain, SOFT);
            t.name.setText(name);
            t.name.setTextColor(onFocus(SOFT));
            t.name.setDuplicateParentStateEnabled(true);
            box.addView(t.name, match(ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        box.setOnClickListener(v -> {
            if (t.count == 0) return;
            if (open == t) commit();
            else openPicker(t);
        });
        sections.get(section).add(t);
        return t;
    }

    private TextView valueLine() {
        TextView v = text(19, medium, PAPER);
        v.setTextColor(onFocus(PAPER));
        v.setDuplicateParentStateEnabled(true);
        return v;
    }

    private Tile picker(int section, int span, int nameRes, String hint, String[] labels, IntSupplier current, IntConsumer save) {
        return picker(section, span, nameRes, hint, labels.length, i -> labels[i], current, null, save);
    }

    /** {@code other} words a saved value that is none of the listed ones (it can come from config.json). */
    private Tile picker(int section, int span, int nameRes, String hint, int count, IntFunction<String> label,
                        IntSupplier current, Supplier<String> other, IntConsumer save) {
        Tile t = tile(section, span, getString(nameRes), hint, TILE_DP);
        t.value = valueLine();
        t.view.addView(t.value, match(ViewGroup.LayoutParams.WRAP_CONTENT));
        t.count = count;
        t.current = current;
        t.save = i -> {
            save.accept(i);
            changed();
        };
        t.show = i -> {
            String words = i >= 0 ? label.apply(i) : other != null ? other.get() : "";
            t.value.setText(open == t ? "‹  " + words + "  ›" : words);
        };
        return t;
    }

    private Tile action(int section, int span, String name, String hint, Supplier<String> value, Runnable click) {
        Tile t = tile(section, span, name, hint, TILE_DP);
        t.value = valueLine();
        t.view.addView(t.value, match(ViewGroup.LayoutParams.WRAP_CONTENT));
        t.view.setOnClickListener(v -> click.run());
        if (value != null) t.bind = () -> t.value.setText(value.get());
        return t;
    }

    private void toggle(int section, int span, String name, String hint, Supplier<Boolean> on, Runnable flip) {
        Tile t = tile(section, span, name, hint, TILE_DP);
        TextView word = valueLine();
        SwitchMark mark = new SwitchMark(this, rtl);
        mark.setDuplicateParentStateEnabled(true);
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setDuplicateParentStateEnabled(true);
        line.setAddStatesFromChildren(false);
        LinearLayout.LayoutParams wordParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        LinearLayout.LayoutParams markParams = new LinearLayout.LayoutParams(dp(46), dp(26));
        if (rtl) {
            line.addView(mark, markParams);
            line.addView(word, wordParams);
        } else {
            line.addView(word, wordParams);
            line.addView(mark, markParams);
        }
        t.view.addView(line, match(ViewGroup.LayoutParams.WRAP_CONTENT));
        t.view.setOnClickListener(v -> flip.run());
        t.bind = () -> {
            word.setText(on.get() ? R.string.on : R.string.off);
            mark.set(on.get());
        };
    }

    /** The wallpaper sets as pictures, on a full row; the chosen (or previewed) one has a cream edge and a tick. */
    private void wallpaperTile() {
        Tile t = tile(LOOK, SettingsNav.COLUMNS, getString(R.string.wallpapers_label), getString(R.string.wallpapers_hint), TALL_DP);
        int[] wallNames = {R.string.wallpapers_homelab, R.string.wallpapers_serene, R.string.wallpapers_kids,
                R.string.wallpapers_islamic};
        FrameLayout[] frames = new FrameLayout[WALL_SETS.length];
        TextView[] ticks = new TextView[WALL_SETS.length];
        LinearLayout line = new LinearLayout(this);
        line.setDuplicateParentStateEnabled(true);
        for (int i = 0; i < WALL_SETS.length; i++) {
            FrameLayout frame = new FrameLayout(this);
            ImageView thumb = new ImageView(this);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumb.setBackgroundColor(0x33FFFFFF);
            frame.addView(thumb, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            thumbViews.add(thumb);
            TextView name = text(14, medium, 0xFFFFFFFF);
            name.setText(wallNames[i]);
            name.setShadowLayer(6f, 0f, 1f, 0xFF000000);
            name.setPadding(dp(8), dp(16), dp(8), dp(4));
            // A dark foot under the label, so it reads over pale pictures.
            name.setBackground(new GradientDrawable(
                    GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xD9000000, 0x00000000}));
            frame.addView(name, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
            TextView tick = text(14, medium, INK);
            tick.setText("✓");
            tick.setGravity(Gravity.CENTER);
            tick.setBackground(rounded(CREAM, 0, 0, 12));
            FrameLayout.LayoutParams tickParams = new FrameLayout.LayoutParams(dp(24), dp(24),
                    Gravity.TOP | (rtl ? Gravity.LEFT : Gravity.RIGHT));
            tickParams.setMargins(dp(8), dp(8), dp(8), 0);
            frame.addView(tick, tickParams);
            frame.setClipToOutline(true);
            frame.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 14 * density);
                }
            });
            frames[i] = frame;
            ticks[i] = tick;
        }
        for (int i = 0; i < frames.length; i++) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(THUMB_H_DP), 1f);
            p.leftMargin = p.rightMargin = dp(4);
            line.addView(frames[rtl ? frames.length - 1 - i : i], p);
        }
        LinearLayout.LayoutParams lineParams = match(ViewGroup.LayoutParams.WRAP_CONTENT);
        lineParams.topMargin = dp(6);
        t.view.addView(line, lineParams);
        t.count = WALL_SETS.length;
        t.current = () -> indexIn(WALL_SETS, wallMode);
        t.save = i -> {
            wallMode = WALL_SETS[i];
            put(Config.WALLPAPER_MODE_KEY, wallMode);
            changed();
        };
        t.show = i -> {
            for (int k = 0; k < frames.length; k++) {
                // Ink around cream, so the edge is seen on the cream of a focused tile too.
                frames[k].setForeground(k == i ? new android.graphics.drawable.LayerDrawable(
                        new android.graphics.drawable.Drawable[]{rounded(0, INK, 5, 14), rounded(0, CREAM, 3, 14)}) : null);
                ticks[k].setVisibility(k == i ? View.VISIBLE : View.GONE);
            }
        };
    }

    /** A list, not a row: every translated language by its own name; the dialog scrolls. */
    private void languageTile() {
        action(LOOK, 3, getString(R.string.language_label), getString(R.string.language_hint),
                () -> languageName(language), this::chooseLanguage).list = true;
    }

    /** The row of the language list: "system" first, then {@link Language#CODES} in the same order. */
    private static final int[] LANGUAGE_NAMES = {R.string.language_arabic, R.string.language_english,
            R.string.language_catalan, R.string.language_german, R.string.language_spanish, R.string.language_french,
            R.string.language_indonesian, R.string.language_polish, R.string.language_portuguese,
            R.string.language_russian, R.string.language_serbian, R.string.language_thai, R.string.language_turkish,
            R.string.language_urdu, R.string.language_chinese_simplified, R.string.language_chinese_traditional};

    private String languageName(String code) {
        int i = indexIn(Language.CODES, code);
        return getString(i < 0 ? R.string.language_system : LANGUAGE_NAMES[i]);
    }

    private void chooseLanguage() {
        String[] rows = new String[Language.CODES.length + 1];
        rows[0] = getString(R.string.language_system);
        for (int i = 0; i < Language.CODES.length; i++) rows[i + 1] = getString(LANGUAGE_NAMES[i]);
        new AlertDialog.Builder(this)
                .setTitle(R.string.language_label)
                .setSingleChoiceItems(DialogRows.of(this, rows, true), indexIn(Language.CODES, language) + 1, (dialog, which) -> {
                    dialog.dismiss();
                    setLanguage(which == 0 ? "system" : Language.CODES[which - 1]);
                    refresh();
                })
                .show();
    }

    private void colourTile() {
        Tile t = tile(LOOK, 3, getString(R.string.plain_colour_label), getString(R.string.plain_colour_hint), TILE_DP);
        String[] colourNames = getResources().getStringArray(R.array.plain_colour_names);
        View[] dots = new View[Wallpapers.PLAIN_COLOURS.length];
        LinearLayout line = new LinearLayout(this);
        for (int i = 0; i < dots.length; i++) dots[i] = new View(this);
        for (int i = 0; i < dots.length; i++) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(32), dp(32));
            p.leftMargin = p.rightMargin = dp(4);
            line.addView(dots[rtl ? dots.length - 1 - i : i], p);
        }
        line.setGravity(side());
        LinearLayout.LayoutParams lineParams = match(ViewGroup.LayoutParams.WRAP_CONTENT);
        lineParams.topMargin = dp(10);
        t.view.addView(line, lineParams);
        t.count = dots.length;
        t.current = () -> {
            if (!Wallpapers.PLAIN.equals(wallMode)) return -1;
            for (int i = 0; i < dots.length; i++) {
                if ((Wallpapers.PLAIN_COLOURS[i] & 0xFFFFFF) == (backgroundColor & 0xFFFFFF)) return i;
            }
            return -1;
        };
        t.save = i -> {
            wallMode = Wallpapers.PLAIN;
            backgroundColor = Wallpapers.PLAIN_COLOURS[i];
            choices.edit().putString(Config.WALLPAPER_MODE_KEY, Wallpapers.PLAIN)
                    .putInt(Config.BACKGROUND_COLOR_KEY, backgroundColor).apply();
            changed();
        };
        t.show = i -> {
            for (int k = 0; k < dots.length; k++) {
                GradientDrawable ring = rounded(Wallpapers.PLAIN_COLOURS[k], k == i ? 0xFF5FD9B0 : 0x80FFFFFF, k == i ? 5 : 1, 16);
                dots[k].setBackground(ring);
                dots[k].setContentDescription(colourNames[k]);
            }
        };
    }

    /** Puts the tiles of each section into rows of six columns and builds the navigation model from the same spans. */
    private void buildGrid() {
        int[][] spans = new int[SECTIONS][];
        for (int s = 0; s < SECTIONS; s++) {
            spans[s] = new int[sections.get(s).size()];
            for (int i = 0; i < spans[s].length; i++) spans[s][i] = sections.get(s).get(i).span;
        }
        nav = new SettingsNav(spans, rtl);
        addCues();
        for (int s = 0; s < SECTIONS; s++) {
            LinearLayout section = new LinearLayout(this);
            section.setOrientation(LinearLayout.VERTICAL);
            for (int[] row : nav.rows(s)) {
                LinearLayout line = new LinearLayout(this);
                line.setBaselineAligned(false);
                int used = 0;
                for (int i = 0; i < row.length; i++) used += spans[s][row[i]];
                List<View> views = new ArrayList<>();
                List<Integer> widths = new ArrayList<>();
                for (int index : row) {
                    views.add(sections.get(s).get(index).view);
                    widths.add(spans[s][index]);
                }
                if (used < SettingsNav.COLUMNS) {
                    views.add(new View(this));
                    widths.add(SettingsNav.COLUMNS - used);
                }
                for (int i = 0; i < views.size(); i++) {
                    int k = rtl ? views.size() - 1 - i : i;
                    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT,
                            widths.get(k));
                    p.leftMargin = p.rightMargin = dp(GAP_DP) / 2;
                    line.addView(views.get(k), p);
                }
                LinearLayout.LayoutParams lineParams = match(ViewGroup.LayoutParams.WRAP_CONTENT);
                lineParams.bottomMargin = dp(GAP_DP);
                section.addView(line, lineParams);
            }
            sectionViews.add(section);
        }
    }

    /**
     * The update tile's check. Reads GitHub on a worker thread and answers back on the main one; a check that takes
     * about 15 s is dropped as timed out, so a TV without the network never sits on "Checking" forever. Only one check
     * runs at a time; tapping again while it runs does nothing.
     */
    private void checkUpdates() {
        if (updateChecking) return;
        if (!ReleaseCheck.available()) {
            Toast.makeText(this, R.string.update_offline_info, Toast.LENGTH_LONG).show();
            open(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/techdev-lab/homelab-launcher/releases")));
            return;
        }
        updateChecking = true;
        final int request = ++updateRequest;
        updateStartedAt = SystemClock.uptimeMillis();
        updateChoice.setText(R.string.update_checking);
        final String current = UpdatePrefs.installedName(this);
        new Thread(() -> {
            final String tag = ReleaseCheck.latestTag();
            mainHandler.post(() -> {
                if (!updateChecking || request != updateRequest) return;   // left the screen, timed out or stale
                updateChecking = false;
                if (tag == null) {
                    updateChoice.setText(R.string.check_updates);
                    Toast.makeText(this, R.string.update_none, Toast.LENGTH_LONG).show();
                    return;
                }
                if (UpdateRules.isNewer(tag, current)) {
                    updateChoice.setText(getString(R.string.update_found, tag));
                    Updater.open(this);
                } else {
                    updateChoice.setText(R.string.check_updates);
                    Toast.makeText(this, R.string.update_current, Toast.LENGTH_LONG).show();
                }
            });
        }, "TvHome.Release").start();
        updateTimeout = () -> {
            if (updateChecking && request == updateRequest
                    && SystemClock.uptimeMillis() - updateStartedAt >= 15_000L) {
                updateChecking = false;
                updateChoice.setText(R.string.check_updates);
                Toast.makeText(this, R.string.update_timeout, Toast.LENGTH_LONG).show();
            }
        };
        mainHandler.postDelayed(updateTimeout, 16_000L);
    }

    @Override
    protected void onStop() {
        // Leaving the screen abandons a running check: nothing may open or toast later.
        if (updateChecking) {
            updateChecking = false;
            updateRequest++;
            updateChoice.setText(R.string.check_updates);
            mainHandler.removeCallbacks(updateTimeout);
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        // A check still running posts nothing back after the screen is gone, and its timeout callback is dropped.
        updateChecking = false;
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    // ---- navigation ------------------------------------------------------------------------------

    /** Every arrow is answered by the model; an open tile takes the keys until OK or Back. */
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        int code = event.getKeyCode(), dir = direction(code);
        boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
        if (open != null) {
            if (dir >= 0) {
                if (down) {
                    // Up and Down step through the values as well.
                    int as = dir == SettingsNav.UP ? (rtl ? SettingsNav.RIGHT : SettingsNav.LEFT)
                            : dir == SettingsNav.DOWN ? (rtl ? SettingsNav.LEFT : SettingsNav.RIGHT) : dir;
                    preview = SettingsNav.step(preview, open.count, as, rtl);
                    open.show.accept(preview);
                }
                return true;
            }
            if (code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_ESCAPE) {
                if (!down) closePicker();
                return true;
            }
            if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                    || code == KeyEvent.KEYCODE_NUMPAD_ENTER) {
                if (down) {
                    if (event.getRepeatCount() == 0) okDown = true;
                } else if (okDown) {
                    commit();
                }
                return true;
            }
        } else if (dir >= 0) {
            SettingsNav.Spot from = spotOf(getCurrentFocus());
            if (from != null) {
                if (down) focus(nav.move(from, dir));
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private static int direction(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_UP: return SettingsNav.UP;
            case KeyEvent.KEYCODE_DPAD_DOWN: return SettingsNav.DOWN;
            case KeyEvent.KEYCODE_DPAD_LEFT: return SettingsNav.LEFT;
            case KeyEvent.KEYCODE_DPAD_RIGHT: return SettingsNav.RIGHT;
            default: return -1;
        }
    }

    private SettingsNav.Spot spotOf(View v) {
        int rail = railItems.indexOf(v);
        if (rail >= 0) return new SettingsNav.Spot(rail, SettingsNav.RAIL);
        if (activeSection < 0) return null;
        List<Tile> tiles = sections.get(activeSection);
        for (int i = 0; i < tiles.size(); i++) {
            if (tiles.get(i).view == v) return new SettingsNav.Spot(activeSection, i);
        }
        return null;
    }

    private void focus(SettingsNav.Spot spot) {
        View target = spot.tile == SettingsNav.RAIL ? railItems.get(spot.section)
                : sections.get(spot.section).get(spot.tile).view;
        target.requestFocus();
    }

    private void openPicker(Tile t) {
        closePicker();
        open = t;
        preview = t.current.getAsInt();   // -1: the saved value is none of the listed ones
        okDown = false;
        t.show.accept(preview);
        explainLine.setText(R.string.settings_choosing);
    }

    private void commit() {
        Tile t = open;
        int chosen = preview;
        closePicker();
        if (SettingsNav.saves(t.current.getAsInt(), chosen)) t.save.accept(chosen);
    }

    /** Leaves the open tile showing the saved value again. */
    private void closePicker() {
        Tile t = open;
        if (t == null) return;
        open = null;
        t.show.accept(t.current.getAsInt());
        explainLine.setText(t.hint);
    }

    /** Shows one section; only the showing one is attached to the screen. */
    private void showSection(int section) {
        if (section == activeSection) return;
        activeSection = section;
        sectionHost.removeAllViews();
        sectionHost.addView(sectionViews.get(section), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        for (int i = 0; i < SECTIONS; i++) railItems.get(i).setSelected(i == section);
        sectionTitle.setText(sectionTitles[section]);
        topRow = 0;
        sectionScroll.scrollTo(0, 0);
    }

    /** A line under every picker and list tile; it keeps its room while hidden, so focus does not move the rows. */
    private void addCues() {
        for (List<Tile> section : sections) {
            for (Tile t : section) {
                if (t.count == 0 && !t.list) continue;
                t.cue = text(13, medium, PAPER);
                t.cue.setText(t.list ? "OK" : "\u2039 \u203A  OK");
                t.cue.setTextColor(onFocus(PAPER));
                t.cue.setDuplicateParentStateEnabled(true);
                t.cue.setVisibility(View.INVISIBLE);
                t.view.addView(t.cue, match(ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        }
    }

    private void focusMoved(View newFocus) {
        if (newFocus == null) return;
        for (List<Tile> section : sections) {
            for (Tile t : section) {
                if (t.cue != null) t.cue.setVisibility(t.view == newFocus ? View.VISIBLE : View.INVISIBLE);
            }
        }
        if (open != null && open.view != newFocus) closePicker();
        int rail = railItems.indexOf(newFocus);
        if (rail >= 0) {
            showSection(rail);
            explainLine.setText(sectionHints[rail]);
        }
        SettingsNav.Spot spot = spotOf(newFocus);
        if (spot != null && spot.tile >= 0) {
            nav.remember(spot.section, spot.tile);
            explainLine.setText(sections.get(spot.section).get(spot.tile).hint);
        }
        alignRows(newFocus);
    }

    /**
     * Scrolls the visible section by whole rows: the focused row decides the first row shown, the scroll area is cut right
     * under the last row that fits whole, and the arrows above and under the card say on which side there are more rows (RowWindow).
     */
    private void alignRows(View focus) {
        if (activeSection < 0) return;
        if (activeSection >= sectionViews.size()) return;
        LinearLayout section = sectionViews.get(activeSection);
        int height = sectionScroll.getHeight();
        if (height == 0 || section.getHeight() == 0) return;
        List<View> shown = new ArrayList<>();
        for (int i = 0; i < section.getChildCount(); i++) {
            if (section.getChildAt(i).getVisibility() == View.VISIBLE) shown.add(section.getChildAt(i));
        }
        int n = shown.size();
        if (n == 0) return;
        int[] tops = new int[n], bottoms = new int[n];
        for (int i = 0; i < n; i++) {
            tops[i] = shown.get(i).getTop();
            bottoms[i] = shown.get(i).getBottom();
        }
        int margin = dp(ROW_MARGIN_DP), usable = height - 2 * margin;
        int focused = topRow;
        View row = focus;
        while (row != null && row.getParent() != section) row = row.getParent() instanceof View ? (View) row.getParent() : null;
        if (row != null && shown.indexOf(row) >= 0) focused = shown.indexOf(row);
        boolean scrolls = RowWindow.scrolls(tops, bottoms, usable);
        int padBottom = 0, target = 0, last = n - 1;
        if (scrolls) {
            topRow = RowWindow.top(tops, bottoms, usable, topRow, focused);
            last = RowWindow.last(tops, bottoms, usable, topRow);
            padBottom = Math.max(0, height - (bottoms[last] - tops[topRow]) - 2 * margin);
            target = tops[topRow];
        } else {
            topRow = 0;
        }
        if (sectionScroll.getPaddingBottom() != padBottom) sectionScroll.setPadding(0, 0, 0, padBottom);
        if (sectionScroll.getScrollY() != target) {
            if (animations) sectionScroll.smoothScrollTo(0, target);
            else sectionScroll.scrollTo(0, target);
        }
        // One mark for rows hidden above, one for rows hidden below.
        showMore(moreAbove, scrolls && topRow > 0);
        showMore(moreMark, scrolls && last < n - 1);
    }

    /** Shows or hides a "more rows" mark. A slow nudge draws the eye to it; it stays still when motion is turned off. */
    private void showMore(ImageView mark, boolean more) {
        mark.setVisibility(more ? View.VISIBLE : View.INVISIBLE);
        if (!more || !animations) {
            mark.clearAnimation();
        } else if (mark.getAnimation() == null) {
            float step = 2 * getResources().getDisplayMetrics().density;
            android.view.animation.TranslateAnimation nudge =
                    new android.view.animation.TranslateAnimation(0, 0, -step, step);
            nudge.setDuration(700);
            nudge.setRepeatMode(android.view.animation.Animation.REVERSE);
            nudge.setRepeatCount(android.view.animation.Animation.INFINITE);
            mark.startAnimation(nudge);
        }
    }

    // ---- building blocks -------------------------------------------------------------------------

    private int side() {
        return rtl ? Gravity.RIGHT : Gravity.LEFT;
    }

    private TextView text(int sp, Typeface face, int colour) {
        TextView v = new TextView(this);
        v.setTextSize(sp);
        v.setTypeface(face);
        v.setTextColor(colour);
        v.setGravity(side() | Gravity.CENTER_VERTICAL);
        return v;
    }

    /** {@code normal}, turning to ink when the parent has the cream focus. */
    private static ColorStateList onFocus(int normal) {
        return new ColorStateList(new int[][]{{android.R.attr.state_focused}, {}}, new int[]{INK, normal});
    }

    private static void focusable(View v) {
        v.setFocusable(true);
        v.setClickable(true);
        v.setDefaultFocusHighlightEnabled(false);
    }

    private static LinearLayout.LayoutParams match(int height) {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height);
    }

    private GradientDrawable rounded(int fill, int stroke, int strokeDp, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(radiusDp * density);
        if (strokeDp > 0) d.setStroke(Math.round(strokeDp * density), stroke);
        return d;
    }

    private int dp(int value) {
        return Math.round(value * density);
    }

    private String[] names(int... ids) {
        String[] out = new String[ids.length];
        for (int i = 0; i < ids.length; i++) out[i] = getString(ids[i]);
        return out;
    }

    private void put(String key, String value) {
        choices.edit().putString(key, value).apply();
    }

    private String alertLabel(int minutes) {
        return minutes == 0 ? getString(R.string.prayer_alert_off) : getString(R.string.prayer_alert_minutes, minutes);
    }

    private static String signed(int days) {
        return days > 0 ? "+" + days : String.valueOf(days);
    }

    private static int indexIn(String[] values, String value) {
        for (int i = 0; i < values.length; i++) if (values[i].equals(value)) return i;
        return -1;
    }

    private static int indexIn(int[] values, int value) {
        for (int i = 0; i < values.length; i++) if (values[i] == value) return i;
        return -1;
    }

    /** The drawn on/off switch: the knob sits at the end of the reading direction when on. */
    private static final class SwitchMark extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean rtl;
        private boolean on;

        SwitchMark(Context context, boolean rtl) {
            super(context);
            this.rtl = rtl;
        }

        void set(boolean value) {
            on = value;
            invalidate();
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), r = h / 2f;
            boolean lit = false;
            for (int state : getDrawableState()) lit |= state == android.R.attr.state_focused;
            paint.setColor(on ? 0xFF5FD9B0 : lit ? 0x591B1A3F : 0x59FFFFFF);
            canvas.drawRoundRect(0, 0, w, h, r, r, paint);
            paint.setColor(on ? INK : PAPER);
            canvas.drawCircle(on != rtl ? w - r : r, r, r * 0.74f, paint);
        }
    }

    // ---- wallpaper thumbnails --------------------------------------------------------------------

    /** Decodes the first picture of each set a few times smaller than it is, off the UI thread, once per process. */
    private void loadThumbnails() {
        final int width = dp(THUMB_W_DP);
        for (int i = 0; i < WALL_SETS.length; i++) thumbViews.get(i).setImageBitmap(THUMBS[i]);
        new Thread(() -> {
            for (int i = 0; i < WALL_SETS.length; i++) {
                final int index = i;
                if (THUMBS[index] != null) continue;
                final Bitmap bitmap = thumbnail(WALL_SETS[index], width);
                if (bitmap == null) continue;
                mainHandler.post(() -> {
                    THUMBS[index] = bitmap;
                    if (!isDestroyed()) thumbViews.get(index).setImageBitmap(bitmap);
                });
            }
        }, "settings-thumbnails").start();
    }

    private Bitmap thumbnail(String set, int targetWidth) {
        try {
            String dir = Wallpapers.DIR_NAME + "/" + set;
            String[] names = getAssets().list(dir);
            if (names == null) return null;
            Arrays.sort(names);
            String first = null;
            for (String name : names) {
                if (Wallpapers.accepted(name, 1)) {
                    first = name;
                    break;
                }
            }
            if (first == null) return null;
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = getAssets().open(dir + "/" + first)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= targetWidth) sample *= 2;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            try (InputStream in = getAssets().open(dir + "/" + first)) {
                return BitmapFactory.decodeStream(in, null, options);
            }
        } catch (IOException | RuntimeException e) {
            return null;   // the chip stays the plain one
        }
    }

    // ---- saving ----------------------------------------------------------------------------------

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if ((requestCode == CLUBS_REQUEST || requestCode == HIDDEN_APPS_REQUEST) && resultCode == RESULT_OK) changed();
    }

    /**
     * The launcher's language. Saved for the launcher (it wins over config.json) and handed to Android as the app's
     * own language, which also restarts this screen in it. "system" clears both and follows the TV again.
     */
    private void setLanguage(String tag) {
        if (tag.equals(language)) return;
        language = tag;
        choices.edit().putString(Config.LANGUAGE_KEY, tag).apply();
        SettingsRevision.bump(choices);
        setResult(RESULT_OK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            LocaleManager manager = getSystemService(LocaleManager.class);
            if (manager != null) {
                manager.setApplicationLocales("system".equals(tag) ? LocaleList.getEmptyLocaleList()
                        : LocaleList.forLanguageTags(tag));
                return;
            }
        }
        recreate();
    }

    private void setMotion(String motion) {
        if (motion.equals(motion())) return;
        if (MOTION_LIVELY.equals(motion)) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.motion_lively)
                    .setMessage(R.string.advanced_effects_warning)
                    .setPositiveButton(R.string.enable, (dialog, which) -> saveMotion(true, true))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } else {
            saveMotion(MOTION_CALM.equals(motion), false);
        }
    }

    private void saveMotion(boolean on, boolean lively) {
        animations = on;
        advancedEffects = on && lively;
        choices.edit().putBoolean("animations", animations).putBoolean("advanced_effects", advancedEffects).apply();
        changed();
    }

    private String motion() {
        if (!animations) return MOTION_OFF;
        return advancedEffects ? MOTION_LIVELY : MOTION_CALM;
    }

    private void changed() {
        // Home also rebuilds from this counter, because leaving with the Home key loses the result below.
        SettingsRevision.bump(choices);
        setResult(RESULT_OK);
        refresh();
        alignRows(getCurrentFocus());   // turning motion off stops the arrows' nudge at once
    }

    /** Draws every tile from the values in force. */
    private void refresh() {
        loaded = Config.load(this);   // once for all the tiles that read it
        for (List<Tile> section : sections) {
            for (Tile t : section) {
                if (t.bind != null) t.bind.run();
                if (t.show != null) t.show.accept(open == t ? preview : t.current.getAsInt());
            }
        }
    }

    private boolean arabicScreen() {
        return "ar".equals(getResources().getConfiguration().getLocales().get(0).getLanguage());
    }

    private String cityLabel() {
        String name = loaded.interests.city(arabicScreen());
        if (!name.isEmpty()) return name;
        return getString(Interests.validPlace(loaded.interests.prayerLat, loaded.interests.prayerLng)
                ? R.string.city_from_config : R.string.city_none);
    }

    /** Region first, then city; the last row goes back to the place in config.json. */
    private void chooseRegion() {
        String[] regions = getResources().getStringArray(R.array.region_names);
        String[] rows = new String[regions.length + 1];
        rows[regions.length] = getString(R.string.city_use_config);
        System.arraycopy(regions, 0, rows, 0, regions.length);
        new AlertDialog.Builder(this)
                .setTitle(R.string.city_label)
                .setAdapter(DialogRows.of(this, rows, false), (dialog, which) -> {
                    if (which < regions.length) {
                        chooseCity(Cities.REGIONS[which], rows[which]);
                        return;
                    }
                    choices.edit().remove(Config.PRAYER_PLACE_KEY).remove(Config.PRAYER_PLACE_CONFIG_KEY).apply();
                    changed();
                })
                .show();
    }

    private void chooseCity(String region, String title) {
        boolean arabic = arabicScreen();
        List<Cities.City> list = Cities.in(Config.cities(this), region, arabic);
        String current = choices.getString(Config.PRAYER_PLACE_KEY, "");
        String[] names = new String[list.size()];
        int at = -1;
        for (int i = 0; i < names.length; i++) {
            names[i] = list.get(i).label(arabic);
            if (list.get(i).id().equals(current)) at = i;
        }
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setSingleChoiceItems(DialogRows.of(this, names, true), at, (dialog, which) -> {
                    Cities.City city = list.get(which);
                    choices.edit().putString(Config.PRAYER_PLACE_KEY, city.id())
                            .putString(Config.PRAYER_PLACE_CONFIG_KEY, Config.configPlace(this)).apply();
                    dialog.dismiss();
                    changed();
                })
                .show();
    }

    private void chooseHomeLook(String[] looks) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.home_look_label)
                .setSingleChoiceItems(DialogRows.of(this, looks, true), indexIn(HomeLook.ALL, homeLook), (dialog, which) -> {
                    homeLook = HomeLook.ALL[which];
                    put(Config.HOME_LOOK_KEY, homeLook);
                    dialog.dismiss();
                    changed();
                })
                .show();
    }

    /** The list of methods in Prayer.METHODS order; OK on one saves it and closes the list. */
    private void choosePrayerMethod() {
        String[] methods = getResources().getStringArray(R.array.prayer_method_names);
        String[] names = new String[methods.length + 1];
        names[0] = getString(R.string.prayer_method_auto);
        System.arraycopy(methods, 0, names, 1, methods.length);
        int at = loaded.interests.methodAuto ? 0 : methodIndex(loaded.interests.prayerMethodKey) + 1;
        new AlertDialog.Builder(this)
                .setTitle(R.string.prayer_method_label)
                .setSingleChoiceItems(DialogRows.of(this, names, true), at, (dialog, which) -> {
                    put(Config.PRAYER_METHOD_KEY, which == 0 ? Prayer.AUTO : Prayer.METHODS[which - 1].key);
                    dialog.dismiss();
                    changed();
                })
                .show();
    }

    private String startDate(LocalDate d) {
        return Hijri.gregorian(getResources().getConfiguration().getLocales().get(0), "yMMMEEEd")
                .format(d);
    }

    private String ramadanLabel() {
        RamadanSeason season = RamadanNow.season(loaded.interests);
        boolean picked = !season.start.equals(season.computedStart);
        return getString(picked ? R.string.ramadan_start_picked : R.string.ramadan_start_auto, startDate(season.start));
    }

    /**
     * Remote only: Left and Right step through Automatic and the computed date -2 to +2, OK saves, Back leaves.
     * The pick is stored with its Hijri year, so it expires with that Ramadan.
     */
    private void chooseRamadanStart() {
        RamadanSeason season = RamadanNow.season(Config.load(this).interests);
        String[] values = new String[2 * RamadanSeason.PICK_RANGE + 2];
        String[] labels = new String[values.length];
        labels[0] = getString(R.string.ramadan_start_auto, startDate(season.computedStart));
        int[] at = {0};
        for (int i = 1; i < values.length; i++) {
            LocalDate d = season.computedStart.plusDays(i - 1 - RamadanSeason.PICK_RANGE);
            values[i] = d.toString();
            labels[i] = startDate(d);
            if (!season.start.equals(season.computedStart) && d.equals(season.start)) at[0] = i;
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.ramadan_start_label)
                .setMessage(labels[at[0]])
                .create();
        // OK must have been pressed inside the dialog: the release of the press that opened it saves nothing.
        boolean[] pressed = {false};
        dialog.setOnKeyListener((d, keyCode, event) -> {
            boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
            if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
                if (down) {
                    int step = (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) == rtl ? -1 : 1;
                    at[0] = Math.max(0, Math.min(values.length - 1, at[0] + step));
                    dialog.setMessage(labels[at[0]]);
                }
                return true;
            }
            if (keyCode != KeyEvent.KEYCODE_DPAD_CENTER && keyCode != KeyEvent.KEYCODE_ENTER
                    && keyCode != KeyEvent.KEYCODE_NUMPAD_ENTER) return false;
            if (down) {
                if (event.getRepeatCount() == 0) pressed[0] = true;
            } else if (pressed[0]) {
                if (values[at[0]] == null) {
                    choices.edit().remove(Config.RAMADAN_START_KEY).remove(Config.RAMADAN_START_YEAR_KEY).apply();
                } else {
                    choices.edit().putString(Config.RAMADAN_START_KEY, values[at[0]])
                            .putInt(Config.RAMADAN_START_YEAR_KEY, season.year).apply();
                }
                dialog.dismiss();
                changed();
            }
            return true;
        });
        dialog.show();
    }

    private static int methodIndex(String key) {
        for (int i = 0; i < Prayer.METHODS.length; i++) if (Prayer.METHODS[i].key.equals(key)) return i;
        return -1;
    }

    private boolean hasOnTvChoices() {
        return choices.contains("columns") || choices.contains("animations")
                || choices.contains("advanced_effects") || choices.contains(Config.WALLPAPER_MODE_KEY)
                || choices.contains(Config.BACKGROUND_COLOR_KEY);
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, R.string.not_available, Toast.LENGTH_LONG).show();
        }
    }
}
