
package com.hunternyx.system;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Calendar;

public class MainActivity extends Activity {

    private static final String PREFS = "TheSystemPrefs";
    private static final int WORKOUT_XP = 15;

    private LinearLayout root;
    private String nickname;
    private String email;

    private final int BACKGROUND = Color.rgb(7, 8, 13);
    private final int CARD = Color.rgb(19, 21, 31);
    private final int RED = Color.rgb(225, 35, 58);
    private final int WHITE = Color.WHITE;
    private final int GREY = Color.rgb(160, 165, 180);
    private final int GOLD = Color.rgb(240, 190, 75);

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .format(new Date());
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        if (prefs().getBoolean("registered", false)) {
            nickname = prefs().getString("nickname", "Hunter");
            email = prefs().getString("email", "");
            initializeHunterAttributes();
            showDashboard();
        } else {
            showRegistration();
        }
    }

    // XP AND LEVEL PROGRESSION

    private int getTotalXP() {
        return prefs().getInt("total_xp", 0);
    }

    private int xpNeededForLevel(int level) {
        return 100 + ((level - 1) * 25);
    }

    private int getHunterLevel() {
        int xp = getTotalXP();
        int level = 1;

        while (xp >= xpNeededForLevel(level)) {
            xp -= xpNeededForLevel(level);
            level++;
        }
        return level;
    }

    private int getXPIntoLevel() {
        int xp = getTotalXP();

        for (int level = 1; level < getHunterLevel(); level++) {
            xp -= xpNeededForLevel(level);
        }
        return xp;
    }

    private String getHunterRank() {
        int level = getHunterLevel();

        if (level >= 51) return "NATIONAL LEVEL";
        if (level >= 41) return "S-RANK";
        if (level >= 31) return "A-RANK";
        if (level >= 21) return "B-RANK";
        if (level >= 11) return "C-RANK";
        if (level >= 6) return "D-RANK";
        return "E-RANK";
    }

    // HUNTER ATTRIBUTES

    private int getAttribute(String key) {
        return prefs().getInt("attribute_" + key, 5);
    }

    private int getUnspentStatPoints() {
        return prefs().getInt("stat_points", 0);
    }

    private void initializeHunterAttributes() {
        if (prefs().getBoolean("attributes_initialized", false)) return;

        int startingPoints = Math.max(0, (getHunterLevel() - 1) * 3);
        prefs().edit()
                .putInt("attribute_strength", 5)
                .putInt("attribute_agility", 5)
                .putInt("attribute_vitality", 5)
                .putInt("attribute_endurance", 5)
                .putInt("stat_points", startingPoints)
                .putBoolean("attributes_initialized", true)
                .apply();
    }

    private void addAttributeRow(LinearLayout parent,
                                String label, String key) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 8, 0, 8);

        TextView value = text(label + ": " + getAttribute(key),
                15, WHITE);
        row.addView(value, new LinearLayout.LayoutParams(0, -2, 1));

        Button upgrade = makeButton("+1");
        upgrade.setTextSize(13);
        upgrade.setMinWidth(80);
        upgrade.setEnabled(getUnspentStatPoints() > 0);
        upgrade.setOnClickListener(v -> {
            int points = getUnspentStatPoints();
            if (points <= 0) {
                toast("No stat points available. Level up to earn more.");
                return;
            }

            prefs().edit()
                    .putInt("attribute_" + key, getAttribute(key) + 1)
                    .putInt("stat_points", points - 1)
                    .apply();

            showProfile();
            toast(label + " increased!");
        });

        row.addView(upgrade);
        parent.addView(row);
    }

    private void addHunterAttributes(LinearLayout content) {
        LinearLayout card = makeCard();
        card.addView(text("HUNTER ATTRIBUTES", 16, GOLD));
        card.addView(text(
                "Spend stat points to develop your Hunter.",
                13, GREY));
        card.addView(text(
                "AVAILABLE STAT POINTS: " + getUnspentStatPoints(),
                15, RED));

        addAttributeRow(card, "STRENGTH", "strength");
        addAttributeRow(card, "AGILITY", "agility");
        addAttributeRow(card, "VITALITY", "vitality");
        addAttributeRow(card, "ENDURANCE", "endurance");

        content.addView(card);
    }

    private void awardXP(int amount) {
        int oldLevel = getHunterLevel();
        prefs().edit().putInt("total_xp", getTotalXP() + amount).apply();

        int newLevel = getHunterLevel();

        Toast.makeText(this, "+" + amount + " XP ACQUIRED",
                Toast.LENGTH_LONG).show();

        if (newLevel > oldLevel) {
            int pointsEarned = (newLevel - oldLevel) * 3;
            prefs().edit()
                    .putInt("stat_points",
                            getUnspentStatPoints() + pointsEarned)
                    .apply();

            Toast.makeText(this,
                    "LEVEL UP! LEVEL " + newLevel + " — " + getHunterRank()
                            + " | +" + pointsEarned + " STAT POINTS",
                    Toast.LENGTH_LONG).show();
        }
    }

    // RPG SCREEN DESIGN

    private void setupScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BACKGROUND);
        root.setPadding(18, 12, 18, 12);
        setContentView(root);

        AlphaAnimation entrance = new AlphaAnimation(0f, 1f);
        entrance.setDuration(350);
        root.startAnimation(entrance);
    }

    private ScrollView createScrollView() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        return scroll;
    }

    private LinearLayout createContent() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(3, 8, 3, 18);
        return content;
    }

    private void addScrollableContent(ScrollView scroll) {
        root.addView(scroll, new LinearLayout.LayoutParams(
                -1, 0, 1));
    }

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    private TextView heading(String value) {
        TextView view = text(value, 21, WHITE);
        view.setTypeface(null, Typeface.BOLD);
        view.setPadding(0, 19, 0, 10);
        return view;
    }

    private void space(LinearLayout layout, int height) {
        View gap = new View(this);
        layout.addView(gap, new LinearLayout.LayoutParams(1, height));
    }

    private GradientDrawable panelBackground(int color, int stroke) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(18);
        bg.setStroke(1, stroke);
        return bg;
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(15, 14, 15, 14);
        card.setBackground(panelBackground(CARD, Color.rgb(65, 35, 48)));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 7, 0, 7);
        card.setLayoutParams(params);
        return card;
    }

    private Button makeButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(WHITE);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setMinHeight(48);
        button.setBackground(panelBackground(RED, RED));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 8, 0, 8);
        button.setLayoutParams(params);
        return button;
    }

    private EditText field(String hint, int type) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setHintTextColor(GREY);
        input.setTextColor(WHITE);
        input.setTextSize(15);
        input.setSingleLine(true);
        input.setInputType(type);
        input.setPadding(14, 11, 14, 11);
        input.setBackground(panelBackground(CARD, GREY));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 7, 0, 7);
        input.setLayoutParams(params);
        return input;
    }

    private void addStatusCard(LinearLayout content) {
        LinearLayout card = makeCard();

        TextView label = text("HUNTER STATUS  //  " + getHunterRank(),
                14, GOLD);
        label.setTypeface(null, Typeface.BOLD);
        card.addView(label);

        TextView level = text("LEVEL " +
                String.format(Locale.US, "%02d", getHunterLevel()),
                30, RED);
        level.setTypeface(null, Typeface.BOLD);
        card.addView(level);

        card.addView(text("TOTAL EXPERIENCE: " + getTotalXP() + " XP",
                13, GREY));

        int needed = xpNeededForLevel(getHunterLevel());
        int current = getXPIntoLevel();

        card.addView(text("NEXT LEVEL: " + current + " / " + needed + " XP",
                14, WHITE));

        ProgressBar progress = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        progress.setMax(needed);
        progress.setProgress(current);
        card.addView(progress);

        content.addView(card);
    }

    // REGISTRATION

    private void showRegistration() {
        setupScreen();
        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        TextView logo = text("THE SYSTEM", 34, RED);
        logo.setGravity(Gravity.CENTER);
        logo.setTypeface(null, Typeface.BOLD);
        content.addView(logo);

        TextView subtitle = text("AWAKEN. TRAIN. ASCEND.",
                12, GOLD);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle);

        space(content, 25);
        content.addView(heading("HUNTER REGISTRATION"));
        content.addView(text("Create your identity to enter the system.",
                14, GREY));

        EditText nick = field("Hunter nickname", InputType.TYPE_CLASS_TEXT);
        EditText mail = field("Email address",
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText pass = field("Create password (8 characters minimum)",
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD);

        content.addView(nick);
        content.addView(mail);
        content.addView(pass);

        Button next = makeButton("AWAKEN AS A HUNTER");
        next.setOnClickListener(v -> {
            String n = nick.getText().toString().trim();
            String e = mail.getText().toString().trim();
            String p = pass.getText().toString();

            if (n.isEmpty() || e.isEmpty() || p.isEmpty()) {
                toast("Complete all fields first.");
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                toast("Enter a valid email address.");
                return;
            }
            if (p.length() < 8) {
                toast("Password must contain at least 8 characters.");
                return;
            }

            nickname = n;
            email = e;

            prefs().edit()
                    .putString("nickname", n)
                    .putString("email", e)
                    .apply();

            showAssessment();
        });

        content.addView(next);
        scroll.addView(content);
        addScrollableContent(scroll);
    }

    // FITNESS ASSESSMENT

    private void showAssessment() {
        setupScreen();
        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("INITIAL HUNTER ASSESSMENT"));
        content.addView(text("Your starting profile helps set training difficulty.",
                14, GREY));

        EditText age = field("Age", InputType.TYPE_CLASS_NUMBER);
        EditText height = field("Height in centimetres",
                InputType.TYPE_CLASS_NUMBER);
        EditText weight = field("Weight in kilograms",
                InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL);

        content.addView(age);
        content.addView(height);
        content.addView(weight);

        content.addView(heading("CURRENT FITNESS LEVEL"));
        String[] fitness = {"Beginner", "Intermediate", "Advanced"};
        final String[] selectedFitness = {"Beginner"};

        for (String option : fitness) {
            Button b = makeButton(option);
            b.setOnClickListener(v -> {
                selectedFitness[0] = option;
                toast("Fitness level: " + option);
            });
            content.addView(b);
        }

        content.addView(heading("PRIMARY OBJECTIVE"));
        String[] goals = {"Build Strength", "Lose Weight",
                "Improve Endurance", "Overall Fitness"};
        final String[] selectedGoal = {"Overall Fitness"};

        for (String option : goals) {
            Button b = makeButton(option);
            b.setOnClickListener(v -> {
                selectedGoal[0] = option;
                toast("Goal: " + option);
            });
            content.addView(b);
        }

        Button finish = makeButton("COMPLETE ASSESSMENT");
        finish.setOnClickListener(v -> {
            try {
                String a = age.getText().toString().trim();
                String h = height.getText().toString().trim();
                String w = weight.getText().toString().trim();

                if (a.isEmpty() || h.isEmpty() || w.isEmpty()) {
                    toast("Complete all assessment fields.");
                    return;
                }

                int av = Integer.parseInt(a);
                double hv = Double.parseDouble(h);
                double wv = Double.parseDouble(w);

                if (av < 13 || av > 100 || hv < 100 || hv > 250
                        || wv < 25 || wv > 350) {
                    toast("Check your assessment values.");
                    return;
                }

                prefs().edit()
                        .putString("age", a)
                        .putString("height", h)
                        .putString("weight", w)
                        .putString("fitness_level", selectedFitness[0])
                        .putString("goal", selectedGoal[0])
                        .putBoolean("registered", true)
                        .apply();

                initializeHunterAttributes();
                showDashboard();
            } catch (NumberFormatException ex) {
                toast("Enter valid numbers.");
            }
        });

        content.addView(finish);
        scroll.addView(content);
        addScrollableContent(scroll);
    }

    // DASHBOARD

    private void showDashboard() {
        setupScreen();
        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("THE SYSTEM"));
        content.addView(text("WELCOME BACK, HUNTER " +
                nickname.toUpperCase(Locale.US), 14, GREY));

        addStatusCard(content);

        LinearLayout mission = makeCard();
        mission.addView(text("DAILY HUNT", 13, GOLD));
        mission.addView(text("A new training mission awaits.",
                18, WHITE));
        mission.addView(text("Complete today's workout to claim 15 XP.",
                13, GREY));
        content.addView(mission);

        content.addView(heading("SYSTEM QUESTS"));
        addQuest(content, "Complete today's workout",
                prefs().getString("completed_date", "").equals(today())
                        ? "COMPLETED" : "REWARD: 15 XP");

        addQuest(content, "Maintain your training streak",
                "Current streak: " +
                prefs().getInt("streak", 0) + " days");

        addQuest(content, "Hunter rank",
                "Current designation: " + getHunterRank());

        content.addView(heading("TRAINING GATES"));

        addProgramme(content, "STRENGTH GATE",
                "Build power through resistance training.");
        addProgramme(content, "ENDURANCE GATE",
                "Improve stamina and conditioning.");
        addProgramme(content, "AGILITY GATE",
                "Improve control, balance and movement.");

        Button enter = makeButton("ENTER TODAY'S DUNGEON");
        enter.setOnClickListener(v -> showWorkout());
        content.addView(enter);

        scroll.addView(content);
        addScrollableContent(scroll);
        addNavigation();
    }

    private void addQuest(LinearLayout parent, String name, String reward) {
        LinearLayout card = makeCard();
        card.addView(text(name, 15, WHITE));
        card.addView(text(reward, 13, RED));
        parent.addView(card);
    }

    private void addProgramme(LinearLayout parent,
                              String name, String description) {
        LinearLayout card = makeCard();
        card.addView(text(name, 16, GOLD));
        card.addView(text(description, 13, GREY));
        parent.addView(card);
    }

    // DAILY WORKOUT GENERATOR

    private String[][] getWorkoutPool() {
        return new String[][] {
            {"Push-ups", "Bodyweight Squats", "Plank", "Jumping Jacks"},
            {"Lunges", "Incline Push-ups", "Glute Bridges", "Mountain Climbers"},
            {"High Knees", "Wall Sit", "Knee Push-ups", "Standing Calf Raises"},
            {"Reverse Lunges", "Pike Push-ups", "Dead Bug", "Burpees"}
        };
    }

    private int getDailyWorkoutIndex() {
        try {
            java.text.SimpleDateFormat format =
                    new java.text.SimpleDateFormat("yyyyMMdd", Locale.US);
            return (int) (Long.parseLong(format.format(new Date())) % 4);
        } catch (Exception e) {
            return 0;
        }
    }

    private int getWorkoutSets() {
        return Math.min(3 + ((getHunterLevel() - 1) / 5), 8);
    }

    private int getWorkoutReps() {
        return Math.min(8 + ((getHunterLevel() - 1) * 2), 30);
    }

    private int getWorkoutDuration() {
        return Math.min(20 + ((getHunterLevel() - 1) * 5), 90);
    }

    private String getExerciseDetails(String name) {
        if (name.equals("Plank") || name.equals("Wall Sit")) {
            return getWorkoutSets() + " sets × " +
                    getWorkoutDuration() + " seconds";
        }
        return getWorkoutSets() + " sets × " +
                getWorkoutReps() + " reps";
    }

    // WORKOUT CENTRE

    private void showWorkout() {
        setupScreen();

        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("DAILY DUNGEON"));
        content.addView(text("HUNTER TRAINING MISSION", 13, GOLD));

        String completedDate =
                prefs().getString("completed_date", "");

        boolean alreadyCompleted = completedDate.equals(today());

        LinearLayout reward = makeCard();
        reward.addView(text("MISSION REWARD", 13, GREY));
        reward.addView(text("+" + WORKOUT_XP + " XP", 30, RED));
        reward.addView(text(
                "Difficulty increases as your Hunter level rises.",
                13, WHITE));
        content.addView(reward);

        content.addView(heading("TODAY'S EXERCISES"));

        String[] exercises = getWorkoutPool()[getDailyWorkoutIndex()];
        int sets = getWorkoutSets();

        content.addView(text(
                "DIFFICULTY: LEVEL " + getHunterLevel(),
                13, GOLD));

        ProgressBar overallProgress = new ProgressBar(
                this, null,
                android.R.attr.progressBarStyleHorizontal);
        overallProgress.setMax(exercises.length * sets);
        content.addView(overallProgress);

        TextView progressLabel = text(
                "0 / " + (exercises.length * sets) + " SETS COMPLETED",
                13, GREY);
        content.addView(progressLabel);

        int[] totalLogged = {0};

        for (int i = 0; i < exercises.length; i++) {
            final int exerciseIndex = i;
            String exerciseName = exercises[i];

            LinearLayout card = makeCard();

            TextView name = text(
                    "◆ " + exerciseName.toUpperCase(Locale.US),
                    17, RED);
            name.setTypeface(null, Typeface.BOLD);
            card.addView(name);

            card.addView(text(
                    getExerciseDetails(exerciseName),
                    13, GREY));

            TextView demonstration = text(
                    getExerciseStep(exerciseName, 0),
                    14, WHITE);
            demonstration.setPadding(0, 12, 0, 12);
            card.addView(demonstration);

            Button demoButton = makeButton("SHOW NEXT MOVEMENT STEP");
            final int[] step = {0};

            demoButton.setOnClickListener(v -> {
                step[0] = (step[0] + 1) % 3;
                demonstration.setText(
                        getExerciseStep(exerciseName, step[0]));
                demonstration.animate().alpha(0.3f).setDuration(100)
                        .withEndAction(() ->
                                demonstration.animate().alpha(1f)
                                        .setDuration(180).start())
                        .start();
            });

            card.addView(demoButton);

            int savedSets = prefs().getInt(
                    "sets_" + today() + "_" + i, 0);

            final int[] completedSets = {
                    Math.min(savedSets, sets)
            };

            totalLogged[0] += completedSets[0];

            TextView setLabel = text(
                    "SETS COMPLETED: " + completedSets[0] + " / " + sets,
                    14, WHITE);
            card.addView(setLabel);

            ProgressBar exerciseProgress = new ProgressBar(
                    this, null,
                    android.R.attr.progressBarStyleHorizontal);
            exerciseProgress.setMax(sets);
            exerciseProgress.setProgress(completedSets[0]);
            card.addView(exerciseProgress);

            Button logSet = makeButton("LOG COMPLETED SET");
            logSet.setEnabled(!alreadyCompleted &&
                    completedSets[0] < sets);

            logSet.setOnClickListener(v -> {
                if (completedSets[0] >= sets) return;

                completedSets[0]++;

                prefs().edit()
                        .putInt("sets_" + today() + "_" +
                                exerciseIndex, completedSets[0])
                        .apply();

                setLabel.setText(
                        "SETS COMPLETED: " +
                        completedSets[0] + " / " + sets);

                exerciseProgress.setProgress(completedSets[0]);

                totalLogged[0]++;
                overallProgress.setProgress(totalLogged[0]);

                progressLabel.setText(
                        totalLogged[0] + " / " +
                        (exercises.length * sets) +
                        " SETS COMPLETED");

                if (completedSets[0] >= sets) {
                    logSet.setText("EXERCISE CLEARED");
                    logSet.setEnabled(false);
                    toast(exerciseName + " completed!");
                }
            });

            card.addView(logSet);
            content.addView(card);
        }

        overallProgress.setProgress(totalLogged[0]);
        progressLabel.setText(
                totalLogged[0] + " / " +
                (exercises.length * sets) + " SETS COMPLETED");

        Button complete = makeButton(
                alreadyCompleted
                        ? "TODAY'S MISSION CLEARED"
                        : "CLAIM MISSION REWARD");

        complete.setEnabled(!alreadyCompleted);

        complete.setOnClickListener(v -> {
            int required = exercises.length * sets;

            if (totalLogged[0] < required) {
                toast("Complete every set before claiming your reward.");
                return;
            }

            if (prefs().getString("completed_date", "")
                    .equals(today())) {
                toast("Today's reward has already been claimed.");
                return;
            }

            recordWorkout();

            prefs().edit()
                    .putString("completed_date", today())
                    .apply();

            awardXP(WORKOUT_XP);

            complete.setText("MISSION CLEARED");
            complete.setEnabled(false);

            content.addView(text(
                    "MISSION COMPLETE! +" + WORKOUT_XP + " XP",
                    21, GOLD));

            content.addView(text(
                    "HUNTER LEVEL: " + getHunterLevel() +
                    "  |  RANK: " + getHunterRank(),
                    15, WHITE));

            toast("Daily dungeon cleared!");
        });

        content.addView(complete);

        scroll.addView(content);
        addScrollableContent(scroll);
        addNavigation();
    }

    // EXERCISE MOVEMENT INSTRUCTIONS

    private String getExerciseStep(String exercise, int step) {
        String[][] instructions = {
            {
                "START: Place your hands shoulder-width apart. Keep your body straight.",
                "LOWER: Bend your elbows and lower your chest under control.",
                "PUSH: Press through your hands and return to the starting position."
            },
            {
                "START: Stand upright with feet around shoulder-width apart.",
                "LOWER: Bend your knees and push your hips backwards.",
                "RISE: Push through your feet and return to standing."
            },
            {
                "START: Place your forearms on the floor and extend your legs.",
                "HOLD: Keep your body straight and tighten your core.",
                "FINISH: Lower your knees carefully when your time is complete."
            },
            {
                "START: Stand upright with arms by your sides.",
                "OPEN: Jump your feet apart while raising your arms overhead.",
                "CLOSE: Jump back to the starting position."
            },
            {
                "START: Stand upright with feet apart.",
                "STEP: Move one foot backwards and lower your body.",
                "RETURN: Push through your front foot and stand upright."
            },
            {
                "START: Place your hands on a stable elevated surface.",
                "LOWER: Bend your elbows and bring your chest towards the surface.",
                "PUSH: Extend your arms and return to the starting position."
            },
            {
                "START: Lie on your back with knees bent.",
                "LIFT: Raise your hips while keeping your shoulders on the floor.",
                "LOWER: Return your hips to the floor slowly."
            },
            {
                "START: Begin in a strong plank position.",
                "DRIVE: Bring one knee towards your chest.",
                "SWITCH: Alternate legs in a controlled movement."
            },
            {
                "START: Stand upright with feet hip-width apart.",
                "LIFT: Raise your knees alternately towards your waist.",
                "CONTINUE: Keep a steady rhythm and land softly."
            },
            {
                "START: Stand with your back against a wall.",
                "LOWER: Slide down until your knees are bent comfortably.",
                "HOLD: Keep your back against the wall and maintain the position."
            },
            {
                "START: Kneel on the floor and place hands shoulder-width apart.",
                "LOWER: Bend your elbows and lower your chest carefully.",
                "PUSH: Press back up while keeping your body aligned."
            },
            {
                "START: Stand with feet hip-width apart.",
                "RAISE: Lift your heels and rise onto the balls of your feet.",
                "LOWER: Slowly bring your heels back down."
            },
            {
                "START: Stand upright with your feet together.",
                "STEP: Step one foot backwards and lower into a lunge.",
                "RETURN: Push through the front foot and switch sides."
            },
            {
                "START: Begin in a downward-facing position with hips raised.",
                "LOWER: Bend your elbows and bring your head towards the floor.",
                "PUSH: Press back up while maintaining control."
            },
            {
                "START: Lie on your back with arms raised and knees bent.",
                "EXTEND: Slowly extend the opposite arm and leg.",
                "RETURN: Bring them back and alternate sides."
            },
            {
                "START: Stand upright with feet shoulder-width apart.",
                "LOWER: Place hands on the floor and step or jump backwards.",
                "RETURN: Bring your feet forward and stand up carefully."
            }
        };

        String[] names = {
            "Push-ups", "Bodyweight Squats", "Plank",
            "Jumping Jacks", "Lunges", "Incline Push-ups",
            "Glute Bridges", "Mountain Climbers", "High Knees",
            "Wall Sit", "Knee Push-ups", "Standing Calf Raises",
            "Reverse Lunges", "Pike Push-ups", "Dead Bug", "Burpees"
        };

        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(exercise)) {
                return instructions[i][step];
            }
        }

        return "Move slowly, maintain control and stop if you feel pain.";
    }

    // WORKOUT HISTORY AND STREAK

    private void recordWorkout() {
        String lastDate = prefs().getString("last_workout_date", "");
        int streak = prefs().getInt("streak", 0);

        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);

        String yesterdayString =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        .format(yesterday.getTime());

        if (lastDate.equals(yesterdayString)) {
            streak++;
        } else if (!lastDate.equals(today())) {
            streak = 1;
        }

        String history = prefs().getString("workout_history", "");
        String entry = today() + " - Daily workout - 15 XP\n";

        prefs().edit()
                .putString("last_workout_date", today())
                .putInt("streak", streak)
                .putInt("workout_count",
                        prefs().getInt("workout_count", 0) + 1)
                .putString("workout_history", entry + history)
                .apply();
    }

    // HUNTER PROFILE

    private void showProfile() {
        setupScreen();

        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("HUNTER PROFILE"));

        content.addView(text(
                "HUNTER " + nickname.toUpperCase(Locale.US),
                22, RED));

        content.addView(text(email, 13, GREY));

        addStatusCard(content);

        addHunterAttributes(content);

        LinearLayout stats = makeCard();
        stats.addView(text("HUNTER RECORD", 15, GOLD));
        stats.addView(text(
                "WORKOUTS COMPLETED: " +
                prefs().getInt("workout_count", 0),
                14, WHITE));
        stats.addView(text(
                "CURRENT STREAK: " +
                prefs().getInt("streak", 0) + " DAYS",
                14, WHITE));
        stats.addView(text(
                "TOTAL EXPERIENCE: " + getTotalXP() + " XP",
                14, WHITE));
        content.addView(stats);

        content.addView(heading("WORKOUT HISTORY"));

        String history = prefs().getString(
                "workout_history", "");

        LinearLayout historyCard = makeCard();

        historyCard.addView(text(
                history.isEmpty()
                        ? "No completed workouts yet."
                        : history,
                13, WHITE));

        content.addView(historyCard);

        content.addView(heading("FITNESS ASSESSMENT"));

        LinearLayout assessment = makeCard();

        addInfo(assessment, "Age", saved("age"));
        addInfo(assessment, "Height", saved("height") + " cm");
        addInfo(assessment, "Weight", saved("weight") + " kg");
        addInfo(assessment, "Fitness level", saved("fitness_level"));
        addInfo(assessment, "Goal", saved("goal"));

        content.addView(assessment);

        Button edit = makeButton("EDIT FITNESS ASSESSMENT");
        edit.setOnClickListener(v -> showAssessment());
        content.addView(edit);

        scroll.addView(content);
        addScrollableContent(scroll);
        addNavigation();
    }

    private void addInfo(LinearLayout parent,
                         String label, String value) {
        TextView line = text(label + ": " + value, 14, WHITE);
        line.setPadding(0, 6, 0, 6);
        parent.addView(line);
    }

    private String saved(String key) {
        return prefs().getString(key, "Not provided");
    }

    // BOTTOM NAVIGATION

    private void addNavigation() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setBackground(panelBackground(CARD, RED));

        String[] labels = {"HOME", "DUNGEON", "HUNTER"};

        for (String label : labels) {
            Button button = new Button(this);
            button.setText(label);
            button.setTextColor(WHITE);
            button.setTextSize(12);
            button.setAllCaps(false);

            button.setOnClickListener(v -> {
                if (label.equals("HOME")) {
                    showDashboard();
                } else if (label.equals("DUNGEON")) {
                    showWorkout();
                } else {
                    showProfile();
                }
            });

            nav.addView(button, new LinearLayout.LayoutParams(
                    0, -2, 1));
        }

        root.addView(nav);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        if (prefs().getBoolean("registered", false)) {
            showDashboard();
        } else {
            showRegistration();
        }
    }
}
