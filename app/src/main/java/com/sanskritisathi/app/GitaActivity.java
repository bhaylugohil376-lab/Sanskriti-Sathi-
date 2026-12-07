package com.sanskritisathi.app;

import android.os.Bundle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Spinner;

import java.util.ArrayList;

public class GitaActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GitaAdapter adapter;
    private ArrayList<Gita> gitaList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gita);

        Spinner languageSpinner = findViewById(R.id.gitaLanguageSpinner);
        String[] languages = {"संस्कृत", "हिन्दी", "English", "ગુજરાતી"};
        ArrayAdapter<String> languageAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, languages);
        languageAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        languageSpinner.setAdapter(languageAdapter);
        int savedLanguage = getSharedPreferences("GitaReaderPrefs", MODE_PRIVATE)
                .getInt("language_position", 0);
        languageSpinner.setSelection(Math.max(0, Math.min(3, savedLanguage)), false);
        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view,
                                       int position, long id) {
                getSharedPreferences("GitaReaderPrefs", MODE_PRIVATE).edit()
                        .putInt("language_position", position).apply();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        android.widget.Button favoritesButton = findViewById(R.id.gitaFavoritesButton);
        favoritesButton.setOnClickListener(v ->
                startActivity(new android.content.Intent(this, GitaFavoritesActivity.class)));

        recyclerView = findViewById(R.id.gitaRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        gitaList = new ArrayList<>();

        gitaList.add(new Gita(
                "Chapter 1",
                "Arjuna Vishada Yoga",
                "युद्धभूमि में अर्जुन अपने संबंधियों, आचार्यों और प्रियजनों को सामने देखकर गहरे द्वंद्व में पड़ जाते हैं। उनके भीतर कर्तव्य और व्यक्तिगत भावनाओं के बीच संघर्ष उत्पन्न होता है।",
                "कर्तव्य के कठिन समय में मन की उलझन को समझना और सही निर्णय के लिए विवेक का सहारा लेना इस अध्याय की महत्वपूर्ण भूमिका है।",
                "यह अध्याय आगे होने वाले आध्यात्मिक संवाद की भूमिका तैयार करता है। अर्जुन की दुविधा ही वह परिस्थिति बनती है जिसमें श्रीकृष्ण कर्म, आत्मा, ज्ञान और भक्ति का विस्तृत मार्ग समझाते हैं।"
        ));

        gitaList.add(new Gita(
                "Chapter 2",
                "Sankhya Yoga",
                "श्रीकृष्ण अर्जुन को आत्मा की नश्वर शरीर से भिन्न प्रकृति, कर्तव्य और स्थिर बुद्धि के विषय में समझाते हैं।",
                "फल की आसक्ति छोड़कर कर्तव्य करना, सुख-दुःख में संतुलन रखना और विवेकपूर्ण बुद्धि विकसित करना प्रमुख शिक्षाएँ हैं।",
                "मनुष्य को अपने कर्तव्य से भागने के बजाय समझ और संतुलन के साथ कार्य करना चाहिए। स्थिर बुद्धि वाला व्यक्ति परिस्थितियों से अत्यधिक प्रभावित हुए बिना अपने धर्म का पालन करता है।"
        ));

        gitaList.add(new Gita(
                "Chapter 3",
                "Karma Yoga",
                "इस अध्याय में कर्म और कर्तव्य का महत्व समझाया गया है। मनुष्य जीवन में कर्म से पूरी तरह बच नहीं सकता।",
                "निष्काम भाव से कर्म करना और अपने कार्यों को व्यापक कल्याण से जोड़ना कर्मयोग का आधार है।",
                "कर्मयोग का अर्थ केवल काम करना नहीं बल्कि उसके परिणाम के प्रति अत्यधिक आसक्ति छोड़े हुए जिम्मेदारी से कार्य करना है।"
        ));

        gitaList.add(new Gita(
                "Chapter 4",
                "Jnana Karma Sannyasa Yoga",
                "श्रीकृष्ण आध्यात्मिक ज्ञान, कर्म की प्रकृति और धर्म की रक्षा के लिए दिव्य अवतार की अवधारणा समझाते हैं।",
                "सही ज्ञान कर्म को समझने का दृष्टिकोण बदलता है। ज्ञान और विवेक से किया गया कर्म व्यक्ति को आंतरिक स्वतंत्रता की ओर ले जाता है।",
                "इस अध्याय में ज्ञान को अज्ञान दूर करने वाला साधन बताया गया है। गुरु, अध्ययन और विवेक के माध्यम से मनुष्य अपने कर्मों को अधिक स्पष्टता से समझ सकता है।"
        ));

        gitaList.add(new Gita(
                "Chapter 5",
                "Karma Sannyasa Yoga",
                "यह अध्याय कर्म-संन्यास और कर्मयोग के संबंध को समझाता है। दोनों मार्गों के उद्देश्य और उनके व्यावहारिक स्वरूप पर चर्चा होती है।",
                "आसक्ति छोड़कर कर्म करना और भीतर से त्याग की भावना रखना महत्वपूर्ण है।",
                "वास्तविक त्याग केवल बाहरी कर्म छोड़ना नहीं है। अपने कार्य करते हुए भी अहंकार और फल की अत्यधिक अपेक्षा से मुक्त होना आध्यात्मिक दृष्टि से महत्वपूर्ण माना गया है।"
        ));

        gitaList.add(new Gita(
                "Chapter 6",
                "Dhyana Yoga",
                "इस अध्याय में मन को अनुशासित करने, ध्यान करने और आत्मसंयम विकसित करने का मार्ग बताया गया है।",
                "नियमित अभ्यास, संयम, संतुलित जीवन और मन को एकाग्र करना ध्यान की महत्वपूर्ण आधारशिलाएँ हैं।",
                "मन कभी चंचल हो सकता है, इसलिए अभ्यास और धैर्य आवश्यक हैं। ध्यान का उद्देश्य केवल शांति प्राप्त करना नहीं बल्कि अपने भीतर स्थिरता और आत्म-जागरूकता विकसित करना है।"
        ));

        gitaList.add(new Gita(
                "Chapter 7",
                "Jnana Vijnana Yoga",
                "श्रीकृष्ण ज्ञान और अनुभूति के माध्यम से परम सत्य तथा संसार के साथ उसके संबंध को समझाते हैं।",
                "ज्ञान के साथ अनुभव और भक्ति का महत्व बताया गया है। संसार की विविधता के पीछे एक व्यापक आध्यात्मिक आधार को समझना इस अध्याय का विषय है।",
                "यह अध्याय बताता है कि केवल जानकारी पर्याप्त नहीं; आध्यात्मिक समझ तब गहरी होती है जब ज्ञान जीवन के अनुभव और आचरण में उतरता है।"
        ));

        gitaList.add(new Gita(
                "Chapter 8",
                "Akshara Brahma Yoga",
                "इस अध्याय में ब्रह्म, आत्मा, कर्म और परम लक्ष्य जैसे विषयों की चर्चा की जाती है।",
                "अंतिम समय में भी मन की दिशा और जीवनभर की साधना के महत्व पर विशेष ध्यान दिया गया है।",
                "मनुष्य जिस सत्य को जीवनभर स्मरण और साधना के माध्यम से समझता है, उसकी चेतना उसी दिशा में विकसित होती है। इसलिए नियमित आध्यात्मिक अभ्यास महत्वपूर्ण है।"
        ));

        gitaList.add(new Gita(
                "Chapter 9",
                "Raja Vidya Raja Guhya Yoga",
                "श्रीकृष्ण सर्वोच्च आध्यात्मिक ज्ञान और भक्ति के सरल तथा गहन मार्ग को समझाते हैं।",
                "भक्ति में श्रद्धा, समर्पण और ईश्वर के प्रति आंतरिक संबंध का महत्व बताया गया है।",
                "यह अध्याय आध्यात्मिक जीवन को केवल कठिन साधना तक सीमित नहीं करता। श्रद्धा और समर्पित भाव से किए गए कर्म भी साधना का रूप ले सकते हैं।"
        ));

        gitaList.add(new Gita(
                "Chapter 10",
                "Vibhuti Yoga",
                "श्रीकृष्ण अपनी दिव्य विभूतियों के माध्यम से बताते हैं कि संसार की महान और श्रेष्ठ अभिव्यक्तियों में दिव्यता को किस प्रकार देखा जा सकता है।",
                "श्रेष्ठता, शक्ति, ज्ञान और सौंदर्य को परम सत्य की व्यापक अभिव्यक्ति के रूप में देखना इस अध्याय की प्रमुख शिक्षा है।",
                "संसार की विविध महानताओं को देखकर अहंकार करने के बजाय उनमें व्यापक दिव्य व्यवस्था का अनुभव करना व्यक्ति की दृष्टि को अधिक विनम्र और व्यापक बना सकता है।"
        ));

        gitaList.add(new Gita(
                "Chapter 11",
                "Vishvarupa Darshana Yoga",
                "अर्जुन को श्रीकृष्ण के विराट स्वरूप का दर्शन होता है। इस अनुभव से उन्हें दिव्य सत्ता की व्यापकता और विश्वरूप का बोध होता है।",
                "व्यक्तिगत दृष्टि से आगे बढ़कर सम्पूर्ण सृष्टि को एक व्यापक व्यवस्था के रूप में देखना इस अध्याय का केंद्रीय विचार है।",
                "विराट रूप का दर्शन अर्जुन की समझ को बदल देता है। वे देखते हैं कि उनका व्यक्तिगत दृष्टिकोण सम्पूर्ण विश्व-व्यवस्था का केवल एक छोटा हिस्सा है।"
        ));

        gitaList.add(new Gita(
                "Chapter 12",
                "Bhakti Yoga",
                "इस अध्याय में भक्ति के मार्ग और भक्त के गुणों का वर्णन किया गया है।",
                "श्रद्धा, करुणा, अहंकार से दूरी, संतुलन और सभी के प्रति सद्भाव भक्त के महत्वपूर्ण गुण बताए गए हैं।",
                "भक्ति केवल पूजा की बाहरी प्रक्रिया नहीं बल्कि जीवन में विनम्रता, प्रेम, संयम और दूसरों के प्रति सम्मान विकसित करने का मार्ग भी है।"
        ));

        gitaList.add(new Gita(
                "Chapter 13",
                "Kshetra Kshetrajna Vibhaga Yoga",
                "श्रीकृष्ण शरीर और उसे जानने वाले चेतन तत्व के बीच अंतर समझाते हैं।",
                "शरीर, मन और अनुभवों का निरीक्षण करते हुए अपने वास्तविक स्वरूप को समझने का प्रयास ज्ञान का महत्वपूर्ण भाग है।",
                "यह अध्याय व्यक्ति को अपने शरीर और मानसिक अनुभवों को समझने के साथ-साथ उस चेतना पर विचार करने के लिए प्रेरित करता है जो इन अनुभवों को जानती है।"
        ));

        gitaList.add(new Gita(
                "Chapter 14",
                "Gunatraya Vibhaga Yoga",
                "इस अध्याय में प्रकृति के तीन गुण—सत्त्व, रजस् और तमस्—और उनके मनुष्य के व्यवहार पर प्रभाव को समझाया गया है।",
                "सत्त्व स्पष्टता और संतुलन से, रजस् सक्रियता और इच्छा से तथा तमस् जड़ता और भ्रम से संबंधित बताया गया है।",
                "अपने व्यवहार और मानसिक अवस्थाओं को पहचानना आत्म-विकास में मदद करता है। उद्देश्य गुणों को समझकर उनसे ऊपर उठने की दिशा में प्रयास करना है।"
        ));

        gitaList.add(new Gita(
                "Chapter 15",
                "Purushottama Yoga",
                "श्रीकृष्ण संसार की तुलना एक उल्टे वृक्ष के रूपक से करते हैं और परम पुरुष के स्वरूप की चर्चा करते हैं।",
                "संसार की अस्थिरता को समझकर परम सत्य की ओर मन को लगाना इस अध्याय की प्रमुख शिक्षा है।",
                "यह अध्याय व्यक्ति को बाहरी संसार की निरंतर बदलती परिस्थितियों से आगे एक स्थायी आध्यात्मिक आधार को समझने के लिए प्रेरित करता है।"
        ));

        gitaList.add(new Gita(
                "Chapter 16",
                "Daivasura Sampad Vibhaga Yoga",
                "इस अध्याय में दैवी और आसुरी प्रवृत्तियों का वर्णन किया गया है और बताया गया है कि गुण व्यक्ति के जीवन को किस प्रकार प्रभावित करते हैं।",
                "निर्भयता, सत्य, संयम, करुणा और विनम्रता जैसे गुणों का विकास महत्वपूर्ण बताया गया है।",
                "मनुष्य अपने व्यवहार और निर्णयों के माध्यम से अपने चरित्र का निर्माण करता है। इसलिए सकारात्मक गुणों को विकसित करना आध्यात्मिक और सामाजिक दोनों दृष्टियों से महत्वपूर्ण है।"
        ));

        gitaList.add(new Gita(
                "Chapter 17",
                "Shraddhatraya Vibhaga Yoga",
                "इस अध्याय में श्रद्धा के तीन प्रकार और उनके साथ जुड़े आहार, यज्ञ, तप तथा दान के स्वरूपों की चर्चा की गई है।",
                "व्यक्ति की श्रद्धा उसके स्वभाव और मानसिक प्रवृत्तियों से प्रभावित होती है। इसलिए श्रद्धा के साथ विवेक और शुद्ध आचरण भी आवश्यक हैं।",
                "अध्याय यह समझने में मदद करता है कि हमारी मान्यताएँ और आदतें हमारे व्यवहार को कैसे प्रभावित करती हैं। संतुलित और विवेकपूर्ण जीवन के लिए सही दिशा में श्रद्धा का विकास आवश्यक है।"
        ));

        gitaList.add(new Gita(
                "Chapter 18",
                "Moksha Sannyasa Yoga",
                "अंतिम अध्याय में कर्म, ज्ञान, भक्ति, त्याग, स्वधर्म और मुक्ति से संबंधित प्रमुख शिक्षाओं का व्यापक सार प्रस्तुत किया जाता है।",
                "अपने कर्तव्य को समझकर करना, कर्मफल की आसक्ति कम करना, ज्ञान विकसित करना और परम सत्य के प्रति समर्पण इस अध्याय के महत्वपूर्ण विषय हैं।",
                "अठारहवाँ अध्याय पूरे संवाद को समेटते हुए बताता है कि आध्यात्मिक जीवन में कर्म, ज्ञान और भक्ति एक-दूसरे से जुड़े मार्ग हो सकते हैं। आत्मचिंतन और विवेक के साथ अपने कर्तव्य का पालन जीवन को अधिक अर्थपूर्ण बना सकता है।"
        ));

        loadChapterVerseCounts();
        adapter = new GitaAdapter(this, gitaList);
        recyclerView.setAdapter(adapter);
    }

    /**
     * Reads the checked-in chapter catalog so chapter metadata stays aligned
     * with the 700-verse asset used by GitaVerseReaderActivity.
     */
    private void loadChapterVerseCounts() {
        try (InputStream input = getAssets().open("gita/gita_catalog.json");
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(input, StandardCharsets.UTF_8))) {
            StringBuilder jsonText = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonText.append(line);
            }

            JSONObject catalog = new JSONObject(jsonText.toString());
            JSONArray chapters = catalog.optJSONArray("chapters");
            if (chapters == null || chapters.length() != 18) {
                return;
            }

            for (int i = 0; i < chapters.length(); i++) {
                JSONObject chapterData = chapters.optJSONObject(i);
                if (chapterData == null) continue;

                int chapterNumber = chapterData.optInt("chapter", -1);
                int verseCount = chapterData.optInt("verse_count", 0);
                if (chapterNumber >= 1 && chapterNumber <= gitaList.size()
                        && verseCount > 0) {
                    gitaList.get(chapterNumber - 1).setVerseCount(verseCount);
                }
            }
        } catch (Exception exception) {
            android.util.Log.e("GitaActivity",
                    "Unable to load Gita chapter catalog; using chapter list fallback",
                    exception);
        }
    }

}
