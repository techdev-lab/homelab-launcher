package com.gathin.tvhome;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.ApplicationInfo;

import org.junit.Test;

public class TileMenuTest {

    @Test
    public void aUserAppCanBeUninstalled() {
        assertTrue(AppAdapter.canUninstall(false, 0));
    }

    @Test
    public void theLauncherItselfCanNeverBeUninstalled() {
        assertFalse(AppAdapter.canUninstall(true, 0));
        assertFalse(AppAdapter.canUninstall(true, ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP));
    }

    @Test
    public void aSystemAppThatWasNeverUpdatedIsRefused() {
        assertFalse(AppAdapter.canUninstall(false, ApplicationInfo.FLAG_SYSTEM));
    }

    @Test
    public void anUpdatedSystemAppIsAllowed() {
        assertTrue(AppAdapter.canUninstall(false, ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP));
    }
}
