package com.twd.gamesetting.utils;

public final class SettingsKeys {
    /** 桌面时间显示开关：1=显示，0=隐藏。跨 App 共享，存储于 Settings.Global */
    public static final String KEY_DESKTOP_TIME_DISPLAY = "desktop_time_display";
    public static final String ACTION_DESKTOP_TIME_DISPLAY_CHANGED =
            "com.twd.gamesetting.action.DESKTOP_TIME_DISPLAY_CHANGED";
    public static final String EXTRA_ENABLED = "enabled";
    private SettingsKeys() {}
}
