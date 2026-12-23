package com.gathin.tvhome;

import android.content.Context;
import android.service.dreams.DreamService;

/** Screensaver: {@link SaverView} shows the face picked in Launcher settings. No network. */
public class ClockDream extends DreamService {

    /** The home screen's language, not the TV's: Android starts a dream with the system language only. */
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(Language.wrap(base));
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);   // any key wakes the TV back to where it was
        setFullscreen(true);
        setScreenBright(false);
        setContentView(new SaverView(this));
    }
}
