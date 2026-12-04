package com.sanskritisathi.app;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class AudioSelectionActivity extends AppCompatActivity {
    private static final int REQUEST_AUDIO = 4101;
    private Uri selectedAudio;
    private MediaPlayer previewPlayer;
    private TextView selectedAudioText;
    private Button previewButton;
    private Button useAudioButton;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audio_selection);

        selectedAudioText = findViewById(R.id.selectedAudioText);
        previewButton = findViewById(R.id.previewAudioButton);
        useAudioButton = findViewById(R.id.useAudioButton);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.chooseAudioButton).setOnClickListener(v -> chooseAudio());
        previewButton.setOnClickListener(v -> togglePreview());
        useAudioButton.setOnClickListener(v -> returnSelectedAudio());
        previewButton.setEnabled(false);
        useAudioButton.setEnabled(false);
    }

    private void chooseAudio() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQUEST_AUDIO);
        } catch (Exception e) {
            Toast.makeText(this, "Audio picker is not available on this device.",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_AUDIO || resultCode != Activity.RESULT_OK
                || data == null || data.getData() == null) {
            return;
        }

        releasePreview();
        selectedAudio = data.getData();
        try {
            if ((data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0) {
                getContentResolver().takePersistableUriPermission(
                        selectedAudio, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
        } catch (SecurityException | IllegalArgumentException ignored) {
            // Some document providers grant a temporary read permission only.
        }

        selectedAudioText.setText(selectedAudio.getLastPathSegment() == null
                ? "Audio selected" : selectedAudio.getLastPathSegment());
        previewButton.setEnabled(true);
        useAudioButton.setEnabled(true);
        previewButton.setText("▶  Preview");
    }

    private void togglePreview() {
        if (selectedAudio == null) return;
        if (previewPlayer != null && previewPlayer.isPlaying()) {
            previewPlayer.pause();
            previewButton.setText("▶  Preview");
            return;
        }
        if (previewPlayer != null) {
            previewPlayer.start();
            previewButton.setText("Ⅱ  Pause");
            return;
        }

        try {
            previewPlayer = new MediaPlayer();
            previewPlayer.setDataSource(this, selectedAudio);
            previewPlayer.setOnPreparedListener(player -> {
                player.start();
                previewButton.setText("Ⅱ  Pause");
            });
            previewPlayer.setOnCompletionListener(player -> previewButton.setText("▶  Preview"));
            previewPlayer.setOnErrorListener((player, what, extra) -> {
                releasePreview();
                previewButton.setText("▶  Preview");
                Toast.makeText(this, "This audio file cannot be previewed.",
                        Toast.LENGTH_LONG).show();
                return true;
            });
            previewPlayer.prepareAsync();
        } catch (Exception e) {
            releasePreview();
            Toast.makeText(this, "Unable to open this audio file.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void returnSelectedAudio() {
        if (selectedAudio == null) return;
        Intent result = new Intent();
        result.setData(selectedAudio);
        result.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        setResult(Activity.RESULT_OK, result);
        finish();
    }

    private void releasePreview() {
        if (previewPlayer != null) {
            try {
                previewPlayer.stop();
            } catch (IllegalStateException ignored) {
                // Player may not have reached the prepared state.
            }
            previewPlayer.release();
            previewPlayer = null;
        }
    }

    @Override
    protected void onDestroy() {
        releasePreview();
        super.onDestroy();
    }
}
