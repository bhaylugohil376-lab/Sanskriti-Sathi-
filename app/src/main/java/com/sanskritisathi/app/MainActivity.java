package com.sanskritisathi.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.media3.common.util.UnstableApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    private RecyclerView homeFeedRecyclerView;
    private CulturePostAdapter homeFeedAdapter;

    private static final String PREFS_NAME =
            "SanskritiSathiPrefs";

    private static final String THEME_KEY =
            "dark_mode";

    @Override
    @OptIn(markerClass = UnstableApi.class)
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        applySavedTheme();

        setContentView(R.layout.activity_main);

        setupHomeFeed();
        setupStories();
        setupCreateButton();
        setupBottomNavigation();
        android.view.View languageButton = findViewById(R.id.languageButton);
        if (languageButton != null) {
            languageButton.setOnClickListener(v -> LanguageManager.showLanguageDialog(this));
        }
    }

    private void setupHomeFeed() {

        homeFeedRecyclerView =
                findViewById(R.id.homeFeedRecyclerView);

        if (homeFeedRecyclerView == null) {
            return;
        }

        homeFeedRecyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        homeFeedRecyclerView.setHasFixedSize(false);

        homeFeedAdapter = new CulturePostAdapter(
                this,
                new java.util.ArrayList<>()
        );
        homeFeedRecyclerView.setAdapter(homeFeedAdapter);

        CulturePostSupabaseHelper.getPublicPosts(
                this,
                new CulturePostSupabaseHelper.PostsCallback() {
                    @Override
                    public void onSuccess(java.util.List<CulturePost> posts) {
                        homeFeedAdapter.setPosts(posts);
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(
                                MainActivity.this,
                                "Feed load nahi hua: " + message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void setupStories() {
        setOnClick(
                R.id.yourStoryButton,
                StoryUploadActivity.class
        );


        setOnClick(
                R.id.templeStoryButton,
                TempleActivity.class
        );

        setOnClick(
                R.id.rajaStoryButton,
                RajaActivity.class
        );

        setOnClick(
                R.id.deviStoryButton,
                DeviDevtaActivity.class
        );

        setOnClick(
                R.id.gitaStoryButton,
                GitaActivity.class
        );
    }

    private void setupCreateButton() {

        if (findViewById(R.id.createTopButton) == null) {
            return;
        }

        findViewById(R.id.createTopButton)
                .setOnClickListener(
                        v -> showCreateOptions()
                );
    }

    private void showCreateOptions() {

        String[] options = {
                "Camera",
                "Create Post",
                "Create Story",
                "Create Reel"
        };

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Create")
                .setItems(
                        options,
                        (dialog, which) -> {

                            switch (which) {

                                case 0:
                                    openCamera();
                                    break;

                                case 1:
                                    openActivity(
                                            PostUploadActivity.class
                                    );
                                    break;

                                case 2:
                                    openStoryCreator();
                                    break;

                                case 3:
                                    openActivity(
                                            ReelUploadActivity.class
                                    );
                                    break;
                            }
                        }
                )
                .show();
    }

    private void openStoryCreator() {

        openActivity(
                StoryUploadActivity.class
        );
    }

    /**
     * Opens the Story composer and launches the system camera from there.
     * The captured image is then previewed and can be published by the user.
     */
    private void openCamera() {
        Intent intent = new Intent(this, StoryUploadActivity.class);
        intent.putExtra("open_camera", true);
        startActivity(intent);
    }

    @UnstableApi
    private void setupBottomNavigation() {

        // Home
        setOnClick(
                R.id.homeNavButton,
                null
        );

        if (findViewById(R.id.homeNavButton) != null) {

            findViewById(R.id.homeNavButton)
                    .setOnClickListener(v -> {

                        if (homeFeedRecyclerView != null) {

                            homeFeedRecyclerView
                                    .smoothScrollToPosition(0);
                        }
                    });
        }

        // Explore
        setOnClick(
                R.id.exploreNavButton,
                ExploreActivity.class
        );

        // Reels
        setOnClick(
                R.id.reelsNavButton,
                ReelActivity.class
        );

        // Create
        if (findViewById(R.id.createNavButton) != null) {
            findViewById(R.id.createNavButton)
                    .setOnClickListener(v -> showCreateOptions());
        }

        // Messages
        setOnClick(
                R.id.chatNavButton,
                ChatActivity.class
        );

        // Notifications
        setOnClick(
                R.id.notificationButton,
                NotificationsActivity.class
        );

        // Profile
        if (findViewById(R.id.profileNavButton) != null) {

            findViewById(R.id.profileNavButton)
                    .setOnClickListener(v -> {

                        if (!SupabaseAuthManager
                                .isLoggedIn(this)) {

                            openActivity(
                                    LoginActivity.class
                            );

                        } else {

                            openActivity(
                                    MyProfileActivity.class
                            );
                        }
                    });
        }
    }

    private void setOnClick(
            int viewId,
            Class<?> targetActivity
    ) {

        if (findViewById(viewId) == null) {
            return;
        }

        if (targetActivity == null) {
            return;
        }

        findViewById(viewId)
                .setOnClickListener(
                        v -> openActivity(
                                targetActivity
                        )
                );
    }

    private void openActivity(
            Class<?> targetActivity
    ) {

        if (targetActivity == null) {
            return;
        }

        startActivity(
                new Intent(
                        this,
                        targetActivity
                )
        );
    }

    private void applySavedTheme() {

        SharedPreferences preferences =
                getSharedPreferences(
                        PREFS_NAME,
                        MODE_PRIVATE
                );

        boolean darkMode =
                preferences.getBoolean(
                        THEME_KEY,
                        false
                );

        AppCompatDelegate.setDefaultNightMode(
                darkMode
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
