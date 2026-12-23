package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.view.View;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Locale;

/**
 * The drawn screensaver faces, on a 1280x720 design. What does not change is drawn once into one bitmap (freed on
 * detach); the texts are built once a minute; onDraw allocates nothing. The whole picture moves a little each minute
 * (Saver.driftX/Y) and the bitmap is that much larger than the screen, so no edge shows. No pure white.
 */
@android.annotation.SuppressLint("ViewConstructor")
final class SaverFaceView extends View {
    private static final int INK = 0xFFF2ECDF, BRIGHT = 0xFFFFF1CF, SOFT = 0xFFC4C6DA, GOLD = 0xFFE8C46A;
    /** Extra picture around the design, more than the drift. */
    private static final float OVER_X = 32f, OVER_Y = 20f;

    private interface Face {
        /** What never changes, drawn once. */
        void scene(Canvas c);

        /** What changes, drawn every frame. */
        void draw(Canvas c);
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final String name;
    private final int accent, plate, ground, glow, dim;
    private final boolean rtl, arabic;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final Face face;
    private Interests.Settings settings = Interests.Settings.NONE;
    private String digits = DigitStyle.LATIN;
    private Bitmap scene;
    private float scale = 1f, left, top;

    // The texts and the hands, rebuilt once a minute.
    private String time = "", hijri = "", gregorian = "", dates = "";
    private String prayerLabel, prayerIn, prayerLeft, prayerAt, city;
    private String ramadanTitle = "", ramadanNumber = "", ramadanLine = "", expected = "";
    private float hourAngle, minuteAngle;
    private long minute;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            long now = System.currentTimeMillis();
            if (now / 60_000L != minute) update();
            invalidate();
            // Only the dial has a seconds hand.
            long step = Saver.ANALOG.equals(name) ? 1_000L : 60_000L;
            handler.postDelayed(this, step - now % step + 20);
        }
    };

    SaverFaceView(Context context, String name, String palette) {
        super(context);
        this.name = name;
        boolean emerald = Saver.EMERALD.equals(palette), cream = Saver.CREAM.equals(palette);
        accent = emerald ? 0xFF63D6A8 : cream ? 0xFFF0D9A8 : GOLD;
        plate = emerald ? 0xFF0B2A22 : cream ? 0xFF2A2119 : 0xFF10162E;
        ground = emerald ? 0xFF05100E : cream ? 0xFF100D0A : 0xFF07080F;
        glow = emerald ? 0xFF10302C : cream ? 0xFF2E261C : 0xFF1A2244;
        dim = emerald ? 0xFF9CC0B2 : cream ? 0xFFC4B497 : 0xFFAEB2C8;
        rtl = getResources().getBoolean(R.bool.rtl_menu_bar);
        arabic = "ar".equals(getResources().getConfiguration().getLocales().get(0).getLanguage());
        try {
            Config cfg = Config.load(context);
            settings = cfg.interests;
            digits = cfg.digits;
        } catch (Exception e) {
            settings = Interests.Settings.NONE;
        }
        switch (name) {
            case Saver.ANALOG:
                face = new Dial();
                break;
            case Saver.MAKKAH:
                face = new Haram("01-grand-mosque", 170, false);
                break;
            case Saver.MADINAH:
                face = new Haram("02-prophets-mosque", 112, true);
                break;
            case Saver.LANTERNS:
                face = new Lanterns();
                break;
            default:
                face = new Digital();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        update();
        tick.run();
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacks(tick);
        free();
        super.onDetachedFromWindow();
    }

    private void free() {
        if (scene != null) scene.recycle();
        scene = null;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        free();
        if (w <= 0 || h <= 0) return;
        scale = Math.min(w / 1280f, h / 720f);
        left = (w - 1280 * scale) / 2f;
        top = (h - 720 * scale) / 2f;
        scene = Bitmap.createBitmap(Math.round((1280 + 2 * OVER_X) * scale), Math.round((720 + 2 * OVER_Y) * scale),
                Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(scene);
        c.scale(scale, scale);
        c.translate(OVER_X, OVER_Y);
        face.scene(c);
    }

    @Override
    protected void onDraw(Canvas c) {
        if (scene == null) return;
        float dx = Saver.driftX(minute), dy = Saver.driftY(minute);
        c.drawColor(ground);
        c.drawBitmap(scene, left + (dx - OVER_X) * scale, top + (dy - OVER_Y) * scale, null);
        c.save();
        c.translate(left + dx * scale, top + dy * scale);
        c.scale(scale, scale);
        face.draw(c);
        c.restore();
    }

    // ---- once a minute ------------------------------------------------------------------------------

    private String shown(String s) {
        return DigitStyle.apply(s, digits);
    }

    private void update() {
        Locale loc = getResources().getConfiguration().getLocales().get(0);
        Locale.setDefault(loc);
        Calendar now = Calendar.getInstance();
        minute = now.getTimeInMillis() / 60_000L;
        boolean is24 = DateFormat.is24HourFormat(getContext());
        time = shown(DateFormat.format(is24 ? "HH:mm" : "h:mm", now).toString());
        hourAngle = (now.get(Calendar.HOUR) + now.get(Calendar.MINUTE) / 60f) * 30f;
        minuteAngle = now.get(Calendar.MINUTE) * 6f;
        LocalDate date = LocalDate.now();
        hijri = shown(Hijri.format(getContext(), RamadanNow.hijri(settings), arabic));
        gregorian = shown(Hijri.gregorian(loc, "yMMMMd").format(date));
        dates = hijri + " · " + gregorian;
        updatePrayer(now, is24);
        updateRamadan(settings.today(now.getTimeInMillis()), loc);
    }

    private void updatePrayer(Calendar now, boolean is24) {
        prayerLabel = null;
        if (!settings.prayer()) return;
        now = settings.calendar(now.getTimeInMillis());
        boolean ramadan = Hijri.isRamadan(RamadanNow.hijri(settings));
        double tz = settings.offsetHours(now);
        double[] t = settings.prayerTimes(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1,
                now.get(Calendar.DAY_OF_MONTH), tz, ramadan);
        if (t == null) return;
        double nowH = settings.clockHours(now);
        int next = Prayer.next(t, nowH);
        double at;
        if (next >= 0) {
            at = t[next];
        } else {
            Calendar tm = (Calendar) now.clone();
            tm.add(Calendar.DAY_OF_MONTH, 1);
            double tzTomorrow = settings.offsetHours(tm);
            next = Prayer.FAJR;
            at = Prayer.onTodaysClock(settings.prayerTimes(tm.get(Calendar.YEAR), tm.get(Calendar.MONTH) + 1,
                    tm.get(Calendar.DAY_OF_MONTH), tzTomorrow, ramadan)[Prayer.FAJR], tz, tzTomorrow) + 24;
        }
        String prayer = getResources().getStringArray(R.array.prayer_names)[next];
        String countdown = Prayer.countdown(nowH, at);
        prayerLabel = shown(getContext().getString(R.string.prayer_next, prayer, countdown));
        prayerIn = shown(getContext().getString(R.string.prayer_in, prayer));
        prayerLeft = shown(countdown);
        prayerAt = shown(Prayer.clock(at >= 24 ? at - 24 : at, !is24));
        city = settings.city(arabic);
    }

    private void updateRamadan(LocalDate date, Locale loc) {
        ramadanTitle = ramadanNumber = ramadanLine = expected = "";
        if (!settings.showRamadan) return;
        RamadanStatus s = RamadanNow.status(settings, date);
        Context c = getContext();
        if (s.kind == RamadanStatus.Kind.EID) {
            ramadanTitle = c.getString(R.string.eid_greeting);
        } else if (s.kind == RamadanStatus.Kind.DAY) {
            int toEid = RamadanNow.season(settings).daysToEid(date);
            ramadanTitle = c.getString(R.string.ramadan);
            ramadanNumber = shown(String.valueOf(s.number));
            ramadanLine = shown(getResources().getQuantityString(R.plurals.eid_in_days, toEid, toEid));
        } else {
            ramadanTitle = c.getString(R.string.ramadan_days_title);
            ramadanNumber = shown(String.valueOf(s.number));
            ramadanLine = getResources().getQuantityString(R.plurals.ramadan_days_unit, s.number);
            expected = shown(c.getString(R.string.ramadan_expected_on,
                    Hijri.gregorian(loc, "yMMMMEEEEd").format(s.start)));
        }
    }

    // ---- drawing helpers ----------------------------------------------------------------------------

    private android.graphics.Typeface light, regular, medium;

    private android.graphics.Typeface light() {
        if (light == null) light = getResources().getFont(R.font.plex_arabic_light);
        return light;
    }

    private android.graphics.Typeface regular() {
        if (regular == null) regular = getResources().getFont(R.font.plex_arabic);
        return regular;
    }

    private android.graphics.Typeface medium() {
        if (medium == null) medium = getResources().getFont(R.font.plex_arabic_medium);
        return medium;
    }

    /** One line, shrunk if wider than {@code max}. */
    private void text(Canvas c, String s, float x, float baseline, float size, float max, int color,
                      android.graphics.Typeface font, Paint.Align align) {
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(font);
        paint.setColor(color);
        paint.setTextAlign(align);
        paint.setTextSize(size);
        float w = paint.measureText(s);
        if (w > max) paint.setTextSize(size * max / w);
        c.drawText(s, x, baseline, paint);
    }

    private void centred(Canvas c, String s, float y, float size, int color, android.graphics.Typeface font) {
        text(c, s, 640, y, size, 1180, color, font, Paint.Align.CENTER);
    }

    /** A rounded plate with up to three parts in reading order, centred on {@code y}. */
    private void pill(Canvas c, float y, String a, String b, String d, boolean dot) {
        paint.setTypeface(regular());
        paint.setTextSize(30);
        float gap = 16, sep = paint.measureText("|");
        float wa = paint.measureText(a), wb = paint.measureText(b), wd = d == null || d.isEmpty() ? 0 : paint.measureText(d);
        float mark = dot ? 12 + gap : 0;
        float total = mark + wa + (b.isEmpty() ? 0 : wb + sep + 2 * gap) + (wd > 0 ? wd + sep + 2 * gap : 0);
        float fit = Math.min(1f, 1100f / total);
        c.save();
        c.scale(fit, fit, 640, y);
        box.set(640 - total / 2 - 30, y - 31, 640 + total / 2 + 30, y + 31);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xD10C0E1A);
        c.drawRoundRect(box, 31, 31, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        paint.setColor((accent & 0x00FFFFFF) | 0x8C000000);
        c.drawRoundRect(box, 31, 31, paint);
        float x = rtl ? 640 + total / 2 : 640 - total / 2;
        if (dot) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(GOLD);
            c.drawCircle(rtl ? x - 6 : x + 6, y, 6, paint);
            x += rtl ? -mark : mark;
        }
        x = part(c, a, wa, x, y, gap, BRIGHT);
        if (!b.isEmpty()) {
            x = part(c, "|", sep, x, y, gap, 0x80F2ECDF);
            x = part(c, b, wb, x, y, gap, INK);
        }
        if (wd > 0) {
            x = part(c, "|", sep, x, y, gap, 0x80F2ECDF);
            part(c, d, wd, x, y, gap, INK);
        }
        c.restore();
    }

    private float part(Canvas c, String s, float width, float x, float y, float gap, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(30);
        paint.setColor(color);
        c.drawText(s, rtl ? x - width : x, y + 10, paint);
        return rtl ? x - width - gap : x + width + gap;
    }

    private void prayerPill(Canvas c, float y) {
        if (prayerLabel != null) pill(c, y, prayerLabel, prayerAt, city, true);
    }

    /** The eight-point star: sixteen points, every other one pulled in. */
    private static void star(Path p, float cx, float cy, float r) {
        p.rewind();
        for (int i = 0; i < 16; i++) {
            float rr = i % 2 == 0 ? r : r * 0.765f;
            double a = Math.toRadians(i * 22.5 - 90);
            float x = cx + (float) (rr * Math.cos(a)), y = cy + (float) (rr * Math.sin(a));
            if (i == 0) p.moveTo(x, y);
            else p.lineTo(x, y);
        }
        p.close();
    }

    private void backdrop(Canvas c, float cx, float cy) {
        c.drawColor(ground);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        p.setShader(new RadialGradient(cx, cy, 700, glow, ground, Shader.TileMode.CLAMP));
        c.drawPaint(p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.5f);
        p.setColor((accent & 0x00FFFFFF) | 0x0F000000);
        Path path = new Path();
        for (int y = 0; y <= 800; y += 160) {
            for (int x = 0; x <= 1280; x += 160) {
                star(path, x, y, 52);
                c.drawPath(path, p);
            }
        }
    }

    // ---- the faces ----------------------------------------------------------------------------------

    private final class Digital implements Face {
        @Override
        public void scene(Canvas c) {
            backdrop(c, 640, 290);
        }

        @Override
        public void draw(Canvas c) {
            text(c, time, 640, 338, 290, 1100, accent == GOLD ? BRIGHT : accent, light(), Paint.Align.CENTER);
            centred(c, hijri, 448, 46, INK, medium());
            centred(c, gregorian, 494, 30, dim, regular());
            prayerPill(c, 582);
        }
    }

    private final class Dial implements Face {
        /** The dial sits on the reading side, the dates on the other. */
        private final float cx = rtl ? 890 : 390, cy = 360;

        @Override
        public void scene(Canvas c) {
            backdrop(c, cx, cy);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            Path path = new Path();
            star(path, cx, cy, 306);
            p.setColor(plate);
            c.drawPath(path, p);
            p.setStyle(Paint.Style.STROKE);
            p.setColor(accent);
            p.setStrokeWidth(3);
            c.drawPath(path, p);
            p.setAlpha(90);
            p.setStrokeWidth(2);
            c.drawCircle(cx, cy, 221, p);
            star(path, cx, cy, 124);
            p.setAlpha(72);
            c.drawPath(path, p);
            p.setStrokeCap(Paint.Cap.ROUND);
            for (int i = 0; i < 60; i++) {
                boolean big = i % 5 == 0;
                p.setColor(big ? accent : (INK & 0x00FFFFFF) | 0x59000000);
                p.setStrokeWidth(big ? 7 : 2);
                c.save();
                c.rotate(i * 6, cx, cy);
                c.drawLine(cx, cy - (big ? 184 : 204), cx, cy - 212, p);
                c.restore();
            }
            p.setStyle(Paint.Style.FILL);
            p.setColor(INK);
            p.setTypeface(medium());
            p.setTextSize(46);
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText(shown("12"), cx, cy - 129, p);
            c.drawText(shown("3"), cx + 151, cy + 16, p);
            c.drawText(shown("6"), cx, cy + 167, p);
            c.drawText(shown("9"), cx - 151, cy + 16, p);
        }

        @Override
        public void draw(Canvas c) {
            float x = rtl ? 540 : 740;
            Paint.Align align = rtl ? Paint.Align.RIGHT : Paint.Align.LEFT;
            text(c, hijri, x, 244, 40, 460, INK, regular(), align);
            text(c, gregorian, x, 296, 30, 460, dim, regular(), align);
            paint.setColor(accent);
            c.drawRect(rtl ? x - 120 : x, 350, rtl ? x : x + 120, 353, paint);
            if (prayerLabel != null) {
                text(c, prayerIn, x, 432, 32, 460, dim, regular(), align);
                text(c, prayerLeft, x, 528, 92, 460, INK, light(), align);
                text(c, prayerAt, x, 580, 30, 460, INK, regular(), align);
                text(c, city, x, 622, 30, 460, dim, regular(), align);
            }
            hand(c, hourAngle, 112, 16, INK);
            hand(c, minuteAngle, 176, 10, INK);
            hand(c, (System.currentTimeMillis() % 60_000L) / 1000 * 6f, 195, 3, accent);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(accent);
            c.drawCircle(cx, cy, 13, paint);
        }

        private void hand(Canvas c, float degrees, float length, float width, int color) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(width);
            paint.setColor(color);
            c.save();
            c.rotate(degrees, cx, cy);
            c.drawLine(cx, cy + 24, cx, cy - length, paint);
            c.restore();
            paint.setStrokeCap(Paint.Cap.BUTT);
        }
    }

    /** A built-in Islamic picture over the whole bitmap, then a veil so the words read. */
    private void picture(Canvas c, String file, int veil) {
        c.drawColor(ground);
        try (InputStream in = getContext().getAssets().open("wallpapers/islamic/" + file + ".webp")) {
            Bitmap b = BitmapFactory.decodeStream(in);
            if (b != null) {
                c.drawBitmap(b, null, new RectF(-OVER_X, -OVER_Y, 1280 + OVER_X, 720 + OVER_Y),
                        new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG));
                b.recycle();
            }
        } catch (IOException ignored) {
            // The words still draw on the plain ground.
        }
        c.drawColor(veil);
    }

    private final class Haram implements Face {
        private final String file;
        private final float size;
        private final boolean canopies;

        Haram(String file, float size, boolean canopies) {
            this.file = file;
            this.size = size;
            this.canopies = canopies;
        }

        @Override
        public void scene(Canvas c) {
            picture(c, file, 0x5C04050C);
            if (!canopies) return;
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(0xFF312A35);
            c.drawRect(-OVER_X, 576, 1280 + OVER_X, 720 + OVER_Y, p);
            Path shade = new Path();
            for (int x : new int[]{100, 262, 1018, 1180}) {
                p.setColor(0xFFA1948F);
                c.drawRect(x - 3, 640, x + 3, 706, p);
                shade.rewind();
                shade.moveTo(x - 74, 600);
                shade.lineTo(x + 74, 600);
                shade.lineTo(x + 74, 608);
                shade.quadTo(x + 22, 614, x + 5, 652);
                shade.lineTo(x - 5, 652);
                shade.quadTo(x - 22, 614, x - 74, 608);
                shade.close();
                p.setColor(0xFFCBBDA8);
                c.drawPath(shade, p);
            }
        }

        @Override
        public void draw(Canvas c) {
            float base = 62 + size * 0.88f;
            text(c, time, 640, base, size, 700, BRIGHT, light(), Paint.Align.CENTER);
            centred(c, dates, base + 56, 30, INK, medium());
            prayerPill(c, 670);
        }
    }

    private final class Lanterns implements Face {
        @Override
        public void scene(Canvas c) {
            picture(c, "03-ramadan-lanterns", 0x4704040E);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(0xFF10122A);
            int[][] blocks = {{0, 150, 682}, {150, 120, 664}, {400, 150, 686}, {730, 140, 680}, {1010, 120, 686},
                    {1130, 150, 668}};
            for (int[] b : blocks) c.drawRect(b[0], b[2], b[0] + b[1], 720 + OVER_Y, p);
            c.drawRect(-OVER_X, 694, 1280 + OVER_X, 720 + OVER_Y, p);
            c.drawArc(584, 638, 696, 726, 180, 180, true, p);
            for (int x : new int[]{340, 940}) c.drawRect(x - 10, 642, x + 10, 700, p);
            p.setColor(0xFFC9A45C);
            for (int i = 0; i < 46; i++) {
                float x = 14 + i * 27 + (i * 13) % 11, y = 698 + (i * 7) % 12;
                c.drawRoundRect(x, y, x + 5, y + 9, 2.5f, 2.5f, p);
            }
        }

        @Override
        public void draw(Canvas c) {
            // With the card's switch off there is no count here either: the face is then a clock over the lanterns.
            if (ramadanTitle.isEmpty()) {
                centred(c, time, 440, 150, BRIGHT, light());
                centred(c, dates, 510, 30, INK, medium());
                return;
            }
            centred(c, ramadanTitle, 308, 42, INK, medium());
            if (!ramadanNumber.isEmpty()) centred(c, ramadanNumber, 440, 150, BRIGHT, medium());
            centred(c, ramadanLine, 496, 40, INK, medium());
            if (expected.isEmpty()) centred(c, time, 590, 40, BRIGHT, regular());
            else {
                centred(c, time, 72, 56, BRIGHT, light());
                pill(c, 578, expected, "", null, false);
            }
        }
    }
}
