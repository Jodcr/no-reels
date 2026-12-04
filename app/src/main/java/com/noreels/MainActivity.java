package com.noreels;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** One screen: shows whether the blocker is on and opens the setting to turn it on. */
public class MainActivity extends Activity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("No Reels");
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, pad, 0, pad);

        TextView help = new TextView(this);
        help.setText("Tap the button, find \"No Reels\" (sometimes under \"Installed apps\" or "
                + "\"Downloaded apps\"), and turn it on.\n\nAfter that, every time Reels opens in "
                + "Instagram you'll be sent straight back.");
        help.setGravity(Gravity.CENTER);

        Button open = new Button(this);
        open.setText("Open accessibility settings");
        open.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        layout.addView(title);
        layout.addView(status);
        layout.addView(help);
        layout.addView(open);
        setContentView(layout);
    }

    @Override
    protected void onResume() {
        super.onResume();
        status.setText(isEnabled() ? "✅ Blocker is ON" : "❌ Blocker is OFF");
    }

    private boolean isEnabled() {
        String enabled = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (enabled == null) return false;
        String me = new ComponentName(this, ReelsBlockerService.class).flattenToString();
        for (String s : enabled.split(":")) {
            if (s.equalsIgnoreCase(me)) return true;
        }
        return false;
    }
}
