package com.sanskritisathi.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class AudioSelectionActivity extends AppCompatActivity {
    private static final int REQUEST_AUDIO = 4102;
    private TextView selectedAudio;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_audio_selection);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        selectedAudio = findViewById(R.id.selectedAudioText);
        findViewById(R.id.chooseAudioButton).setOnClickListener(v -> openAudioPicker());
    }

    private void openAudioPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/*");
        try {
            startActivityForResult(intent, REQUEST_AUDIO);
        } catch (Exception e) {
            Toast.makeText(this, "No audio document picker is available.", Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_AUDIO || resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        try {
            getContentResolver().takePersistableUriPermission(uri,
                    data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION));
        } catch (SecurityException ignored) {
            // Some document providers grant a temporary URI permission only.
        }
        Intent result = new Intent();
        result.putExtra("audio_uri", uri.toString());
        setResult(RESULT_OK, result);
        selectedAudio.setText("Selected: " + uri.getLastPathSegment());
        finish();
    }
}