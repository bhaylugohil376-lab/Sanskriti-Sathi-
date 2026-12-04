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

    private final ActivityResultLauncher<Intent> audioPicker =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null
                                && result.getData().getData() != null) {
                            selectedAudioUri = result.getData().getData();
                            // AudioSelectionActivity already attempted to persist the document grant.
                            // The result intent may carry only a temporary read grant on some providers.
                            Toast.makeText(this, "Audio selected. Audio mixing/export is not yet available.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reel_editor);
        bindViews();
        getVideoUri();
        if (selectedVideoUri == null) return;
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
            Toast.makeText(this, "Video not received.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        try {
            selectedVideoUri = Uri.parse(uriString);
        } catch (Exception e) {
            Toast.makeText(this, "Invalid video.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupVideoPreview() {
        if (editorVideoPreview == null || selectedVideoUri == null) return;
        editorVideoError.setVisibility(View.GONE);
        try {
            editorVideoPreview.setVideoURI(selectedVideoUri);
            editorVideoPreview.setOnPreparedListener(player -> {
                videoReady = true;
                player.setLooping(true);
                editorVideoPreview.start();
            });
            editorVideoPreview.setOnErrorListener((player, what, extra) -> {
                videoReady = false;
                showVideoError();
                return true;
            });
            editorVideoPreview.setOnClickListener(v -> toggleVideo());
        } catch (Exception e) {
            showVideoError();
        }
    }

    private void toggleVideo() {
        if (!videoReady || editorVideoPreview == null) return;
        if (editorVideoPreview.isPlaying()) editorVideoPreview.pause();
        else editorVideoPreview.start();
    }

    private void setupTools() {
        if (toolAudio != null) {
            toolAudio.setOnClickListener(v ->
                    audioPicker.launch(new Intent(this, AudioSelectionActivity.class)));
        }
        setUnavailableTool(toolText, "Text overlay");
        setUnavailableTool(toolVoice, "Voice recording");
        setUnavailableTool(toolCaptions, "Caption generation");
        setUnavailableTool(toolStickers, "Sticker overlay");
        if (toolEdits != null) {
            toolEdits.setOnClickListener(v ->
                    startActivity(new Intent(this, FiltersActivity.class)));
        }
    }

    private void setUnavailableTool(TextView view, String feature) {
        if (view != null) {
            view.setOnClickListener(v -> Toast.makeText(this,
                    feature + " is not implemented yet; no fake action was performed.",
                    Toast.LENGTH_LONG).show());
        }
    }

    private void setupNextButton() {
        if (editorNextButton != null) editorNextButton.setOnClickListener(v -> openNewReel());
    }

    private void openNewReel() {
        if (selectedVideoUri == null) {
            Toast.makeText(this, "Select a video first.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, NewReelActivity.class);
        intent.putExtra("video_uri", selectedVideoUri.toString());
        if (selectedAudioUri != null) {
            intent.putExtra("audio_uri", selectedAudioUri.toString());
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        startActivity(intent);
    }

    private void showVideoError() {
        if (editorVideoError != null) {
            editorVideoError.setText("Video preview unavailable");
            editorVideoError.setVisibility(View.VISIBLE);
        }
        Toast.makeText(this, "Unable to preview this video.", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onPause() {
        if (editorVideoPreview != null && editorVideoPreview.isPlaying()) {
            editorVideoPreview.pause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (editorVideoPreview != null && videoReady) editorVideoPreview.start();
    }

    @Override
    protected void onDestroy() {
        if (editorVideoPreview != null) editorVideoPreview.stopPlayback();
        super.onDestroy();
    }
}
