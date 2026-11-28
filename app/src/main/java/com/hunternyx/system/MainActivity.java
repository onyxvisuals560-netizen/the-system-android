package com.hunternyx.system;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(9, 9, 13);
    private final int CARD = Color.rgb(22, 22, 29);
    private final int RED = Color.rgb(220, 35, 55);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(155, 155, 170);

    private SharedPreferences prefs;

    private EditText nicknameInput, emailInput, passwordInput;
    private EditText ageInput, heightInput, weightInput;
    private Spinner levelSpinner, goalSpinner;

    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private EditText field(String hint, int inputType) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setTextColor(WHITE);
        e.setHintTextColor(MUTED);
        e.setTextSize(15);
        e.setPadding(dp(15), dp(12), dp(15), dp(12));
        e.setInputType(inputType);
        e.setBackground(shape(CARD, 10));
        return e;
    }

    private void gap(LinearLayout root, int height) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private LinearLayout page(String heading, String subtitle) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(35), dp(22), dp(30));
        scroll.addView(root);

        root.addView(label("THE SYSTEM", 13, RED, true));
        gap(root, 30);
        root.addView(label(heading, 27, WHITE, true));
        gap(root, 8);
        root.addView(label(subtitle, 14, MUTED, false));
        gap(root, 28);

        setContentView(scroll);
        return root;
    }

    private void addField(LinearLayout root, String title, EditText input) {
        root.addView(label(title, 13, WHITE, true));
        gap(root, 8);
        root.addView(input, new LinearLayout.LayoutParams(-1, dp(52)));
        gap(root, 18);
    }

    private Spinner spinner(String[] options) {
        Spinner s = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(adapter);
        s.setBackground(shape(CARD, 10));
        return s;
    }

    private void addSpinner(LinearLayout root, String title, Spinner s) {
        root.addView(label(title, 13, WHITE, true));
        gap(root, 5);
        root.addView(s, new LinearLayout.LayoutParams(-1, dp(52)));
        gap(root, 18);
    }

    private void actionButton(LinearLayout root, String title, Runnable action) {
        Button b = new Button(this);
        b.setText(title);
        b.setTextColor(WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackground(shape(RED, 12));
        root.addView(b, new LinearLayout.LayoutParams(-1, dp(54)));
        b.setOnClickListener(v -> action.run());
    }

    private void addNavigation(LinearLayout root) {
        gap(root, 25);

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(dp(8), dp(8), dp(8), dp(8));
        nav.setBackground(shape(CARD, 14));

        Button home = new Button(this);
        home.setText("HOME");
        home.setTextColor(WHITE);
        home.setAllCaps(false);
        home.setTextSize(12);
        home.setBackground(shape(RED, 10));

        Button profile = new Button(this);
        profile.setText("HUNTER PROFILE");
        profile.setTextColor(WHITE);
        profile.setAllCaps(false);
        profile.setTextSize(12);
        profile.setBackground(shape(CARD, 10));

        nav.addView(home, new LinearLayout.LayoutParams(0, dp(48), 1));
        nav.addView(profile, new LinearLayout.LayoutParams(0, dp(48), 1));

        root.addView(nav);

        home.setOnClickListener(v -> showDashboard());
        profile.setOnClickListener(v -> showProfile());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        prefs = getSharedPreferences("hunter_profile", MODE_PRIVATE);

        if (prefs.getBoolean("registered", false)) {
            showDashboard();
        } else {
            showRegistration();
        }
    }

    private void showRegistration() {
        LinearLayout root = page(
            "CREATE YOUR HUNTER",
            "Register to begin your journey."
        );

        nicknameInput = field("Choose your nickname",
            android.text.InputType.TYPE_CLASS_TEXT);

        emailInput = field("Email address",
            android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS |
            android.text.InputType.TYPE_CLASS_TEXT);

        passwordInput = field("Create password",
            android.text.InputType.TYPE_CLASS_TEXT |
            android.text.TYPE_TEXT_VARIATION_PASSWORD);

        addField(root, "NICKNAME", nicknameInput);
        addField(root, "EMAIL ADDRESS", emailInput);
        addField(root, "PASSWORD", passwordInput);

        actionButton(root, "CONTINUE TO FITNESS ASSESSMENT", () -> {
            String nickname = nicknameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString();

            if (nickname.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,
                    "Complete all fields first.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailInput.setError("Enter a valid email address");
                return;
            }

            if (password.length() < 8) {
                passwordInput.setError("Use at least 8 characters");
                return;
            }

            prefs.edit()
                .putString("nickname", nickname)
                .putString("email", email)
                .apply();

            showAssessment();
        });
    }

    private void showAssessment() {
        LinearLayout root = page(
            "HUNTER ASSESSMENT",
            "Tell us about your current fitness level."
        );

        ageInput = field("Age in years",
            android.text.InputType.TYPE_CLASS_NUMBER);

        heightInput = field("Height in centimetres",
            android.text.InputType.TYPE_CLASS_NUMBER);

        weightInput = field("Weight in kilograms",
            android.text.InputType.TYPE_CLASS_NUMBER |
            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);

        levelSpinner = spinner(new String[] {
            "Beginner", "Intermediate", "Advanced"
        });

        goalSpinner = spinner(new String[] {
            "Build strength and muscle",
            "Lose weight",
            "Improve endurance",
            "All-round fitness"
        });

        addField(root, "AGE", ageInput);
        addField(root, "HEIGHT (CM)", heightInput);
        addField(root, "WEIGHT (KG)", weightInput);
        addSpinner(root, "CURRENT FITNESS LEVEL", levelSpinner);
        addSpinner(root, "PRIMARY FITNESS GOAL", goalSpinner);

        actionButton(root, "COMPLETE REGISTRATION", () -> {
            String age = ageInput.getText().toString().trim();
            String height = heightInput.getText().toString().trim();
            String weight = weightInput.getText().toString().trim();

            if (age.isEmpty() || height.isEmpty() || weight.isEmpty()) {
                Toast.makeText(this,
                    "Complete the assessment first.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int a = Integer.parseInt(age);
                double h = Double.parseDouble(height);
                double w = Double.parseDouble(weight);

                if (a < 13 || a > 100 || h < 100 || h > 250 ||
                    w < 25 || w > 350) {
                    Toast.makeText(this,
                        "Please check your assessment details.",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (Exception ex) {
                Toast.makeText(this,
                    "Enter valid numbers.", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit()
                .putString("age", age)
                .putString("height", height)
                .putString("weight", weight)
                .putString("fitness_level",
                    levelSpinner.getSelectedItem().toString())
                .putString("goal",
                    goalSpinner.getSelectedItem().toString())
                .putBoolean("registered", true)
                .apply();

            showDashboard();
        });
    }

    private void showDashboard() {
        String nickname = prefs.getString("nickname", "Hunter");
        String hunterName = "Hunter " + nickname;

        LinearLayout root = page(
            "WELCOME, HUNTER",
            hunterName
        );

        LinearLayout status = new LinearLayout(this);
        status.setOrientation(LinearLayout.VERTICAL);
        status.setPadding(dp(18), dp(18), dp(18), dp(18));
        status.setBackground(shape(CARD, 16));
        root.addView(status);

        status.addView(label("HUNTER STATUS", 12, RED, true));
        gap(status, 12);
        status.addView(label("LEVEL 01", 27, WHITE, true));
        gap(status, 6);
        status.addView(label("NOVICE HUNTER", 13, MUTED, true));
        gap(status, 16);
        status.addView(label("EXPERIENCE POINTS     0 / 100",
            12, WHITE, true));

        gap(root, 25);
        root.addView(label("YOUR FITNESS GOAL", 17, WHITE, true));
        gap(root, 10);
        root.addView(label(
            prefs.getString("goal", "All-round fitness"),
            15, RED, true
        ));

        gap(root, 25);
        root.addView(label("DAILY QUESTS", 17, WHITE, true));
        gap(root, 12);

        addQuest(root, "Complete your first workout", "+50 XP");
        addQuest(root, "Stay active today", "+25 XP");
        addQuest(root, "Complete your daily challenge", "+25 XP");

        gap(root, 25);
        root.addView(label("FITNESS PROGRAMS", 17, WHITE, true));
        gap(root, 12);

        addProgram(root, "STRENGTH", "Build strength and muscle");
        addProgram(root, "ENDURANCE", "Improve stamina and fitness");
        addProgram(root, "WEIGHT LOSS", "Build a healthier body");

        addNavigation(root);
    }

    private void showProfile() {
        String nickname = prefs.getString("nickname", "Hunter");
        String hunterName = "Hunter " + nickname;

        LinearLayout root = page(
            "HUNTER PROFILE",
            "YOUR PERSONAL HUNTER RECORD"
        );

        LinearLayout identity = new LinearLayout(this);
        identity.setOrientation(LinearLayout.VERTICAL);
        identity.setGravity(Gravity.CENTER);
        identity.setPadding(dp(20), dp(25), dp(20), dp(25));
        identity.setBackground(shape(CARD, 16));
        root.addView(identity);

        TextView avatar = label("H", 42, RED, true);
        avatar.setGravity(Gravity.CENTER);
        identity.addView(avatar);

        gap(identity, 12);
        identity.addView(label(hunterName, 23, WHITE, true));
        gap(identity, 6);
        identity.addView(label("NOVICE HUNTER", 12, RED, true));
        gap(identity, 12);
        identity.addView(label(
            prefs.getString("email", ""),
            13, MUTED, false
        ));

        gap(root, 22);

        root.addView(label("HUNTER PROGRESSION", 17, WHITE, true));
        gap(root, 12);

        LinearLayout progression = new LinearLayout(this);
        progression.setOrientation(LinearLayout.VERTICAL);
        progression.setPadding(dp(17), dp(17), dp(17), dp(17));
        progression.setBackground(shape(CARD, 14));
        root.addView(progression);

        progression.addView(label("LEVEL 01", 25, WHITE, true));
        gap(progression, 7);
        progression.addView(label("0 / 100 XP", 13, RED, true));
        gap(progression, 10);

        ProgressBar xp = new ProgressBar(this, null,
            android.R.attr.progressBarStyleHorizontal);
        xp.setMax(100);
        xp.setProgress(0);
        xp.setProgressTintList(
            android.content.res.ColorStateList.valueOf(RED));
        progression.addView(xp,
            new LinearLayout.LayoutParams(-1, dp(7)));

        gap(root, 24);
        root.addView(label("HUNTER ATTRIBUTES", 17, WHITE, true));
        gap(root, 5);
        root.addView(label(
            "Starting RPG attributes — not physical test results.",
            11, MUTED, false
        ));
        gap(root, 12);

        addAttribute(root, "STRENGTH", 10);
        addAttribute(root, "AGILITY", 10);
        addAttribute(root, "VITALITY", 10);
        addAttribute(root, "ENDURANCE", 10);

        gap(root, 24);
        root.addView(label("FITNESS ASSESSMENT", 17, WHITE, true));
        gap(root, 12);

        addInfo(root, "AGE",
            prefs.getString("age", "Not available") + " years");
        addInfo(root, "HEIGHT",
            prefs.getString("height", "Not available") + " cm");
        addInfo(root, "WEIGHT",
            prefs.getString("weight", "Not available") + " kg");
        addInfo(root, "FITNESS LEVEL",
            prefs.getString("fitness_level", "Not available"));
        addInfo(root, "PRIMARY GOAL",
            prefs.getString("goal", "Not available"));

        gap(root, 20);
        actionButton(root, "EDIT FITNESS ASSESSMENT", () -> showAssessment());

        addNavigation(root);
    }

    private void addAttribute(LinearLayout root, String name, int value) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(shape(CARD, 11));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(9);
        root.addView(card, params);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(row);

        row.addView(label(name, 13, WHITE, true),
            new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(label(String.valueOf(value), 14, RED, true));

        gap(card, 9);

        ProgressBar bar = new ProgressBar(this, null,
            android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgress(value);
        bar.setProgressTintList(
            android.content.res.ColorStateList.valueOf(RED));
        card.addView(bar, new LinearLayout.LayoutParams(-1, dp(5)));
    }

    private void addInfo(LinearLayout root, String title, String value) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(13), dp(14), dp(13));
        card.setBackground(shape(CARD, 10));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(8);
        root.addView(card, params);

        card.addView(label(title, 12, MUTED, true),
            new LinearLayout.LayoutParams(0, -2, 1));

        TextView info = label(value, 12, WHITE, true);
        info.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        card.addView(info);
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

        TextView quest = label(title, 13, WHITE, true);
        card.addView(quest, new LinearLayout.LayoutParams(0, -1, 1));
        card.addView(label(reward, 12, RED, true));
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

        card.addView(label(title, 14, RED, true));
        gap(card, 5);
        card.addView(label(description, 12, MUTED, false));
    }

    @Override
    public void onBackPressed() {
        if (prefs != null && prefs.getBoolean("registered", false)) {
            showDashboard();
        } else {
            super.onBackPressed();
        }
    }
}
