package com.noreels;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

/**
 * Detects the Reels screen inside the Instagram app and presses Back.
 *
 * Two signals are used:
 *  1. Instagram's internal name for Reels is "clips": the Reels player uses
 *     view IDs like "clips_viewer_...". Seeing one means a reel is on screen
 *     (Reels tab, a reel opened from the feed, Explore, or DMs).
 *  2. The bottom "Reels" tab is the selected tab.
 */
public class ReelsBlockerService extends AccessibilityService {

    private static final String INSTAGRAM = "com.instagram.android";
    private static final long CHECK_INTERVAL_MS = 250;   // don't scan on every tiny event
    private static final long BACK_COOLDOWN_MS = 900;    // avoid pressing Back repeatedly
    private static final int MAX_DEPTH = 40;

    private long lastCheck = 0;
    private long lastBack = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null
                || !INSTAGRAM.contentEquals(event.getPackageName())) {
            return;
        }

        long now = System.currentTimeMillis();
        boolean windowChanged = event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
        if (!windowChanged && now - lastCheck < CHECK_INTERVAL_MS) {
            return;
        }
        lastCheck = now;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        if (isReelsScreen(root, 0) && now - lastBack > BACK_COOLDOWN_MS) {
            lastBack = now;
            performGlobalAction(GLOBAL_ACTION_BACK);
            Toast.makeText(this, "Reels blocked", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isReelsScreen(AccessibilityNodeInfo node, int depth) {
        if (node == null || depth > MAX_DEPTH) return false;

        // Signal 1: the Reels player
        String id = node.getViewIdResourceName();
        if (id != null && id.startsWith(INSTAGRAM + ":id/clips_viewer")) {
            return true;
        }

        // Signal 2: the "Reels" bottom tab is selected
        CharSequence desc = node.getContentDescription();
        if (node.isSelected() && desc != null && desc.toString().trim().equalsIgnoreCase("Reels")) {
            return true;
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (isReelsScreen(child, depth + 1)) return true;
        }
        return false;
    }

    @Override
    public void onInterrupt() {
        // nothing to clean up
    }
}
