package com.sanskritisathi.app;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class AudioSelectionActivity extends AppCompatActivity {
    private ActivityResultLauncher<Intent> audioPicker;
    private TextView selectedAudioText;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        audioPicker = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
                    Uri uri = result.getData().getData();
                    if (uri == null) return;
                    Intent selection = new Intent();
                    selection.setDataAndType(uri, "audio/*");
                    selection.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    setResult(RESULT_OK, selection);
                    selectedAudioText.setText("Selected: " + displayName(uri));
                    Toast.makeText(this, "Audio selected", Toast.LENGTH_SHORT).show();
                    finish();
                });
        setContentView(R.layout.activity_audio_selection);
        selectedAudioText = findViewById(R.id.selectedAudioText);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        Button chooseAudio = findViewById(R.id.chooseAudioButton);
        chooseAudio.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("audio/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            audioPicker.launch(intent);
        });
    }

    private String displayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (column >= 0) return cursor.getString(column);
            }
        } catch (Exception ignored) { }
        return "Audio file";
    }
}
