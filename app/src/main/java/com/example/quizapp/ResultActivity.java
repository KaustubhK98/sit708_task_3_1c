package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

import com.example.quizapp.R;
import com.example.quizapp.util.PrefsManager;

public class ResultActivity extends AppCompatActivity {

    private TextView textResultMessage;
    private TextView textScore;
    private Button buttonTakeNewQuiz;
    private Button buttonFinish;
    private SwitchCompat switchTheme;
    private PrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        prefsManager = new PrefsManager(this);

        textResultMessage = findViewById(R.id.textResultMessage);
        textScore = findViewById(R.id.textScore);
        buttonTakeNewQuiz = findViewById(R.id.buttonTakeNewQuiz);
        buttonFinish = findViewById(R.id.buttonFinish);
        switchTheme = findViewById(R.id.switchTheme);

        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 0);
        String userName = prefsManager.getUserName();

        textResultMessage.setText("Congratulations " + userName + "!");
        textScore.setText("Your score: " + score + "/" + total);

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

        buttonTakeNewQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        buttonFinish.setOnClickListener(v -> finishAffinity());
    }
}