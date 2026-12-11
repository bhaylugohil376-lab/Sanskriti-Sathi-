package com.sanskritisathi.app;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class GitaActivity extends AppCompatActivity {
    private GitaAdapter adapter;
    private ArrayList<Gita> chapters;
    private TextView headerTitle, headerSubtitle;
    private Button favoritesButton;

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

        headerTitle = findViewById(R.id.gitaHeaderTitle);
        headerSubtitle = findViewById(R.id.gitaHeaderSubtitle);
        favoritesButton = findViewById(R.id.gitaFavoritesButton);
        favoritesButton.setOnClickListener(v ->
                startActivity(new android.content.Intent(this, GitaFavoritesActivity.class)));
        renderHeader(savedLanguage);

        RecyclerView recyclerView = findViewById(R.id.gitaRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setNestedScrollingEnabled(false);
        chapters = new ArrayList<>();
        for (GitaChapter chapter : GitaCatalog.CHAPTERS) chapters.add(new Gita(chapter));
        adapter = new GitaAdapter(this, chapters);
        adapter.setLanguage(savedLanguage);
        recyclerView.setAdapter(adapter);

        EditText search = findViewById(R.id.gitaSearchInput);
        search.setHint(savedLanguage == 2 ? "Search chapters"
                : savedLanguage == 3 ? "અધ્યાય શોધો" : "अध्याय खोजें");
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s);
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                getSharedPreferences("GitaReaderPrefs", MODE_PRIVATE).edit()
                        .putInt("language_position", position).apply();
                adapter.setLanguage(position);
                renderHeader(position);
                search.setHint(position == 2 ? "Search chapters"
                        : position == 3 ? "અધ્યાય શોધો" : "अध्याय खोजें");
                adapter.filter(search.getText());
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void renderHeader(int language) {
        if (headerTitle == null || headerSubtitle == null || favoritesButton == null) return;
        if (language == 2) {
            headerTitle.setText("The Bhagavad Gita");
            headerSubtitle.setText("18 chapters • 700 verses");
            favoritesButton.setText("★ Favorites");
        } else if (language == 3) {
            headerTitle.setText("શ્રીમદ્ ભગવદ્ ગીતા");
            headerSubtitle.setText("18 અધ્યાય • 700 શ્લોક");
            favoritesButton.setText("★ મનપસંદ");
        } else if (language == 0) {
            headerTitle.setText("श्रीमद्भगवद्गीता");
            headerSubtitle.setText("अष्टादश अध्याय • ७०० श्लोक");
            favoritesButton.setText("★ प्रिय श्लोक");
        } else {
            headerTitle.setText("श्रीमद्भगवद्गीता");
            headerSubtitle.setText("१८ अध्याय • ७०० श्लोक");
            favoritesButton.setText("★ पसंदीदा");
        }
    }
}
