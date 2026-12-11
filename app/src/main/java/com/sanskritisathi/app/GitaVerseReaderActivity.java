package com.sanskritisathi.app;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Toast;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.speech.tts.TextToSpeech;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.io.OutputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Offline verse reader backed by assets/gita/gita_verses.json. */
public class GitaVerseReaderActivity extends AppCompatActivity {
    public static final String EXTRA_CHAPTER_NUMBER = "gita_chapter_number";
    public static final String EXTRA_VERSE_NUMBER = "gita_verse_number";
    private final List<JSONObject> verses = new ArrayList<>();
    private int index = 0;
    private Spinner language;
    private TextView heading, verseNo, sanskrit, translation, meaning, status;
    private TextView originalLabel, translationLabel, meaningLabel;
    private Button favoriteButton, previousButton, nextButton, shareButton, listenButton, pdfButton, practiceButton, learnedButton;
    private boolean practiceMode;
    private TextToSpeech textToSpeech;
    private boolean textToSpeechReady;
    private ActivityResultLauncher<Intent> pdfCreator;
    private final ExecutorService dataLoader = Executors.newSingleThreadExecutor();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        pdfCreator = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null
                            && result.getData().getData() != null) {
                        exportCurrentVersePdf(result.getData().getData());
                    }
                });
        textToSpeech = new TextToSpeech(this, status -> {
            textToSpeechReady = status == TextToSpeech.SUCCESS;
        });
        buildUi();
        load(getIntent().getIntExtra(EXTRA_CHAPTER_NUMBER, 1),
                getIntent().getIntExtra(EXTRA_VERSE_NUMBER, 1));
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(24));
        root.setBackgroundColor(0xFFFFFDF7);
        scroll.addView(root);
        heading = addText(root, "श्रीमद्भगवद्गीता", 26, true);
        heading.setTextColor(0xFFE65100);
        heading.setGravity(Gravity.CENTER);
        verseNo = addText(root, "", 16, true);
        verseNo.setId(R.id.gitaVerseNumberText);
        verseNo.setGravity(Gravity.CENTER);
        addText(root, "भाषा चुनें / Choose language", 14, true);
        language = new Spinner(this);
        language.setId(R.id.gitaLanguageSpinner);
        language.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"संस्कृत", "हिन्दी", "English", "ગુજરાતી"}));
        int savedLanguage = getSharedPreferences("GitaReaderPrefs", MODE_PRIVATE)
                .getInt("language_position", 0);
        language.setSelection(Math.max(0, Math.min(3, savedLanguage)), false);
        root.addView(language, new LinearLayout.LayoutParams(-1, dp(48)));
        originalLabel = addText(root, "मूल संस्कृत श्लोक", 15, true);
        originalLabel.setTextColor(0xFFE65100);
        sanskrit = addText(root, "", 23, true);
        sanskrit.setGravity(Gravity.CENTER);
        stylePanel(sanskrit, 0xFFFFF3E0);
        translationLabel = addText(root, "अनुवाद / Translation", 15, true);
        translationLabel.setTextColor(0xFFE65100);
        translation = addText(root, "", 18, false);
        translation.setId(R.id.gitaTranslationText);
        stylePanel(translation, 0xFFFFFFFF);
        meaningLabel = addText(root, "सरल व्याख्या / Simple explanation", 15, true);
        meaningLabel.setTextColor(0xFFE65100);
        meaning = addText(root, "", 17, false);
        stylePanel(meaning, 0xFFFFF8E8);
        status = addText(root, "", 13, false);
        practiceButton = new Button(this);
        practiceButton.setAllCaps(false);
        learnedButton = new Button(this);
        learnedButton.setAllCaps(false);
        root.addView(practiceButton, new LinearLayout.LayoutParams(-1, dp(48)));
        root.addView(learnedButton, new LinearLayout.LayoutParams(-1, dp(48)));
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        previousButton = new Button(this);
        nextButton = new Button(this);
        previousButton.setAllCaps(false);
        nextButton.setAllCaps(false);
        controls.addView(previousButton, new LinearLayout.LayoutParams(0, dp(52), 1));
        controls.addView(nextButton, new LinearLayout.LayoutParams(0, dp(52), 1));
        root.addView(controls);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.VERTICAL);
        LinearLayout actionRowOne = new LinearLayout(this);
        LinearLayout actionRowTwo = new LinearLayout(this);
        favoriteButton = new Button(this);
        shareButton = new Button(this);
        listenButton = new Button(this);
        pdfButton = new Button(this);
        favoriteButton.setAllCaps(false);
        shareButton.setAllCaps(false);
        listenButton.setAllCaps(false);
        pdfButton.setAllCaps(false);
        actionRowOne.addView(favoriteButton, new LinearLayout.LayoutParams(0, dp(48), 1));
        actionRowOne.addView(shareButton, new LinearLayout.LayoutParams(0, dp(48), 1));
        actionRowTwo.addView(listenButton, new LinearLayout.LayoutParams(0, dp(48), 1));
        actionRowTwo.addView(pdfButton, new LinearLayout.LayoutParams(0, dp(48), 1));
        actions.addView(actionRowOne);
        actions.addView(actionRowTwo);
        root.addView(actions);
        favoriteButton.setOnClickListener(v -> toggleFavorite());
        shareButton.setOnClickListener(v -> shareCurrentVerse());
        listenButton.setOnClickListener(v -> speakCurrentVerse());
        pdfButton.setOnClickListener(v -> requestPdfExport());
        practiceButton.setOnClickListener(v -> { practiceMode = !practiceMode; render(); });
        learnedButton.setOnClickListener(v -> markLearned());

        previousButton.setOnClickListener(v -> step(-1));
        nextButton.setOnClickListener(v -> step(1));
        language.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                getSharedPreferences("GitaReaderPrefs", MODE_PRIVATE).edit()
                        .putInt("language_position", pos).apply();
                render();
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> p) { }
        });
        setContentView(scroll);
    }

    private TextView addText(LinearLayout parent, String value, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size);
         t.setTextColor(0xFF3B2117);
        t.setPadding(dp(14), dp(12), dp(14), dp(12));
        t.setLineSpacing(dp(5), 1.0f);
        if (bold) t.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(10);
        parent.addView(t, params);
        return t;
    }

    private void addSectionLabel(LinearLayout parent, String label) {
        TextView text = addText(parent, label, 15, true);
        text.setTextColor(0xFFE65100);
        text.setPadding(dp(2), dp(14), dp(2), dp(4));
    }

    private void stylePanel(TextView view, int color) {
        android.graphics.drawable.GradientDrawable panel =
                new android.graphics.drawable.GradientDrawable();
        panel.setColor(color);
        panel.setCornerRadius(dp(14));
        panel.setStroke(dp(1), 0xFFEADCCB);
        view.setBackground(panel);
    }

    private void load(int chapter, int requestedVerse) {
        heading.setText("श्रीमद्भगवद्गीता\nअध्याय " + chapter);
        status.setText("श्लोक लोड हो रहे हैं…");

        dataLoader.execute(() -> {
            ArrayList<JSONObject> chapterVerses = new ArrayList<>();
            String loadError = null;
            try (InputStream in = getAssets().open("gita/gita_verses.json");
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                JSONArray data = new JSONArray(out.toString(StandardCharsets.UTF_8.name()));
                for (int i = 0; i < data.length(); i++) {
                    JSONObject item = data.getJSONObject(i);
                    if (item.optInt("chapter") == chapter) chapterVerses.add(item);
                }
                chapterVerses.sort((a, b) ->
                        Integer.compare(a.optInt("verse"), b.optInt("verse")));
            } catch (Exception exception) {
                loadError = exception.getMessage();
            }

            final String error = loadError;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                verses.clear();
                verses.addAll(chapterVerses);
                index = 0;
                for (int i = 0; i < verses.size(); i++) {
                    if (verses.get(i).optInt("verse") == requestedVerse) {
                        index = i;
                        break;
                    }
                }
                if (error != null) {
                    status.setText("गीता dataset लोड नहीं हुआ: " + error);
                } else if (verses.isEmpty()) {
                    status.setText("इस अध्याय के श्लोक assets में उपलब्ध नहीं हैं।");
                } else {
                    render();
                }
            });
        });
    }

    private void step(int delta) {
        if (verses.isEmpty()) return;
        index = Math.max(0, Math.min(verses.size() - 1, index + delta));
        render();
    }

    private void render() {
        if (verses.isEmpty()) return;
        JSONObject v = verses.get(index);
        int lang = language.getSelectedItemPosition();
        String key = lang == 0 ? "sa" : lang == 1 ? "hi" : lang == 2 ? "en" : "gu";
        String meaningKey = lang == 0 ? "" : lang == 1 ? "meaning_hi" : lang == 2 ? "meaning_en" : "meaning_gu";
        String chapterHeading = lang == 2 ? "Chapter " : lang == 3 ? "અધ્યાય " : "अध्याय ";
        heading.setText(lang == 2 ? "The Bhagavad Gita" : lang == 3 ? "શ્રીમદ્ ભગવદ્ ગીતા" : "श्रीमद्भगवद्गीता");
        verseNo.setText(chapterHeading + v.optInt("chapter") + "  •  "
                + (lang == 2 ? "Verse " : lang == 3 ? "શ્લોક " : "श्लोक ")
                + v.optInt("verse") + "  (" + (index + 1) + "/" + verses.size() + ")");
        originalLabel.setText(lang == 2 ? "Original Sanskrit verse" : lang == 3
                ? "મૂળ સંસ્કૃત શ્લોક" : "मूल संस्कृत श्लोक");
        translationLabel.setText(lang == 2 ? "Translation" : lang == 3 ? "અનુવાદ" : lang == 0
                ? "संस्कृत मूल पाठ" : "अनुवाद");
        meaningLabel.setText(lang == 2 ? "Simple explanation" : lang == 3
                ? "સરળ સમજૂતી" : lang == 0 ? "मूल पाठ" : "सरल व्याख्या");
        previousButton.setText(lang == 2 ? "Previous" : lang == 3 ? "પાછળ" : "पिछला");
        nextButton.setText(lang == 2 ? "Next" : lang == 3 ? "આગળ" : "अगला");
        shareButton.setText(lang == 2 ? "Share" : lang == 3 ? "શેર" : "साझा करें");
        listenButton.setText(lang == 2 ? "Listen" : lang == 3 ? "સાંભળો" : "सुनें");
        pdfButton.setText("PDF");
        boolean learned = isLearned();
        practiceButton.setText(lang == 2 ? (practiceMode ? "Show verse" : "Practice from memory")
                : lang == 3 ? (practiceMode ? "શ્લોક બતાવો" : "યાદ અભ્યાસ કરો")
                : (practiceMode ? "श्लोक दिखाएँ" : "याद अभ्यास करें"));
        learnedButton.setText(lang == 2 ? (learned ? "✓ Learned" : "Mark as learned")
                : lang == 3 ? (learned ? "✓ યાદ થયું" : "યાદ થઈ ગયું")
                : (learned ? "✓ याद हो गया" : "याद हो गया चिह्नित करें"));
        sanskrit.setText(practiceMode ? (lang == 2 ? "Recall the Sanskrit verse, then tap Show verse." : lang == 3 ? "સંસ્કૃત શ્લોક યાદ કરો, પછી બતાવો દબાવો." : "संस्कृत श्लोक मन में दोहराएँ, फिर श्लोक दिखाएँ दबाएँ।") : v.optString("sa", ""));
        String translatedText = v.optString(key, "").trim();
        String explanationText = v.optString(meaningKey, "").trim();
        String languageName = lang == 0 ? "संस्कृत" : lang == 1 ? "हिन्दी" : lang == 2 ? "English" : "ગુજરાતી";
        String missingTranslation = lang == 0
                ? "संस्कृत मूल पाठ उपलब्ध नहीं है।"
                : lang == 1
                ? "इस श्लोक का हिंदी अनुवाद अभी उपलब्ध नहीं है।"
                : lang == 2
                ? "The translation for this verse is not available yet."
                : "આ શ્લોકનો ગુજરાતી અનુવાદ હજી ઉપલબ્ધ નથી.";
        String missingExplanation = lang == 0
                ? "संस्कृत में सरल व्याख्या इस dataset में उपलब्ध नहीं है।"
                : lang == 1
                ? "इस श्लोक की सरल हिंदी व्याख्या अभी उपलब्ध नहीं है।"
                : lang == 2
                ? "A simple explanation for this verse is not available yet."
                : "આ શ્લોકની સરળ ગુજરાતી સમજૂતી હજી ઉપલબ્ધ નથી.";
        translation.setText(translatedText.isEmpty() ? missingTranslation : translatedText);
        meaning.setText(explanationText.isEmpty() ? missingExplanation : explanationText);
        boolean contentComplete = !translatedText.isEmpty() && !explanationText.isEmpty();
        status.setText("मूल संस्कृत • " + languageName
                + (contentComplete
                ? " • Translation and explanation available"
                : " • Content incomplete"));
        updateFavoriteButton();
    }
    private String learnedKey() {
        if (verses.isEmpty()) return "";
        JSONObject verse = verses.get(index);
        return "learned_" + verse.optInt("chapter") + "_" + verse.optInt("verse");
    }

    private boolean isLearned() {
        return getSharedPreferences("GitaMemorization", MODE_PRIVATE)
                .getBoolean(learnedKey(), false);
    }

    private void markLearned() {
        if (verses.isEmpty()) return;
        boolean learned = !isLearned();
        getSharedPreferences("GitaMemorization", MODE_PRIVATE).edit()
                .putBoolean(learnedKey(), learned).apply();
        render();
        int lang = language.getSelectedItemPosition();
        String message = lang == 2 ? (learned ? "Verse marked as learned" : "Learning mark removed")
                : lang == 3 ? (learned ? "શ્લોક યાદ તરીકે સાચવ્યો" : "યાદનો નિશાન દૂર કર્યો")
                : (learned ? "श्लोक याद के रूप में सहेजा" : "याद का निशान हटा दिया");
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private String favoriteKey() {
        if (verses.isEmpty()) return "";
        JSONObject verse = verses.get(index);
        return "verse_" + verse.optInt("chapter") + "_" + verse.optInt("verse");
    }

    private boolean isFavorite() {
        return getSharedPreferences("GitaFavorites", MODE_PRIVATE)
                .getBoolean(favoriteKey(), false);
    }

    private void updateFavoriteButton() {
        if (favoriteButton == null || verses.isEmpty()) return;
        boolean saved = isFavorite();
        int lang = language == null ? 0 : language.getSelectedItemPosition();
        String label;
        if (lang == 2) label = saved ? "★ Saved" : "☆ Save";
        else if (lang == 3) label = saved ? "★ સાચવ્યું" : "☆ સાચવો";
        else label = saved ? "★ सहेजा गया" : "☆ सहेजें";
        favoriteButton.setText(label);
    }

    private void toggleFavorite() {
        if (verses.isEmpty()) return;
        boolean saved = !isFavorite();
        getSharedPreferences("GitaFavorites", MODE_PRIVATE).edit()
                .putBoolean(favoriteKey(), saved).apply();
        updateFavoriteButton();
        int lang = language.getSelectedItemPosition();
        String message = lang == 2 ? (saved ? "Favorite saved" : "Favorite removed")
                : lang == 3 ? (saved ? "મનપસંદમાં સાચવ્યું" : "મનપસંદમાંથી દૂર કર્યું")
                : (saved ? "पसंदीदा में सहेजा गया" : "पसंदीदा से हटाया गया");
        Toast.makeText(this, message,
                Toast.LENGTH_SHORT).show();
    }

    private void shareCurrentVerse() {
        if (verses.isEmpty()) return;
        JSONObject verse = verses.get(index);
        int lang = language.getSelectedItemPosition();
        String key = lang == 0 ? "sa" : lang == 1 ? "hi" : lang == 2 ? "en" : "gu";
        String shareText = "श्रीमद्भगवद्गीता • " + verse.optInt("chapter") + "."
                + verse.optInt("verse") + "\n\n"
                + verse.optString("sa", "") + "\n\n"
                + verse.optString(key, "");
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, shareText);
        String chooserTitle = lang == 2 ? "Share Gita verse"
                : lang == 3 ? "ગીતા શ્લોક શેર કરો" : "गीता श्लोक साझा करें";
        startActivity(Intent.createChooser(intent, chooserTitle));
    }

    private void speakCurrentVerse() {
        if (verses.isEmpty()) return;
        if (!textToSpeechReady || textToSpeech == null) {
            Toast.makeText(this, "Device speech engine is not ready", Toast.LENGTH_SHORT).show();
            return;
        }
        JSONObject verse = verses.get(index);
        int selected = language.getSelectedItemPosition();
        String key = selected == 0 ? "sa" : selected == 1 ? "hi" : selected == 2 ? "en" : "gu";
        String speech = verse.optString(key, "").trim();
        if (speech.isEmpty()) {
            Toast.makeText(this, "इस भाषा का पाठ उपलब्ध नहीं है", Toast.LENGTH_SHORT).show();
            return;
        }
        Locale locale = selected == 0 ? new Locale("sa")
                : selected == 1 ? new Locale("hi", "IN")
                : selected == 2 ? new Locale("en", "IN")
                : new Locale("gu", "IN");
        int languageStatus = textToSpeech.setLanguage(locale);
        if (languageStatus == TextToSpeech.LANG_MISSING_DATA
                || languageStatus == TextToSpeech.LANG_NOT_SUPPORTED) {
            Toast.makeText(this, "इस भाषा के लिए device TTS voice उपलब्ध नहीं है",
                    Toast.LENGTH_LONG).show();
            return;
        }
        textToSpeech.speak(speech, TextToSpeech.QUEUE_FLUSH, null,
                "gita_" + verse.optInt("chapter") + "_" + verse.optInt("verse"));
    }

    private void requestPdfExport() {
        if (verses.isEmpty()) return;
        JSONObject verse = verses.get(index);
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_TITLE, "Bhagavad_Gita_"
                + verse.optInt("chapter") + "_" + verse.optInt("verse") + ".pdf");
        pdfCreator.launch(intent);
    }

    private void exportCurrentVersePdf(Uri destination) {
        if (verses.isEmpty()) return;
        PdfDocument document = new PdfDocument();
        try (OutputStream output = getContentResolver().openOutputStream(destination)) {
            if (output == null) throw new IllegalStateException("Unable to open selected PDF destination");
            JSONObject verse = verses.get(index);
            String chapterVerse = verse.optInt("chapter") + "." + verse.optInt("verse");
            String selectedText = translation.getText().toString();
            String explanationText = meaning.getText().toString();
            String content = "श्रीमद्भगवद्गीता\nअध्याय-श्लोक: " + chapterVerse
                    + "\n\nमूल संस्कृत श्लोक\n" + verse.optString("sa", "")
                    + "\n\nचयनित भाषा का अनुवाद\n" + selectedText
                    + "\n\nसरल व्याख्या\n" + explanationText;
            TextPaint bodyPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            bodyPaint.setColor(Color.BLACK);
            bodyPaint.setTextSize(15f);
            StaticLayout layout = StaticLayout.Builder.obtain(
                    content, 0, content.length(), bodyPaint, 515)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(5f, 1f)
                    .build();

            int pageWidth = 595;
            int pageHeight = 842;
            int contentTop = 76;
            int contentBottom = 795;
            int measuredLineHeight = layout.getLineCount() == 0
                    ? 1 : Math.max(1, layout.getLineBottom(0) - layout.getLineTop(0));
            int linesPerPage = Math.max(1,
                    (contentBottom - contentTop) / measuredLineHeight);
            int pageNumber = 1;

            for (int firstLine = 0; firstLine < layout.getLineCount();
                 firstLine += linesPerPage, pageNumber++) {
                PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                        pageWidth, pageHeight, pageNumber).create();
                PdfDocument.Page page = document.startPage(pageInfo);
                Canvas canvas = page.getCanvas();

                Paint header = new Paint(Paint.ANTI_ALIAS_FLAG);
                header.setColor(Color.rgb(105, 55, 25));
                header.setTextSize(16f);
                header.setTypeface(android.graphics.Typeface.create(
                        "sans-serif-medium", android.graphics.Typeface.BOLD));
                canvas.drawText("Sanskriti Sathi • Bhagavad Gita", 40, 42, header);

                canvas.save();
                canvas.clipRect(40, contentTop, pageWidth - 40, contentBottom);
                canvas.translate(40, contentTop - layout.getLineTop(firstLine));
                layout.draw(canvas);
                canvas.restore();

                Paint footer = new Paint(Paint.ANTI_ALIAS_FLAG);
                footer.setColor(Color.DKGRAY);
                footer.setTextSize(10f);
                canvas.drawText("Page " + pageNumber, pageWidth - 80, 822, footer);
                document.finishPage(page);
            }

            document.writeTo(output);
            Toast.makeText(this, "PDF saved", Toast.LENGTH_LONG).show();
        } catch (Exception exception) {
            Toast.makeText(this, "PDF export failed: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
        } finally {
            document.close();
        }
    }

    @Override
    protected void onDestroy() {
        dataLoader.shutdownNow();
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }

    private int dp(int x) { return (int)(x * getResources().getDisplayMetrics().density + 0.5f); }
}
