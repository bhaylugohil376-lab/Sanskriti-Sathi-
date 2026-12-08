package com.sanskritisathi.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;

public class ExploreActivity extends AppCompatActivity {

    private EditText exploreSearchInput;
    private View noResultsView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore);

        initializeViews();
        setupBackButton();
        setupSearch();
        setupCategories();
        setupMoreSections();
        setupAllSectionsButton();
    }

    private void initializeViews() {
        exploreSearchInput = findViewById(R.id.exploreSearchInput);
        noResultsView = findViewById(R.id.exploreNoResults);
    }

    private void setupAllSectionsButton() {
        View button = findViewById(R.id.allSectionsButton);
        if (button != null) {
            button.setOnClickListener(v -> openActivity(SectionDirectoryActivity.class));
        }
    }

    // BACK
    private void setupBackButton() {
        View backButton = findViewById(R.id.backButton);

        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }
    }

    // SEARCH: filter the Explore catalogue locally; this must not require login.
    private void setupSearch() {
        if (exploreSearchInput == null) return;

        exploreSearchInput.setSingleLine(true);
        exploreSearchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        exploreSearchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyExploreFilter(s == null ? "" : s.toString());
            }

            @Override public void afterTextChanged(Editable s) { }
        });

        exploreSearchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                applyExploreFilter(exploreSearchInput.getText().toString());
                hideKeyboard();
                return true;
            }
            return false;
        });

        View searchAction = findViewById(R.id.exploreSearchAction);
        if (searchAction != null) {
            searchAction.setOnClickListener(v -> {
                applyExploreFilter(exploreSearchInput.getText().toString());
                hideKeyboard();
            });
        }
    }

    private void applyExploreFilter(String rawQuery) {
        String query = rawQuery == null ? "" : rawQuery.trim().toLowerCase(java.util.Locale.ROOT);
        String[] terms = query.isEmpty() ? new String[0] : query.split("\\s+");

        boolean temples = matchesAny(terms, "temple", "temples", "mandir", "sacred", "kashi", "culture", "heritage");
        boolean history = matchesAny(terms, "history", "past", "raja", "king", "kings", "heritage");
        boolean gita = matchesAny(terms, "gita", "bhagavad", "geeta", "wisdom", "shlok", "knowledge");
        boolean devi = matchesAny(terms, "devi", "devta", "deity", "festival", "festivals", "durga", "god", "goddess");

        if (query.isEmpty()) {
            temples = history = gita = devi = true;
        }

        setVisible(R.id.categoryCulture, temples);
        setVisible(R.id.categoryHistory, history);
        setVisible(R.id.categoryKnowledge, gita);
        setVisible(R.id.categoryFestivals, devi);
        setVisible(R.id.moreTemples, temples);
        setVisible(R.id.moreKings, history);
        setVisible(R.id.moreGita, gita);

        boolean anyMatch = temples || history || gita || devi;
        if (noResultsView != null) {
            noResultsView.setVisibility(anyMatch ? View.GONE : View.VISIBLE);
        }
    }

    private boolean matchesAny(String[] terms, String... keywords) {
        if (terms.length == 0) return true;
        for (String term : terms) {
            if (term.length() < 2) continue;
            for (String keyword : keywords) {
                if (keyword.contains(term) || term.contains(keyword)) return true;
            }
        }
        return false;
    }

    private void setVisible(int viewId, boolean visible) {
        View view = findViewById(viewId);
        if (view != null) view.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    // MAIN CATEGORIES
    private void setupCategories() {

        setupCategory(
                R.id.categoryCulture,
                TempleActivity.class
        );

        setupCategory(
                R.id.categoryHistory,
                RajaActivity.class
        );

        setupCategory(
                R.id.categoryKnowledge,
                GitaActivity.class
        );

        setupCategory(
                R.id.categoryFestivals,
                DeviDevtaActivity.class
        );
    }

    private void setupCategory(
            int viewId,
            Class<?> targetActivity
    ) {

        View view = findViewById(viewId);

        if (view != null) {

            view.setClickable(true);

            view.setOnClickListener(
                    v -> openActivity(targetActivity)
            );
        }
    }

    // MORE SANSKRITI
    private void setupMoreSections() {

        setupOptionalClick(
                R.id.moreTemples,
                TempleActivity.class
        );

        setupOptionalClick(
                R.id.moreKings,
                RajaActivity.class
        );

        setupOptionalClick(
                R.id.moreGita,
                GitaActivity.class
        );
    }

    private void setupOptionalClick(
            int viewId,
            Class<?> targetActivity
    ) {

        View view = findViewById(viewId);

        if (view != null) {

            view.setClickable(true);

            view.setFocusable(true);

            view.setOnClickListener(
                    v -> openActivity(targetActivity)
            );
        }
    }

    // OPEN SECTION
    private void openActivity(
            Class<?> activityClass
    ) {

        try {

            startActivity(
                    new Intent(
                            this,
                            activityClass
                    )
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Section open nahi ho saka",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // KEYBOARD
    private void hideKeyboard() {

        if (exploreSearchInput == null) return;

        InputMethodManager imm =
                (InputMethodManager)
                        getSystemService(
                                Context.INPUT_METHOD_SERVICE
                        );

        if (imm != null) {

            imm.hideSoftInputFromWindow(
                    exploreSearchInput.getWindowToken(),
                    0
            );
        }
    }

    @Override
    protected void onPause() {
        hideKeyboard();
        super.onPause();
    }
}
