package com.sanskritisathi.app;

import android.app.Activity;
import android.content.Intent;
import android.annotation.SuppressLint;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class AudioSelectionActivity extends AppCompatActivity {
    private static final int REQUEST_AUDIO = 410;
    private TextView selectedAudioText;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audio_selection);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        selectedAudioText = findViewById(R.id.selectedAudioText);
        Button chooseAudioButton = findViewById(R.id.chooseAudioButton);
        chooseAudioButton.setOnClickListener(v -> openAudioPicker());
    }

    private void openAudioPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/*");
        try {
            startActivityForResult(intent, REQUEST_AUDIO);
        } catch (android.content.ActivityNotFoundException exception) {
            Toast.makeText(this, "No file picker is available on this device.", Toast.LENGTH_LONG).show();
        }
    }

    @SuppressLint("WrongConstant")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_AUDIO || resultCode != Activity.RESULT_OK || data == null) {
            return;
        }

        Uri audioUri = data.getData();
        if (audioUri == null) {
            Toast.makeText(this, "The selected audio file could not be opened.", Toast.LENGTH_SHORT).show();
            return;
        }

        int takeFlags = data.getFlags()
                & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        if ((takeFlags & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0
                || (takeFlags & Intent.FLAG_GRANT_WRITE_URI_PERMISSION) != 0) {
            try {
                getContentResolver().takePersistableUriPermission(audioUri, takeFlags);
            } catch (SecurityException ignored) {
                // A provider may grant only temporary access; the URI is still returned to the caller.
            }
        }

        Intent result = new Intent();
        result.putExtra("audio_uri", audioUri.toString());
        setResult(Activity.RESULT_OK, result);
        selectedAudioText.setText("Audio selected ✓");
        finish();
    }
}
