
package com.hunternyx.system;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String PREFS = "TheSystemPrefs";
    private static final int WORKOUT_XP = 50;

    private LinearLayout root;

    private EditText nicknameInput;
    private EditText emailInput;
    private EditText passwordInput;

    private EditText ageInput;
    private EditText heightInput;
    private EditText weightInput;

    private String nickname;
    private String email;

    private final int BACKGROUND = Color.rgb(10, 10, 14);
    private final int CARD = Color.rgb(23, 23, 31);
    private final int RED = Color.rgb(220, 35, 55);
    private final int WHITE = Color.WHITE;
    private final int GREY = Color.rgb(165, 165, 175);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        boolean registered = getPreferencesStore()
                .getBoolean("registered", false);

        if (registered) {
            nickname = getPreferencesStore()
                    .getString("nickname", "Hunter");

            email = getPreferencesStore()
                    .getString("email", "");

            showDashboard();
        } else {
            showRegistration();
        }
    }

    private android.content.SharedPreferences getPreferencesStore() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    // XP AND LEVEL SYSTEM

    private int getTotalXP() {
        return getPreferencesStore().getInt("total_xp", 0);
    }

    private int getHunterLevel() {
        return (getTotalXP() / 100) + 1;
    }

    private int getCurrentLevelXP() {
        return getTotalXP() % 100;
    }

    private void awardXP(int amount) {
        int oldLevel = getHunterLevel();
        int newTotal = getTotalXP() + amount;

        getPreferencesStore().edit()
                .putInt("total_xp", newTotal)
                .apply();

        int newLevel = getHunterLevel();

        Toast.makeText(
                this,
                "+" + amount + " XP EARNED!",
                Toast.LENGTH_LONG
        ).show();

        if (newLevel > oldLevel) {
            Toast.makeText(
                    this,
                    "LEVEL UP! YOU ARE NOW LEVEL " + newLevel,
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // SCREEN SETUP

    private void setupScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BACKGROUND);
        root.setPadding(20, 20, 20, 20);

        setContentView(root);
    }

    private ScrollView createScrollView() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        return scrollView;
    }

    private LinearLayout createContent() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(4, 10, 4, 20);
        return content;
    }

    private void addScrollableContent(ScrollView scroll) {
        root.addView(
                scroll,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );
    }

    // UI COMPONENTS

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    private TextView heading(String value) {
        TextView view = text(value, 25, WHITE);
        view.setTypeface(null, Typeface.BOLD);
        view.setPadding(0, 18, 0, 12);
        return view;
    }

    private EditText field(String hint, int inputType) {
        EditText editText = new EditText(this);

        editText.setHint(hint);
        editText.setHintTextColor(GREY);
        editText.setTextColor(WHITE);
        editText.setTextSize(15);
        editText.setSingleLine(true);
        editText.setInputType(inputType);
        editText.setPadding(15, 12, 15, 12);

        GradientDrawable background = new GradientDrawable();
        background.setColor(CARD);
        background.setCornerRadius(14);
        background.setStroke(1, Color.rgb(65, 65, 75));

        editText.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 8, 0, 8);
        editText.setLayoutParams(params);

        return editText;
    }

    private Button makeButton(String label) {
        Button button = new Button(this);

        button.setText(label);
        button.setTextColor(WHITE);
        button.setTextSize(14);
        button.setAllCaps(false);

        GradientDrawable background = new GradientDrawable();
        background.setColor(RED);
        background.setCornerRadius(14);

        button.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 12, 0, 12);
        button.setLayoutParams(params);

        return button;
    }

    private void addSpace(LinearLayout layout, int height) {
        View space = new View(this);

        layout.addView(
                space,
                new LinearLayout.LayoutParams(1, height)
        );
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 14, 16, 14);

        GradientDrawable background = new GradientDrawable();
        background.setColor(CARD);
        background.setCornerRadius(18);
        background.setStroke(1, Color.rgb(48, 48, 60));

        card.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 8, 0, 8);
        card.setLayoutParams(params);

        return card;
    }

    private void addStatusCard(LinearLayout content) {
        LinearLayout statusCard = makeCard();

        statusCard.addView(heading("HUNTER STATUS"));

        statusCard.addView(text(
                "LEVEL " + String.format("%02d", getHunterLevel()),
                23,
                RED
        ));

        statusCard.addView(text(
                "TOTAL XP: " + getTotalXP(),
                15,
                WHITE
        ));

        statusCard.addView(text(
                "XP: " + getCurrentLevelXP() + " / 100",
                16,
                WHITE
        ));

        ProgressBar progress = new ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
        );

        progress.setMax(100);
        progress.setProgress(getCurrentLevelXP());

        statusCard.addView(progress);
        content.addView(statusCard);
    }

    // REGISTRATION

    private void showRegistration() {
        setupScreen();

        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        TextView logo = text("THE SYSTEM", 30, RED);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setGravity(Gravity.CENTER);
        content.addView(logo);

        TextView subtitle = text(
                "YOUR JOURNEY STARTS HERE",
                12,
                GREY
        );

        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle);

        addSpace(content, 35);

        content.addView(heading("Hunter Registration"));

        content.addView(text(
                "Create your hunter account to begin.",
                14,
                GREY
        ));

        nicknameInput = field(
                "Enter your nickname",
                InputType.TYPE_CLASS_TEXT
        );

        emailInput = field(
                "Enter your email",
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        passwordInput = field(
                "Create password",
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        content.addView(nicknameInput);
        content.addView(emailInput);
        content.addView(passwordInput);

        Button continueButton = makeButton("CONTINUE");

        continueButton.setOnClickListener(v -> {

            String enteredNickname =
                    nicknameInput.getText().toString().trim();

            String enteredEmail =
                    emailInput.getText().toString().trim();

            String enteredPassword =
                    passwordInput.getText().toString();

            if (enteredNickname.isEmpty()
                    || enteredEmail.isEmpty()
                    || enteredPassword.isEmpty()) {

                Toast.makeText(
                        this,
                        "Please complete all fields.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS
                    .matcher(enteredEmail).matches()) {

                Toast.makeText(
                        this,
                        "Enter a valid email address.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (enteredPassword.length() < 8) {
                Toast.makeText(
                        this,
                        "Password must contain at least 8 characters.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            nickname = enteredNickname;
            email = enteredEmail;

            getPreferencesStore().edit()
                    .putString("nickname", nickname)
                    .putString("email", email)
                    .apply();

            showAssessment();
        });

        content.addView(continueButton);

        scroll.addView(content);
        addScrollableContent(scroll);
    }

    // FITNESS ASSESSMENT

    private void showAssessment() {
        setupScreen();

        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("Hunter Assessment"));

        content.addView(text(
                "Tell us about your current fitness level.",
                14,
                GREY
        ));

        ageInput = field(
                "Age",
                InputType.TYPE_CLASS_NUMBER
        );

        heightInput = field(
                "Height in centimetres",
                InputType.TYPE_CLASS_NUMBER
        );

        weightInput = field(
                "Weight in kilograms",
                InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        content.addView(ageInput);
        content.addView(heightInput);
        content.addView(weightInput);

        content.addView(heading("Current Fitness Level"));

        String[] fitnessLevels = {
                "Beginner",
                "Intermediate",
                "Advanced"
        };

        final String[] selectedFitness = {"Beginner"};

        for (String level : fitnessLevels) {
            Button option = makeButton(level);

            option.setOnClickListener(v -> {
                selectedFitness[0] = level;

                Toast.makeText(
                        this,
                        "Selected: " + level,
                        Toast.LENGTH_SHORT
                ).show();
            });

            content.addView(option);
        }

        content.addView(heading("Main Fitness Goal"));

        String[] goals = {
                "Build Strength",
                "Lose Weight",
                "Improve Endurance",
                "Overall Fitness"
        };

        final String[] selectedGoal = {"Overall Fitness"};

        for (String goal : goals) {
            Button option = makeButton(goal);

            option.setOnClickListener(v -> {
                selectedGoal[0] = goal;

                Toast.makeText(
                        this,
                        "Selected: " + goal,
                        Toast.LENGTH_SHORT
                ).show();
            });

            content.addView(option);
        }

        Button finishButton = makeButton(
                "COMPLETE ASSESSMENT"
        );

        finishButton.setOnClickListener(v -> {

            String age = ageInput.getText().toString().trim();
            String height = heightInput.getText().toString().trim();
            String weight = weightInput.getText().toString().trim();

            if (age.isEmpty()
                    || height.isEmpty()
                    || weight.isEmpty()) {

                Toast.makeText(
                        this,
                        "Please complete your assessment.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            try {
                int ageValue = Integer.parseInt(age);
                double heightValue = Double.parseDouble(height);
                double weightValue = Double.parseDouble(weight);

                if (ageValue < 13 || ageValue > 100
                        || heightValue < 100 || heightValue > 250
                        || weightValue < 25 || weightValue > 350) {

                    Toast.makeText(
                            this,
                            "Please enter realistic assessment values.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                getPreferencesStore().edit()
                        .putString("age", age)
                        .putString("height", height)
                        .putString("weight", weight)
                        .putString("fitness_level", selectedFitness[0])
                        .putString("goal", selectedGoal[0])
                        .putBoolean("registered", true)
                        .apply();

                showDashboard();

            } catch (NumberFormatException e) {
                Toast.makeText(
                        this,
                        "Please enter valid numbers.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        content.addView(finishButton);

        scroll.addView(content);
        addScrollableContent(scroll);
    }

    // DASHBOARD

    private void showDashboard() {
        setupScreen();

        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("THE SYSTEM"));

        content.addView(text(
                "WELCOME BACK, HUNTER " + nickname.toUpperCase(),
                16,
                GREY
        ));

        addSpace(content, 15);

        addStatusCard(content);

        content.addView(heading("DAILY QUESTS"));

        addQuest(content, "Complete a workout", "Earn 50 XP");
        addQuest(content, "Stay hydrated", "Earn 20 XP");
        addQuest(content, "Complete daily movement", "Earn 30 XP");

        content.addView(heading("TRAINING PROGRAMMES"));

        addProgramme(
                content,
                "STRENGTH",
                "Build strength and muscle."
        );

        addProgramme(
                content,
                "ENDURANCE",
                "Improve stamina and performance."
        );

        addProgramme(
                content,
                "WEIGHT LOSS",
                "Work towards a healthier body."
        );

        content.addView(heading("YOUR NEXT MISSION"));

        LinearLayout missionCard = makeCard();

        missionCard.addView(text(
                "Your journey as a hunter has begun.",
                16,
                WHITE
        ));

        missionCard.addView(text(
                "Complete workouts to earn XP and level up.",
                13,
                GREY
        ));

        content.addView(missionCard);

        Button workoutButton = makeButton("ENTER WORKOUT CENTRE");

        workoutButton.setOnClickListener(v -> showWorkout());

        content.addView(workoutButton);

        scroll.addView(content);
        addScrollableContent(scroll);

        addNavigation();
    }

    private void addQuest(
            LinearLayout parent,
            String title,
            String reward
    ) {
        LinearLayout card = makeCard();

        card.addView(text(title, 16, WHITE));
        card.addView(text(reward, 13, RED));

        parent.addView(card);
    }

    private void addProgramme(
            LinearLayout parent,
            String title,
            String description
    ) {
        LinearLayout card = makeCard();

        card.addView(text(title, 18, RED));
        card.addView(text(description, 13, GREY));

        parent.addView(card);
    }

    // WORKOUT CENTRE

    private void showWorkout() {
        setupScreen();

        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("WORKOUT CENTRE"));

        content.addView(text(
                "YOUR DAILY TRAINING MISSION",
                13,
                RED
        ));

        addSpace(content, 10);

        LinearLayout rewardCard = makeCard();

        rewardCard.addView(text(
                "WORKOUT REWARD",
                16,
                GREY
        ));

        rewardCard.addView(text(
                "+" + WORKOUT_XP + " XP",
                28,
                RED
        ));

        rewardCard.addView(text(
                "Complete all four exercises to claim your reward.",
                13,
                WHITE
        ));

        content.addView(rewardCard);

        content.addView(heading("TODAY'S EXERCISES"));

        CheckBox pushUps = createExercise(
                "Push-ups",
                "3 sets × 10 reps"
        );

        CheckBox squats = createExercise(
                "Bodyweight Squats",
                "3 sets × 15 reps"
        );

        CheckBox plank = createExercise(
                "Plank",
                "3 sets × 30 seconds"
        );

        CheckBox jumpingJacks = createExercise(
                "Jumping Jacks",
                "3 sets × 20 reps"
        );

        content.addView(pushUps);
        content.addView(squats);
        content.addView(plank);
        content.addView(jumpingJacks);

        TextView instruction = text(
                "Tick each exercise after completing it.",
                13,
                GREY
        );

        instruction.setPadding(0, 15, 0, 10);
        content.addView(instruction);

        Button completeButton = makeButton(
                "COMPLETE WORKOUT"
        );

        completeButton.setOnClickListener(v -> {

            boolean allCompleted =
                    pushUps.isChecked()
                    && squats.isChecked()
                    && plank.isChecked()
                    && jumpingJacks.isChecked();

            if (!allCompleted) {
                Toast.makeText(
                        this,
                        "Complete all four exercises first.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            awardXP(WORKOUT_XP);

            completeButton.setEnabled(false);
            completeButton.setText("WORKOUT COMPLETED");

            pushUps.setEnabled(false);
            squats.setEnabled(false);
            plank.setEnabled(false);
            jumpingJacks.setEnabled(false);

            completeButton.setBackgroundColor(
                    Color.rgb(65, 65, 75)
            );

            TextView success = text(
                    "MISSION COMPLETE! +" + WORKOUT_XP + " XP",
                    18,
                    RED
            );

            success.setTypeface(null, Typeface.BOLD);
            content.addView(success);

            TextView updatedLevel = text(
                    "CURRENT LEVEL: " + getHunterLevel(),
                    16,
                    WHITE
            );

            content.addView(updatedLevel);

        });

        content.addView(completeButton);

        scroll.addView(content);
        addScrollableContent(scroll);

        addNavigation();
    }

    private CheckBox createExercise(
            String exerciseName,
            String details
    ) {
        CheckBox checkBox = new CheckBox(this);

        checkBox.setText(exerciseName + "\n" + details);
        checkBox.setTextColor(WHITE);
        checkBox.setTextSize(16);
        checkBox.setPadding(10, 12, 10, 12);
        checkBox.setButtonTintList(
                android.content.res.ColorStateList.valueOf(RED)
        );

        GradientDrawable background = new GradientDrawable();
        background.setColor(CARD);
        background.setCornerRadius(14);
        background.setStroke(1, Color.rgb(48, 48, 60));

        checkBox.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 8, 0, 8);
        checkBox.setLayoutParams(params);

        return checkBox;
    }

    // HUNTER PROFILE

    private void showProfile() {
        setupScreen();

        ScrollView scroll = createScrollView();
        LinearLayout content = createContent();

        content.addView(heading("HUNTER PROFILE"));

        content.addView(text(
                "HUNTER " + nickname.toUpperCase(),
                22,
                RED
        ));

        content.addView(text(email, 14, GREY));

        addStatusCard(content);

        content.addView(heading("RPG ATTRIBUTES"));

        addAttribute(content, "STRENGTH", 10);
        addAttribute(content, "AGILITY", 10);
        addAttribute(content, "VITALITY", 10);
        addAttribute(content, "ENDURANCE", 10);

        content.addView(heading("FITNESS ASSESSMENT"));

        LinearLayout assessmentCard = makeCard();

        addInfo(
                assessmentCard,
                "Age",
                getSavedValue("age")
        );

        addInfo(
                assessmentCard,
                "Height",
                getSavedValue("height") + " cm"
        );

        addInfo(
                assessmentCard,
                "Weight",
                getSavedValue("weight") + " kg"
        );

        addInfo(
                assessmentCard,
                "Fitness Level",
                getSavedValue("fitness_level")
        );

        addInfo(
                assessmentCard,
                "Main Goal",
                getSavedValue("goal")
        );

        content.addView(assessmentCard);

        Button editButton = makeButton(
                "EDIT FITNESS ASSESSMENT"
        );

        editButton.setOnClickListener(v -> showAssessment());

        content.addView(editButton);

        scroll.addView(content);
        addScrollableContent(scroll);

        addNavigation();
    }

    private void addAttribute(
            LinearLayout parent,
            String name,
            int value
    ) {
        LinearLayout card = makeCard();

        TextView title = text(
                name + "     " + value,
                15,
                WHITE
        );

        title.setTypeface(null, Typeface.BOLD);
        card.addView(title);

        ProgressBar bar = new ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
        );

        bar.setMax(100);
        bar.setProgress(value);

        card.addView(bar);
        parent.addView(card);
    }

    private void addInfo(
            LinearLayout parent,
            String label,
            String value
    ) {
        TextView info = text(
                label + ": " + value,
                14,
                WHITE
        );

        info.setPadding(0, 7, 0, 7);
        parent.addView(info);
    }

    private String getSavedValue(String key) {
        return getPreferencesStore().getString(
                key,
                "Not provided"
        );
    }

    // BOTTOM NAVIGATION

    private void addNavigation() {
        LinearLayout navigation = new LinearLayout(this);

        navigation.setOrientation(LinearLayout.HORIZONTAL);
        navigation.setGravity(Gravity.CENTER);
        navigation.setBackgroundColor(CARD);

        Button homeButton = new Button(this);

        homeButton.setText("HOME");
        homeButton.setTextColor(WHITE);
        homeButton.setAllCaps(false);
        homeButton.setOnClickListener(v -> showDashboard());

        Button workoutButton = new Button(this);

        workoutButton.setText("WORKOUT");
        workoutButton.setTextColor(WHITE);
        workoutButton.setAllCaps(false);
        workoutButton.setOnClickListener(v -> showWorkout());

        Button profileButton = new Button(this);

        profileButton.setText("PROFILE");
        profileButton.setTextColor(WHITE);
        profileButton.setAllCaps(false);
        profileButton.setOnClickListener(v -> showProfile());

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        navigation.addView(
                homeButton,
                new LinearLayout.LayoutParams(
                        buttonParams.width,
                        buttonParams.height,
                        buttonParams.weight
                )
        );

        navigation.addView(
                workoutButton,
                new LinearLayout.LayoutParams(
                        buttonParams.width,
                        buttonParams.height,
                        buttonParams.weight
                )
        );

        navigation.addView(
                profileButton,
                new LinearLayout.LayoutParams(
                        buttonParams.width,
                        buttonParams.height,
                        buttonParams.weight
                )
        );

        root.addView(navigation);
    }

    // BACK BUTTON

    @Override
    public void onBackPressed() {
        if (getPreferencesStore().getBoolean("registered", false)) {
            showDashboard();
        } else {
            showRegistration();
        }
    }
}
