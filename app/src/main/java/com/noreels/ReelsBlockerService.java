package com.noreels;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

/**
 * Watches only the apps listed in res/xml/accessibility_config.xml.
 * When a short-video screen shows up in an app that's switched on, it presses
 * Back (or Home for TikTok, where the whole app is the short-video feed).
 */
public class ReelsBlockerService extends AccessibilityService {

    private static final long CHECK_INTERVAL_MS = 250;   // don't scan on every tiny event
    private static final long ACTION_COOLDOWN_MS = 900;  // avoid pressing Back repeatedly
    private static final int MAX_DEPTH = 40;

    private long lastCheck = 0;
    private long lastAction = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        Blocker app = Blocker.forPackage(event.getPackageName());
        if (app == null || !app.isOn(this)) return;

        long now = System.currentTimeMillis();
        if (now - lastAction < ACTION_COOLDOWN_MS) return;

        // TikTok: leave the app as soon as it shows a window
        if (app == Blocker.TIKTOK) {
            if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                    || event.getEventType() == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
                act(GLOBAL_ACTION_HOME, "TikTok blocked", now);
            }
            return;
        }

        boolean windowChanged = event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
        if (!windowChanged && now - lastCheck < CHECK_INTERVAL_MS) return;
        lastCheck = now;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        String pkg = String.valueOf(event.getPackageName());

        if (isShortVideoScreen(app, pkg, root, 0)) {
            act(GLOBAL_ACTION_BACK, app.label + ": " + app.what.replace("Blocks ", "") + " blocked", now);
        }
    }

    private void act(int action, String message, long now) {
        lastAction = now;
        performGlobalAction(action);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /** Walks the screen looking for the app's short-video player or its selected tab. */
    private boolean isShortVideoScreen(Blocker app, String pkg, AccessibilityNodeInfo node, int depth) {
        if (node == null || depth > MAX_DEPTH) return false;

        String id = node.getViewIdResourceName();
        String localId = null;
        if (id != null && id.startsWith(pkg + ":id/")) {
            localId = id.substring(pkg.length() + 4);
        }
        String desc = lower(node.getContentDescription());
        String text = lower(node.getText());

        switch (app) {
            case INSTAGRAM:
                // Instagram calls Reels "clips" internally
                if (localId != null && localId.startsWith("clips_viewer")) return true;
                if (node.isSelected() && isTab(desc, text, "reels")) return true;
                break;

            case YOUTUBE:
                // YouTube calls Shorts "reel" internally
                if (localId != null && (localId.startsWith("reel_player")
                        || localId.startsWith("reel_watch")
                        || localId.equals("reel_recycler"))) return true;
                if (node.isSelected() && isTab(desc, text, "shorts")) return true;
                break;

            case FACEBOOK:
                if (node.isSelected() && isTab(desc, text, "reels")) return true;
                if (localId != null && localId.contains("reels_viewer")) return true;
                break;

            case SNAPCHAT:
                if (node.isSelected() && isTab(desc, text, "spotlight")) return true;
                if (localId != null && localId.contains("spotlight")
                        && localId.contains("player")) return true;
                break;

            default:
                break;
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            if (isShortVideoScreen(app, pkg, node.getChild(i), depth + 1)) return true;
        }
        return false;
    }

    /** Matches tab labels like "Reels" or "Reels, tab 2 of 5". */
    private static boolean isTab(String desc, String text, String word) {
        return startsWithWord(desc, word) || startsWithWord(text, word);
    }

    private static boolean startsWithWord(String s, String word) {
        if (s == null || !s.startsWith(word)) return false;
        return s.length() == word.length() || !Character.isLetter(s.charAt(word.length()));
    }

    private static String lower(CharSequence cs) {
        return cs == null ? null : cs.toString().trim().toLowerCase();
    }

    @Override
    public void onInterrupt() {
        // nothing to clean up
    }
}
