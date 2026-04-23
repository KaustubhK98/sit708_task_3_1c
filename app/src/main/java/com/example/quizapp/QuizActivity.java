package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;

import com.example.quizapp.model.Question;
import com.example.quizapp.util.PrefsManager;

import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private static final String KEY_CURRENT_QUESTION_INDEX = "key_current_question_index";
    private static final String KEY_SELECTED_OPTION_INDEX = "key_selected_option_index";
    private static final String KEY_SCORE = "key_score";
    private static final String KEY_HAS_SUBMITTED = "key_has_submitted";

    private TextView textProgress;
    private TextView textQuestion;
    private ProgressBar progressBar;
    private Button buttonOption1;
    private Button buttonOption2;
    private Button buttonOption3;
    private Button buttonOption4;
    private Button buttonSubmit;
    private Button buttonNext;
    private SwitchCompat switchTheme;

    private List<Question> questionList;
    private int currentQuestionIndex = 0;
    private int selectedOptionIndex = -1;
    private int score = 0;
    private boolean hasSubmittedCurrentQuestion = false;

    private PrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        prefsManager = new PrefsManager(this);

        textProgress = findViewById(R.id.textProgress);
        textQuestion = findViewById(R.id.textQuestion);
        progressBar = findViewById(R.id.progressBar);
        buttonOption1 = findViewById(R.id.buttonOption1);
        buttonOption2 = findViewById(R.id.buttonOption2);
        buttonOption3 = findViewById(R.id.buttonOption3);
        buttonOption4 = findViewById(R.id.buttonOption4);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        buttonNext = findViewById(R.id.buttonNext);
        switchTheme = findViewById(R.id.switchTheme);

        buttonOption1.setBackgroundTintList(null);
        buttonOption2.setBackgroundTintList(null);
        buttonOption3.setBackgroundTintList(null);
        buttonOption4.setBackgroundTintList(null);

        questionList = QuizQuestions.getQuestions();

        if (savedInstanceState != null) {
            currentQuestionIndex = savedInstanceState.getInt(KEY_CURRENT_QUESTION_INDEX, 0);
            selectedOptionIndex = savedInstanceState.getInt(KEY_SELECTED_OPTION_INDEX, -1);
            score = savedInstanceState.getInt(KEY_SCORE, 0);
            hasSubmittedCurrentQuestion = savedInstanceState.getBoolean(KEY_HAS_SUBMITTED, false);
        }

        switchTheme.setChecked(prefsManager.isDarkModeEnabled());
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!buttonView.isPressed()) {
                return;
            }

            if (isChecked == prefsManager.isDarkModeEnabled()) {
                return;
            }

            prefsManager.saveDarkModeEnabled(isChecked);

            AppCompatDelegate.setDefaultNightMode(isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        buttonOption1.setOnClickListener(v -> selectOption(0));
        buttonOption2.setOnClickListener(v -> selectOption(1));
        buttonOption3.setOnClickListener(v -> selectOption(2));
        buttonOption4.setOnClickListener(v -> selectOption(3));

        buttonSubmit.setOnClickListener(v -> submitAnswer());
        buttonNext.setOnClickListener(v -> goToNextQuestion());

        showCurrentQuestion();
    }

    private void showCurrentQuestion() {
        Question currentQuestion = questionList.get(currentQuestionIndex);

        textQuestion.setText(currentQuestion.getQuestionText());

        String[] options = currentQuestion.getOptions();
        buttonOption1.setText(options[0]);
        buttonOption2.setText(options[1]);
        buttonOption3.setText(options[2]);
        buttonOption4.setText(options[3]);

        updateProgress();
        resetOptionStyles();

        if (hasSubmittedCurrentQuestion) {
            showSubmittedFeedback();
        } else {
            if (selectedOptionIndex != -1) {
                applyOptionSelectedStyle(getOptionButton(selectedOptionIndex));
            }

            setAllOptionsEnabled(true);
            buttonSubmit.setEnabled(true);
            buttonNext.setEnabled(false);
        }
    }

    private void selectOption(int optionIndex) {
        if (hasSubmittedCurrentQuestion) {
            return;
        }

        selectedOptionIndex = optionIndex;
        resetOptionStyles();
        applyOptionSelectedStyle(getOptionButton(optionIndex));
    }

    private void submitAnswer() {
        if (selectedOptionIndex == -1) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
            return;
        }

        if (hasSubmittedCurrentQuestion) {
            return;
        }

        hasSubmittedCurrentQuestion = true;

        Question currentQuestion = questionList.get(currentQuestionIndex);
        if (selectedOptionIndex == currentQuestion.getCorrectAnswerIndex()) {
            score++;
        }

        showCurrentQuestion();
    }

    private void showSubmittedFeedback() {
        Question currentQuestion = questionList.get(currentQuestionIndex);
        int correctIndex = currentQuestion.getCorrectAnswerIndex();

        applyOptionCorrectStyle(getOptionButton(correctIndex));

        if (selectedOptionIndex != correctIndex && selectedOptionIndex != -1) {
            applyOptionWrongStyle(getOptionButton(selectedOptionIndex));
        }

        setAllOptionsEnabled(false);
        buttonSubmit.setEnabled(false);
        buttonNext.setEnabled(true);
    }

    private void goToNextQuestion() {
        if (currentQuestionIndex < questionList.size() - 1) {
            currentQuestionIndex++;
            selectedOptionIndex = -1;
            hasSubmittedCurrentQuestion = false;
            showCurrentQuestion();
        } else {
            Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
            intent.putExtra("score", score);
            intent.putExtra("total", questionList.size());
            startActivity(intent);
            finish();
        }
    }

    private void updateProgress() {
        int currentQuestionNumber = currentQuestionIndex + 1;
        progressBar.setMax(questionList.size());
        progressBar.setProgress(currentQuestionNumber);
        textProgress.setText("Question " + currentQuestionNumber + " of " + questionList.size());
    }

    private Button getOptionButton(int index) {
        switch (index) {
            case 0:
                return buttonOption1;
            case 1:
                return buttonOption2;
            case 2:
                return buttonOption3;
            case 3:
                return buttonOption4;
            default:
                throw new IllegalArgumentException("Invalid option index");
        }
    }

    private void setAllOptionsEnabled(boolean enabled) {
        buttonOption1.setEnabled(enabled);
        buttonOption2.setEnabled(enabled);
        buttonOption3.setEnabled(enabled);
        buttonOption4.setEnabled(enabled);
    }

    private void resetOptionStyles() {
        applyOptionDefaultStyle(buttonOption1);
        applyOptionDefaultStyle(buttonOption2);
        applyOptionDefaultStyle(buttonOption3);
        applyOptionDefaultStyle(buttonOption4);
    }

    private void applyOptionDefaultStyle(Button button) {
        button.setBackgroundResource(R.drawable.bg_default);
        button.setTextColor(ContextCompat.getColor(this, R.color.option_text_color));
    }

    private void applyOptionSelectedStyle(Button button) {
        button.setBackgroundResource(R.drawable.bg_selected);
        button.setTextColor(ContextCompat.getColor(this, R.color.option_text_color));
    }

    private void applyOptionCorrectStyle(Button button) {
        button.setBackgroundResource(R.drawable.bg_correct);
        button.setTextColor(ContextCompat.getColor(this, R.color.white));
    }

    private void applyOptionWrongStyle(Button button) {
        button.setBackgroundResource(R.drawable.bg_wrong);
        button.setTextColor(ContextCompat.getColor(this, R.color.white));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt(KEY_CURRENT_QUESTION_INDEX, currentQuestionIndex);
        outState.putInt(KEY_SELECTED_OPTION_INDEX, selectedOptionIndex);
        outState.putInt(KEY_SCORE, score);
        outState.putBoolean(KEY_HAS_SUBMITTED, hasSubmittedCurrentQuestion);
        super.onSaveInstanceState(outState);
    }
}