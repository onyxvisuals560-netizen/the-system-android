package com.hunternyx.system;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ProgressBar;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(9, 9, 13);
    private final int CARD = Color.rgb(22, 22, 29);
    private final int RED = Color.rgb(220, 35, 55);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(155, 155, 170);

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private void space(LinearLayout layout, int height) {
        View v = new View(this);
        layout.addView(v, new LinearLayout.LayoutParams(1, dp(height)));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        showLoadingScreen();
    }

    private void showLoadingScreen() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(dp(28), dp(20), dp(28), dp(20));
        layout.setBackgroundColor(BG);

        TextView title = text("THE SYSTEM", 32, WHITE, true);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        space(layout, 12);

        TextView subtitle = text("INITIALIZING HUNTER PROTOCOL", 11, RED, true);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        space(layout, 35);

        ProgressBar progress = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(true);
        progress.setIndeterminateTintList(
                android.content.res.ColorStateList.valueOf(RED));
        layout.addView(progress, new LinearLayout.LayoutParams(
                dp(210), dp(5)));

        space(layout, 16);

        TextView loading = text("Loading your system...", 13, MUTED, false);
        loading.setGravity(Gravity.CENTER);
        layout.addView(loading);

        setContentView(layout);

        new Handler().postDelayed(this::showDashboard, 2200);
    }

    private void showDashboard() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(25), dp(20), dp(25));
        scroll.addView(root);

        TextView label = text("THE SYSTEM  /  HUNTER TERMINAL",
                11, RED, true);
        root.addView(label);

        space(root, 25);

        TextView welcome = text("WELCOME, HUNTER", 13, MUTED, true);
        root.addView(welcome);

        space(root, 5);

        TextView name = text("Hunter", 30, WHITE, true);
        root.addView(name);

        space(root, 22);

        LinearLayout status = new LinearLayout(this);
        status.setOrientation(LinearLayout.VERTICAL);
        status.setPadding(dp(20), dp(18), dp(20), dp(18));
        status.setBackground(shape(CARD, 16));
        root.addView(status);

        status.addView(text("HUNTER STATUS", 11, RED, true));
        space(status, 12);
        status.addView(text("LEVEL 01", 26, WHITE, true));
        space(status, 5);
        status.addView(text("NOVICE HUNTER", 12, MUTED, true));
        space(status, 18);
        status.addView(text("EXPERIENCE POINTS     0 / 100",
                12, WHITE, true));

        space(status, 10);

        ProgressBar xp = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        xp.setMax(100);
        xp.setProgress(0);
        xp.setProgressTintList(
                android.content.res.ColorStateList.valueOf(RED));
        status.addView(xp, new LinearLayout.LayoutParams(
                -1, dp(6)));

        space(root, 25);

        root.addView(text("DAILY QUESTS", 17, WHITE, true));
        space(root, 12);

        addQuest(root, "Complete your first workout", "+50 XP");
        addQuest(root, "Stay active today", "+25 XP");
        addQuest(root, "Complete your daily challenge", "+25 XP");

        space(root, 25);

        root.addView(text("FITNESS PROGRAMS", 17, WHITE, true));
        space(root, 12);

        addProgram(root, "STRENGTH", "Build strength and muscle");
        addProgram(root, "ENDURANCE", "Improve stamina and fitness");
        addProgram(root, "WEIGHT LOSS", "Build a healthier body");

        space(root, 25);

        TextView footer = text(
                "YOUR JOURNEY BEGINS HERE.",
                11, RED, true);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);

        setContentView(scroll);
    }

    private void addQuest(LinearLayout root, String title, String reward) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(15), dp(15), dp(15), dp(15));
        card.setBackground(shape(CARD, 12));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, dp(65));
        params.bottomMargin = dp(9);
        root.addView(card, params);

        TextView quest = text(title, 13, WHITE, true);
        card.addView(quest, new LinearLayout.LayoutParams(
                0, -1, 1));

        card.addView(text(reward, 12, RED, true));
    }

    private void addProgram(LinearLayout root, String title, String description) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setBackground(shape(CARD, 12));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(9);
        root.addView(card, params);

        card.addView(text(title, 14, RED, true));
        space(card, 5);
        card.addView(text(description, 12, MUTED, false));
    }
}
