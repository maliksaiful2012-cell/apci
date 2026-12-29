
package com.apcinet.floatapp;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;

public class MainActivity extends Activity {

    private void startFloating() {
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        } else {
            startService(new Intent(this, FloatingService.class));
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundColor(Color.rgb(8, 13, 24));

        TextView title = new TextView(this);
        title.setText("APCINET FLOAT");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 15);

        TextView description = new TextView(this);
        description.setText(
            "Floating Dummy Code Generator\n\n" +
            "Aktifkan izin jendela melayang untuk memulai."
        );
        description.setTextColor(Color.LTGRAY);
        description.setGravity(Gravity.CENTER);
        description.setPadding(0, 10, 0, 25);

        Button button = new Button(this);
        button.setText("AKTIFKAN FLOATING WINDOW");
        button.setOnClickListener(v -> startFloating());

        layout.addView(title);
        layout.addView(description);
        layout.addView(button);

        setContentView(layout);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (Settings.canDrawOverlays(this)) {
            startService(new Intent(this, FloatingService.class));
        }
    }
}
