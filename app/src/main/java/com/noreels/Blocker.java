package com.noreels;

import android.content.Context;
import android.content.SharedPreferences;

/** The apps No Reels knows about, and whether each one is switched on. */
public enum Blocker {

    INSTAGRAM("Instagram", "Blocks Reels",
            "com.instagram.android"),
    FACEBOOK("Facebook", "Blocks Reels",
            "com.facebook.katana"),
    YOUTUBE("YouTube", "Blocks Shorts",
            "com.google.android.youtube"),
    SNAPCHAT("Snapchat", "Blocks Spotlight",
            "com.snapchat.android"),
    TIKTOK("TikTok", "Blocks the whole app",
            "com.zhiliaoapp.musically", "com.ss.android.ugc.trill");

    public final String label;
    public final String what;
    public final String[] packages;

    Blocker(String label, String what, String... packages) {
        this.label = label;
        this.what = what;
        this.packages = packages;
    }

    public static Blocker forPackage(CharSequence pkg) {
        if (pkg == null) return null;
        String p = pkg.toString();
        for (Blocker b : values()) {
            for (String candidate : b.packages) {
                if (candidate.equals(p)) return b;
            }
        }
        return null;
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("blockers", Context.MODE_PRIVATE);
    }

    public boolean isOn(Context c) {
        return prefs(c).getBoolean(name(), true); // everything on by default
    }

    public void setOn(Context c, boolean on) {
        prefs(c).edit().putBoolean(name(), on).apply();
    }
}
