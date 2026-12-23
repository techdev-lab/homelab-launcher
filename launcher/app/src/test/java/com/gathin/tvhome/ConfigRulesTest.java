package com.gathin.tvhome;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ConfigRulesTest {
    @Test
    public void packages() {
        assertEquals("com.example.tv", ConfigRules.packageValue("com.example.tv", "d"));
        assertEquals("", ConfigRules.packageValue("", "d"));
        assertEquals("d", ConfigRules.packageValue("com.example/.X", "d"));
        assertEquals("d", ConfigRules.packageValue("a b", "d"));
    }

    @Test
    public void actions() {
        assertEquals("com.xgimi.action.hdmiPlayer", ConfigRules.action("com.xgimi.action.hdmiPlayer", "d"));
        assertEquals("android.intent.action.VIEW", ConfigRules.action("android.intent.action.VIEW", "d"));
        assertEquals("", ConfigRules.action("", "d"));
        assertEquals("d", ConfigRules.action("android.intent.action.DELETE", "d"));
        assertEquals("d", ConfigRules.action("android.intent.action.CALL", "d"));
        assertEquals("d", ConfigRules.action("x y z", "d"));
    }

    @Test
    public void components() {
        assertEquals("com.tcl.tv/.Source", ConfigRules.component("com.tcl.tv/.Source", "own.app", "d"));
        assertEquals("com.tcl.tv/com.tcl.tv.A$B", ConfigRules.component("com.tcl.tv/com.tcl.tv.A$B", "own.app", "d"));
        assertEquals("d", ConfigRules.component("own.app/.HomeKeyService", "own.app", "d"));
        assertEquals("d", ConfigRules.component("com.tcl.tv", "own.app", "d"));
    }

    @Test
    public void settingsKeys() {
        int[] fallback = {};
        assertArrayEquals(new int[]{83}, ConfigRules.settingsKeys(new int[]{83}, fallback));
        assertArrayEquals(fallback, ConfigRules.settingsKeys(new int[]{83, 4}, fallback));
        assertArrayEquals(fallback, ConfigRules.settingsKeys(new int[33], fallback));
    }
}
