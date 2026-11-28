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

    private void addAttributeRow(
            LinearLayout parent,
            String label,
            String key) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 8, 0, 8);

        TextView value = text(
                label + ": " + getAttribute(key),
                15,
                WHITE
        );

        row.addView(value,
                new LinearLayout.LayoutParams(0, -2, 1));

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
                    .putInt(
                            "attribute_" + key,
                            getAttribute(key) + 1
                    )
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

        card.addView(text(
                "HUNTER ATTRIBUTES",
                16,
                GOLD
        ));

        card.addView(text(
                "Spend stat points to develop your Hunter.",
                13,
                GREY
        ));

        card.addView(text(
                "AVAILABLE STAT POINTS: " + getUnspentStatPoints(),
                15,
                RED
        ));

        addAttributeRow(card, "STRENGTH", "strength");
        addAttributeRow(card, "AGILITY", "agility");
        addAttributeRow(card, "VITALITY", "vitality");
        addAttributeRow(card, "ENDURANCE", "endurance");

        content.addView(card);
    }

    private void awardXP(int amount) {
        int oldLevel = getHunterLevel();

        prefs().edit()
                .putInt("total_xp", getTotalXP() + amount)
                .apply();

        int newLevel = getHunterLevel();

        Toast.makeText(
                this,
                "+" + amount + " XP ACQUIRED",
                Toast.LENGTH_LONG
        ).show();

        if (newLevel > oldLevel) {
            int pointsEarned = (newLevel - oldLevel) * 3;

            prefs().edit()
                    .putInt(
                            "stat_points",
                            getUnspentStatPoints() + pointsEarned
                    )
                    .apply();

            Toast.makeText(
                    this,
                    "LEVEL UP! LEVEL " + newLevel
                            + " — " + getHunterRank()
                            + " | +" + pointsEarned
                            + " STAT POINTS",
                    Toast.LENGTH_LONG
            ).show();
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
        root.addView(scroll,
                new LinearLayout.LayoutParams(-1, 0, 1));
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
        layout.addView(gap,
                new LinearLayout.LayoutParams(1, height));
    }

    private GradientDrawable panelBackground(
            int color,
            int stroke) {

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

        card.setBackground(
                panelBackground(CARD, Color.rgb(65, 35, 48))
        );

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
    }        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("DAILY DUNGEON"));
        content.addView(text("Complete all exercises to clear today's dungeon.",
                14, GREY));

        addStatusCard(content);

        String[] exercises = getWorkoutPool()[getDailyWorkoutIndex()];
        boolean alreadyCompleted = prefs()
                .getString("completed_date", "").equals(today());

        for (int i = 0; i < exercises.length; i++) {
            final String exercise = exercises[i];
            final int index = i;

            LinearLayout card = makeCard();
            card.addView(text("DUNGEON TASK " + (i + 1), 12, RED));
            card.addView(text(exercise, 18, WHITE));
            card.addView(text(getExerciseDetails(exercise), 14, GOLD));

            String logKey = "set_" + today() + "_" + index;
            int completedSets = prefs().getInt(logKey, 0);

            TextView progress = text(
                    "SETS COMPLETED: " + completedSets + " / " +
                            getWorkoutSets(),
                    13, GREY);
            card.addView(progress);

            Button demo = makeButton("VIEW MOVEMENT GUIDE");
            demo.setOnClickListener(v -> showExerciseDemo(exercise));
            card.addView(demo);

            Button logSet = makeButton("LOG COMPLETED SET");
            logSet.setEnabled(!alreadyCompleted &&
                    completedSets < getWorkoutSets());

            logSet.setOnClickListener(v -> {
                int updated = prefs().getInt(logKey, 0) + 1;
                prefs().edit().putInt(logKey, updated).apply();
                toast("Set recorded: " + updated);
                showWorkout();
            });

            card.addView(logSet);
            content.addView(card);
        }

        Button finish = makeButton("CLEAR DUNGEON");
        finish.setEnabled(!alreadyCompleted);
        finish.setOnClickListener(v -> {
            for (int i = 0; i < exercises.length; i++) {
                String key = "set_" + today() + "_" + i;
                if (prefs().getInt(key, 0) < getWorkoutSets()) {
                    toast("Complete all required sets first.");
                    return;
                }
            }
            completeDailyWorkout();
        });

        content.addView(finish);

        scroll.addView(content);
        addScrollableContent(scroll);
        addNavigation();
    }

    // EXERCISE INSTRUCTIONS

    private void showExerciseDemo(String exercise) {
        setupScreen();

        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("MOVEMENT GUIDE"));
        content.addView(text(exercise.toUpperCase(Locale.US),
                20, GOLD));

        String[] steps = getExerciseSteps(exercise);
        final int[] step = {0};

        LinearLayout card = makeCard();
        TextView instruction = text("", 18, WHITE);
        instruction.setGravity(Gravity.CENTER);
        instruction.setPadding(8, 25, 8, 25);
        card.addView(instruction);
        content.addView(card);

        instruction.setText("STEP 1 OF 3\n\n" + steps[0]);

        Button next = makeButton("NEXT STEP");
        next.setOnClickListener(v -> {
            step[0] = (step[0] + 1) % steps.length;
            instruction.setText(
                    "STEP " + (step[0] + 1) + " OF 3\n\n" +
                            steps[step[0]]);
        });
        content.addView(next);

        Button back = makeButton("BACK TO DUNGEON");
        back.setOnClickListener(v -> showWorkout());
        content.addView(back);

        scroll.addView(content);
        addScrollableContent(scroll);
    }

    private String[] getExerciseSteps(String exercise) {
        switch (exercise) {
            case "Push-ups":
                return new String[] {
                    "Start in a high plank position with hands slightly wider than shoulder-width.",
                    "Lower your chest towards the floor while keeping your body straight.",
                    "Push back up until your arms are extended."
                };

            case "Bodyweight Squats":
                return new String[] {
                    "Stand with feet around shoulder-width apart.",
                    "Bend your knees and hips, lowering yourself while keeping your chest lifted.",
                    "Push through your feet to return to standing."
                };

            case "Plank":
                return new String[] {
                    "Place your forearms on the floor and extend your legs behind you.",
                    "Keep your body in a straight line and tighten your core.",
                    "Hold the position while breathing steadily."
                };

            case "Jumping Jacks":
                return new String[] {
                    "Stand upright with feet together and arms by your sides.",
                    "Jump your feet apart while raising your arms overhead.",
                    "Jump back to the starting position."
                };

            case "Lunges":
            case "Reverse Lunges":
                return new String[] {
                    "Stand upright with feet hip-width apart.",
                    "Step forward or backward and lower until both knees bend comfortably.",
                    "Push through your front foot to return to standing, then switch legs."
                };

            case "Incline Push-ups":
                return new String[] {
                    "Place your hands on a stable elevated surface.",
                    "Keep your body straight and lower your chest towards the surface.",
                    "Push yourself back to the starting position."
                };

            case "Glute Bridges":
                return new String[] {
                    "Lie on your back with knees bent and feet flat on the floor.",
                    "Tighten your glutes and lift your hips.",
                    "Lower your hips slowly and repeat."
                };

            case "Mountain Climbers":
                return new String[] {
                    "Start in a high plank position.",
                    "Bring one knee towards your chest.",
                    "Alternate legs in a controlled movement."
                };

            case "High Knees":
                return new String[] {
                    "Stand upright with feet hip-width apart.",
                    "Raise one knee towards your chest.",
                    "Alternate knees while moving your arms naturally."
                };

            case "Wall Sit":
                return new String[] {
                    "Stand with your back against a wall.",
                    "Slide down until your knees are comfortably bent.",
                    "Hold the position while keeping your back against the wall."
                };

            case "Knee Push-ups":
                return new String[] {
                    "Start on your hands and knees.",
                    "Keep your body aligned from knees to head and lower your chest.",
                    "Push back up to the starting position."
                };

            case "Standing Calf Raises":
                return new String[] {
                    "Stand upright with feet hip-width apart.",
                    "Raise your heels and balance on the balls of your feet.",
                    "Lower your heels slowly back to the floor."
                };

            case "Pike Push-ups":
                return new String[] {
                    "Start in a downward-facing V position with hips raised.",
                    "Bend your elbows and lower your head towards the floor.",
                    "Push back up while maintaining the pike position."
                };

            case "Dead Bug":
                return new String[] {
                    "Lie on your back with arms raised and knees bent.",
                    "Extend one arm and the opposite leg while keeping your lower back stable.",
                    "Return to the starting position and alternate sides."
                };

            case "Burpees":
                return new String[] {
                    "Stand upright, squat down and place your hands on the floor.",
                    "Step or jump your feet back into a plank position.",
                    "Return your feet towards your hands and stand up."
                };

            default:
                return new String[] {
                    "Get into the starting position.",
                    "Perform the movement slowly and with control.",
                    "Return to the starting position and repeat."
                };
        }
    }

    // WORKOUT COMPLETION AND STREAKS

    private void completeDailyWorkout() {
        String lastWorkout = prefs().getString("completed_date", "");

        if (lastWorkout.equals(today())) {
            toast("Today's reward has already been claimed.");
            return;
        }

        int streak = prefs().getInt("streak", 0);

        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);

        String yesterdayString =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        .format(yesterday.getTime());

        if (lastWorkout.equals(yesterdayString)) {
            streak++;
        } else {
            streak = 1;
        }

        prefs().edit()
                .putString("completed_date", today())
                .putInt("streak", streak)
                .putInt("workout_count",
                        prefs().getInt("workout_count", 0) + 1)
                .apply();

        awardXP(WORKOUT_XP);
        toast("DUNGEON CLEARED! +" + WORKOUT_XP + " XP");
        showDashboard();
    }

    // HUNTER PROFILE

    private void showProfile() {
        setupScreen();

        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("HUNTER PROFILE"));
        content.addView(text(
                "HUNTER " + nickname.toUpperCase(Locale.US),
                18, GOLD));

        addStatusCard(content);
        addHunterAttributes(content);

        LinearLayout details = makeCard();
        details.addView(text("HUNTER INFORMATION", 15, GOLD));
        details.addView(text("EMAIL: " + email, 13, WHITE));
        details.addView(text("AGE: " +
                prefs().getString("age", "Not set"), 13, WHITE));
        details.addView(text("HEIGHT: " +
                prefs().getString("height", "Not set") + " cm",
                13, WHITE));
        details.addView(text("WEIGHT: " +
                prefs().getString("weight", "Not set") + " kg",
                13, WHITE));
        details.addView(text("FITNESS LEVEL: " +
                prefs().getString("fitness_level", "Not set"),
                13, WHITE));
        details.addView(text("PRIMARY GOAL: " +
                prefs().getString("goal", "Not set"),
                13, WHITE));
        content.addView(details);

        LinearLayout stats = makeCard();
        stats.addView(text("TRAINING RECORD", 15, GOLD));
        stats.addView(text("TOTAL XP: " + getTotalXP(), 14, WHITE));
        stats.addView(text("WORKOUTS COMPLETED: " +
                prefs().getInt("workout_count", 0), 14, WHITE));
        stats.addView(text("CURRENT STREAK: " +
                prefs().getInt("streak", 0) + " days", 14, WHITE));
        content.addView(stats);

        scroll.addView(content);
        addScrollableContent(scroll);
        addNavigation();
    }

    // WORKOUT HISTORY

    private void showHistory() {
        setupScreen();

        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("HUNTER RECORD"));
        content.addView(text(
                "Your training progress and achievements.",
                14, GREY));

        LinearLayout card = makeCard();
        card.addView(text("TOTAL EXPERIENCE", 14, GOLD));
        card.addView(text(getTotalXP() + " XP", 26, WHITE));
        card.addView(text("CURRENT LEVEL: " +
                getHunterLevel(), 15, RED));
        card.addView(text("CURRENT RANK: " +
                getHunterRank(), 15, GOLD));
        content.addView(card);

        LinearLayout workoutCard = makeCard();
        workoutCard.addView(text("TRAINING SUMMARY", 15, GOLD));
        workoutCard.addView(text("Completed workouts: " +
                prefs().getInt("workout_count", 0), 14, WHITE));
        workoutCard.addView(text("Current streak: " +
                prefs().getInt("streak", 0) + " days", 14, WHITE));
        workoutCard.addView(text("Last completed: " +
                prefs().getString("completed_date", "No workouts yet"),
                14, WHITE));
        content.addView(workoutCard);

        scroll.addView(content);
        addScrollableContent(scroll);
        addNavigation();
    }

    // NAVIGATION

    private void addNavigation() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0, 8, 0, 0);

        Button home = makeNavButton("HOME");
        home.setOnClickListener(v -> showDashboard());
        nav.addView(home, new LinearLayout.LayoutParams(0, -2, 1));

        Button workout = makeNavButton("DUNGEON");
        workout.setOnClickListener(v -> showWorkout());
        nav.addView(workout, new LinearLayout.LayoutParams(0, -2, 1));

        Button history = makeNavButton("RECORD");
        history.setOnClickListener(v -> showHistory());
        nav.addView(history, new LinearLayout.LayoutParams(0, -2, 1));

        Button profile = makeNavButton("HUNTER");
        profile.setOnClickListener(v -> showProfile());
        nav.addView(profile, new LinearLayout.LayoutParams(0, -2, 1));

        root.addView(nav);
    }

    private Button makeNavButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(10);
        button.setTextColor(WHITE);
        button.setAllCaps(false);
        button.setPadding(2, 4, 2, 4);
        button.setBackground(panelBackground(CARD, RED));
        return button;
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}    private void showWorkout() {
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
