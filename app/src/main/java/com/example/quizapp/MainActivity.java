package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

import com.example.quizapp.util.PrefsManager;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_TYPED_NAME = "key_typed_name";

    private EditText editTextName;
    private Button buttonStart;
    private SwitchCompat switchTheme;
    private PrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefsManager = new PrefsManager(this);

        editTextName = findViewById(R.id.editTextName);
        buttonStart = findViewById(R.id.buttonStart);
        switchTheme = findViewById(R.id.switchTheme);

        String nameToShow;
        if (savedInstanceState != null) {
            nameToShow = savedInstanceState.getString(KEY_TYPED_NAME, "");
        } else {
            nameToShow = prefsManager.getUserName();
        }
        editTextName.setText(nameToShow);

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

        buttonStart.setOnClickListener(v -> {
            String userName = editTextName.getText().toString().trim();

            if (userName.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter your name", Toast.LENGTH_SHORT).show();
                return;
            }

            prefsManager.saveUserName(userName);

            Intent intent = new Intent(MainActivity.this, QuizActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(KEY_TYPED_NAME, editTextName.getText().toString());
        super.onSaveInstanceState(outState);
    }
}