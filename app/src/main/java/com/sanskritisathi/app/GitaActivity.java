package com.sanskritisathi.app;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class GitaActivity extends AppCompatActivity {
    private GitaAdapter adapter;
    private ArrayList<Gita> chapters;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gita);

        int savedLanguage = getSharedPreferences("GitaReaderPrefs", MODE_PRIVATE)
                .getInt("language_position", 0);
        savedLanguage = Math.max(0, Math.min(3, savedLanguage));

        Spinner languageSpinner = findViewById(R.id.gitaLanguageSpinner);
        String[] languages = {"संस्कृत", "हिन्दी", "English", "ગુજરાતી"};
        ArrayAdapter<String> languageAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, languages);
        languageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languageSpinner.setAdapter(languageAdapter);
        languageSpinner.setSelection(savedLanguage, false);

        findViewById(R.id.gitaFavoritesButton).setOnClickListener(v ->
                startActivity(new android.content.Intent(this, GitaFavoritesActivity.class)));

        RecyclerView recyclerView = findViewById(R.id.gitaRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        chapters = new ArrayList<>();
        for (GitaChapter chapter : GitaCatalog.CHAPTERS) chapters.add(new Gita(chapter));
        adapter = new GitaAdapter(this, chapters);
        adapter.setLanguage(savedLanguage);
        recyclerView.setAdapter(adapter);

        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                getSharedPreferences("GitaReaderPrefs", MODE_PRIVATE).edit()
                        .putInt("language_position", position).apply();
                adapter.setLanguage(position);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
    }
}