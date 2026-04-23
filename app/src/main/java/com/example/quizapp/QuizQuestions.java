package com.example.quizapp;

import com.example.quizapp.model.Question;

import java.util.ArrayList;
import java.util.List;

public class QuizQuestions {

    public static List<Question> getQuestions() {
        List<Question> questions = new ArrayList<>();

        questions.add(new Question("Android is based on which kernel?", new String[]{"Windows", "Linux", "Mac", "Unix"}, 1));

        questions.add(new Question("Which language is officially preferred for Android development?", new String[]{"Swift", "Kotlin", "Ruby", "Go"}, 1));

        questions.add(new Question("Which UI component is used to show progress visually?", new String[]{"RecyclerView", "ProgressBar", "Spinner", "CardView"}, 1));

        questions.add(new Question("Which method is used to move to another activity?", new String[]{"Intent", "Bundle", "Toast", "SharedPreferences"}, 0));

        questions.add(new Question("Which is a NoSQL storage suitable for saving users and other app data?", new String[]{"SQLite", "SharedPreferences", "Firebase", "Room only"}, 2));

        return questions;
    }
}