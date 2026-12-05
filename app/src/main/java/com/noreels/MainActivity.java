package com.noreels;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** Shows whether the blocker is on, lets you pick which apps to block, and opens the setting. */
public class MainActivity extends Activity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        int gap = pad / 2;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("No Reels");
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        status = new TextView(this);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, gap, 0, gap);
        layout.addView(status);

        Button open = new Button(this);
        open.setText("Open accessibility settings");
        open.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        layout.addView(open);

        TextView appsHeader = new TextView(this);
        appsHeader.setText("Block in these apps");
        appsHeader.setTextSize(20);
        appsHeader.setPadding(0, pad, 0, gap);
        layout.addView(appsHeader);

        for (Blocker b : Blocker.values()) {
            Switch s = new Switch(this);
            s.setText(b.label + "\n" + b.what);
            s.setTextSize(16);
            s.setPadding(0, gap, 0, gap);
            s.setChecked(b.isOn(this));
            s.setOnCheckedChangeListener((btn, on) -> b.setOn(this, on));
            layout.addView(s);
        }

        TextView help = new TextView(this);
        help.setText("To turn the blocker on: tap the button above, find \"No Reels\" "
                + "(sometimes under \"Installed apps\" or \"Downloaded apps\"), and switch it on.");
        help.setPadding(0, pad, 0, 0);
        layout.addView(help);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);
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
