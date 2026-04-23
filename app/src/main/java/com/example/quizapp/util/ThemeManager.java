package com.example.quizapp.util;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.quizapp.util.PrefsManager;

public class ThemeManager extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        PrefsManager prefsManager = new PrefsManager(this);
        AppCompatDelegate.setDefaultNightMode(prefsManager.isDarkModeEnabled() ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}