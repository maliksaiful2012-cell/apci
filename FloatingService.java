
package com.apcinet.floatapp;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.EditText;
import android.graphics.drawable.GradientDrawable;
import android.content.Context;
import android.provider.Settings;

import java.util.Random;

public class FloatingService extends Service {

    private WindowManager manager;
    private WindowManager.LayoutParams bubbleParams;
    private WindowManager.LayoutParams panelParams;

    private View bubble;
    private View panel;

    private int dp(float value) {
        return (int) (value * getResources()
            .getDisplayMetrics().density);
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radius));
        bg.setStroke(dp(1), Color.rgb(49, 67, 91));
        return bg;
    }

    private TextView text(String value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextColor(Color.WHITE);
        view.setTextSize(size);
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setTextSize(12);
        b.setAllCaps(false);
        b.setBackground(background(
            Color.rgb(49, 91, 145), 10
        ));
        return b;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }

        manager = (WindowManager) getSystemService(
            WINDOW_SERVICE
        );

        showBubble();
    }

    private WindowManager.LayoutParams params(
        int width, int height, int gravity
    ) {
        return new WindowManager.LayoutParams(
            width,
            height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );
    }

    private void showBubble() {
        if (bubble != null) return;

        TextView icon = text("G", 20);
        icon.setTypeface(null, Typeface.BOLD);
        icon.setBackground(background(
            Color.rgb(22, 40, 66), 18
        ));

        bubble = icon;

        bubbleParams = params(
            dp(55), dp(55),
            Gravity.TOP | Gravity.START
        );

        bubbleParams.x = dp(250);
        bubbleParams.y = dp(350);

        manager.addView(bubble, bubbleParams);

        icon.setOnClickListener(v -> togglePanel());

        icon.setOnTouchListener(new View.OnTouchListener() {
            float startX, startY;
            int originalX, originalY;
            boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = event.getRawX();
                        startY = event.getRawY();
                        originalX = bubbleParams.x;
                        originalY = bubbleParams.y;
                        moved = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - startX;
                        float dy = event.getRawY() - startY;

                        if (Math.abs(dx) > dp(5) ||
                            Math.abs(dy) > dp(5)) {
                            moved = true;
                        }

                        bubbleParams.x = originalX + (int) dx;
                        bubbleParams.y = originalY + (int) dy;

                        manager.updateViewLayout(
                            bubble, bubbleParams
                        );
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (!moved) togglePanel();
                        return true;
                }
                return false;
            }
        });
    }

    private void togglePanel() {
        if (panel == null) {
            showPanel();
        } else {
            removePanel();
        }
    }

    private void showPanel() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(12), dp(14), dp(14));
        root.setBackground(background(
            Color.rgb(16, 24, 39), 16
        ));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = text("APCINET FLOAT", 12);
        title.setTypeface(null, Typeface.BOLD);

        Button minimize = button("−");
        Button close = button("×");

        header.addView(title, new LinearLayout.LayoutParams(
            0, dp(42), 1
        ));

        header.addView(minimize, new LinearLayout.LayoutParams(
            dp(42), dp(42)
        ));

        header.addView(close, new LinearLayout.LayoutParams(
            dp(42), dp(42)
        ));

        root.addView(header);

        TextView label = text("LOCAL DUMMY GENERATOR", 11);
        root.addView(label);

        EditText output = new EditText(this);
        output.setTextColor(Color.WHITE);
        output.setTextSize(19);
        output.setGravity(Gravity.CENTER);
        output.setSingleLine(true);
        output.setFocusable(false);
        output.setHint("Generated code");
        output.setHintTextColor(Color.GRAY);
        output.setBackground(background(
            Color.rgb(9, 18, 32), 10
        ));

        LinearLayout.LayoutParams outputParams =
            new LinearLayout.LayoutParams(
                -1, dp(52)
            );

        outputParams.setMargins(0, dp(12), 0, dp(10));
        root.addView(output, outputParams);

        Button generate = button("GENERATE DUMMY CODE");
        root.addView(generate, new LinearLayout.LayoutParams(
            -1, dp(48)
        ));

        TextView note = text(
            "Local demo only · No login testing", 10
        );

        LinearLayout.LayoutParams noteParams =
            new LinearLayout.LayoutParams(-1, dp(35));

        root.addView(note, noteParams);

        generate.setOnClickListener(v -> {
            String letters = "abcdefghijklmnopqrstuvwxyz";
            Random random = new Random();
            StringBuilder code = new StringBuilder();

            for (int i = 0; i < 3; i++) {
                code.append(letters.charAt(
                    random.nextInt(26)
                ));
            }

            for (int i = 0; i < 3; i++) {
                code.append(random.nextInt(10));
            }

            output.setText(code.toString());
        });

        close.setOnClickListener(v -> {
            removePanel();
            removeBubble();
            stopSelf();
        });

        minimize.setOnClickListener(v -> removePanel());

        panel = root;

        panelParams = params(
            dp(300),
            WindowManager.LayoutParams.WRAP_CONTENT,
            Gravity.TOP | Gravity.START
        );

        panelParams.x = dp(35);
        panelParams.y = dp(170);

        manager.addView(panel, panelParams);

        header.setOnTouchListener(new View.OnTouchListener() {
            float startX, startY;
            int originalX, originalY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = event.getRawX();
                        startY = event.getRawY();
                        originalX = panelParams.x;
                        originalY = panelParams.y;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        panelParams.x = originalX +
                            (int)(event.getRawX() - startX);

                        panelParams.y = originalY +
                            (int)(event.getRawY() - startY);

                        manager.updateViewLayout(
                            panel, panelParams
                        );
                        return true;
                }
                return false;
            }
        });
    }

    private void removePanel() {
        if (panel != null) {
            manager.removeView(panel);
            panel = null;
        }
    }

    private void removeBubble() {
        if (bubble != null) {
            manager.removeView(bubble);
            bubble = null;
        }
    }

    @Override
    public void onDestroy() {
        removePanel();
        removeBubble();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
