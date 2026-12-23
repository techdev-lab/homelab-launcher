package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.FrameLayout;

/** The screensaver on screen (dream and preview): the chosen face, changed every ten minutes when "rotate" is on. */
@android.annotation.SuppressLint("ViewConstructor")
final class SaverView extends FrameLayout {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final String chosen, palette;
    private final boolean rotate;
    private long startedAt;
    private String showing;

    private final Runnable turn = new Runnable() {
        @Override
        public void run() {
            show();
            handler.postDelayed(this, 60_000L);
        }
    };

    SaverView(Context context) {
        super(context);
        SharedPreferences choices = context.getSharedPreferences(Config.SETTINGS_NAME, Context.MODE_PRIVATE);
        chosen = choices.getString(Config.SAVER_FACE_KEY, "");
        palette = Saver.palette(choices.getString(Config.SAVER_PALETTE_KEY, ""));
        rotate = choices.getBoolean(Config.SAVER_ROTATE_KEY, false);
        setBackgroundColor(0xFF000000);
    }

    private void show() {
        String face = Saver.faceAt(chosen, rotate, (SystemClock.elapsedRealtime() - startedAt) / 60_000L);
        if (face.equals(showing)) return;
        showing = face;
        removeAllViews();
        View v = Saver.CLASSIC.equals(face) ? new ClassicSaverView(getContext())
                : new SaverFaceView(getContext(), face, palette);
        addView(v, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startedAt = SystemClock.elapsedRealtime();
        turn.run();
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacks(turn);
        super.onDetachedFromWindow();
    }
}
