package com.sanskritisathi.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class ReelEditorActivity extends AppCompatActivity {
    private VideoView editorVideoPreview;
    private TextView editorVideoError;
    private TextView editorNextButton;
    private TextView toolAudio;
    private TextView toolText;
    private TextView toolVoice;
    private TextView toolCaptions;
    private TextView toolStickers;
    private TextView toolEdits;
    private Uri selectedVideoUri;
    private Uri selectedAudioUri;
    private boolean videoReady = false;
    private ActivityResultLauncher<Intent> audioSelectionLauncher;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        audioSelectionLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
                    selectedAudioUri = result.getData().getData();
                    if (selectedAudioUri != null) {
                        toolAudio.setText("🎵\nAudio ✓");
                        Toast.makeText(this, "Audio track selected", Toast.LENGTH_SHORT).show();
                    }
                });
        setContentView(R.layout.activity_reel_editor);
        bindViews();
        getVideoUri();
        setupVideoPreview();
        setupTools();
        setupNextButton();
    }

    private void bindViews() {
        editorVideoPreview = findViewById(R.id.editorVideoPreview);
        editorVideoError = findViewById(R.id.editorVideoError);
        editorNextButton = findViewById(R.id.editorNextButton);
        toolAudio = findViewById(R.id.toolAudio);
        toolText = findViewById(R.id.toolText);
        toolVoice = findViewById(R.id.toolVoice);
        toolCaptions = findViewById(R.id.toolCaptions);
        toolStickers = findViewById(R.id.toolStickers);
        toolEdits = findViewById(R.id.toolEdits);
    }

    private void getVideoUri() {
        String uriString = getIntent().getStringExtra("video_uri");
        if (uriString == null || uriString.trim().isEmpty()) {
            showVideoError("Select a video to start editing");
            return;
        }
        try {
            selectedVideoUri = Uri.parse(uriString);
            if (selectedVideoUri == null) showVideoError("Invalid video. Select another file.");
        } catch (Exception e) {
            showVideoError("Invalid video. Select another file.");
        }
    }

    private void setupVideoPreview() {
        if (editorVideoPreview == null || selectedVideoUri == null) return;
        editorVideoError.setVisibility(View.GONE);
        editorVideoPreview.setVisibility(View.VISIBLE);
        try {
            editorVideoPreview.setVideoURI(selectedVideoUri);
            editorVideoPreview.setOnPreparedListener(mediaPlayer -> {
                videoReady = true;
                mediaPlayer.setLooping(true);
                editorVideoPreview.start();
            });
            editorVideoPreview.setOnErrorListener((mp, what, extra) -> {
                videoReady = false;
                showVideoError("Video preview unavailable. Choose another video.");
                return true;
            });
            editorVideoPreview.setOnCompletionListener(mp -> {
                if (videoReady) editorVideoPreview.start();
            });
            editorVideoPreview.setOnClickListener(v -> toggleVideo());
        } catch (Exception e) {
            showVideoError("Video preview unavailable. Choose another video.");
        }
    }

    private void toggleVideo() {
        if (!videoReady || editorVideoPreview == null) return;
        if (editorVideoPreview.isPlaying()) editorVideoPreview.pause();
        else editorVideoPreview.start();
    }

    private void setupTools() {
        if (toolAudio != null) toolAudio.setOnClickListener(v ->
                audioSelectionLauncher.launch(new Intent(this, AudioSelectionActivity.class)));
        if (toolText != null) toolText.setOnClickListener(v ->
                Toast.makeText(this, "Text tool selected", Toast.LENGTH_SHORT).show());
        if (toolVoice != null) toolVoice.setOnClickListener(v ->
                Toast.makeText(this, "Voice tool selected", Toast.LENGTH_SHORT).show());
        if (toolCaptions != null) toolCaptions.setOnClickListener(v ->
                Toast.makeText(this, "Captions tool selected", Toast.LENGTH_SHORT).show());
        if (toolStickers != null) toolStickers.setOnClickListener(v ->
                Toast.makeText(this, "Stickers tool selected", Toast.LENGTH_SHORT).show());
        if (toolEdits != null) toolEdits.setOnClickListener(v ->
                startActivity(new Intent(this, FiltersActivity.class)));
    }

    private void setupNextButton() {
        if (editorNextButton != null) editorNextButton.setOnClickListener(v -> openNewReel());
    }

    private void openNewReel() {
        if (selectedVideoUri == null) {
            Toast.makeText(this, "पहले वीडियो चुनें।", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, NewReelActivity.class);
        intent.putExtra("video_uri", selectedVideoUri.toString());
        if (selectedAudioUri != null) intent.putExtra("audio_uri", selectedAudioUri.toString());
        startActivity(intent);
    }

    private void showVideoError(String message) {
        if (editorVideoError != null) {
            editorVideoError.setText(message);
            editorVideoError.setVisibility(View.VISIBLE);
        }
        if (editorVideoPreview != null) editorVideoPreview.setVisibility(View.GONE);
    }

    @Override protected void onPause() {
        if (editorVideoPreview != null && editorVideoPreview.isPlaying()) editorVideoPreview.pause();
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        if (editorVideoPreview != null && videoReady) editorVideoPreview.start();
    }

    @Override protected void onDestroy() {
        if (editorVideoPreview != null) editorVideoPreview.stopPlayback();
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (editorVideoPreview != null) editorVideoPreview.pause();
        super.onBackPressed();
    }
}
