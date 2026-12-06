package com.sanskritisathi.app;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GitaReaderActivity extends AppCompatActivity {
    public static final String EXTRA_CHAPTER_NUMBER="gita_chapter_number";
    private final ExecutorService executor=Executors.newSingleThreadExecutor();
    private LinearLayout content;
    private TextView heading;
    private ProgressBar progress;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_gita_reader);
        content=findViewById(R.id.gitaReaderContent);
        heading=findViewById(R.id.gitaReaderHeading);
        progress=findViewById(R.id.gitaReaderProgress);
        int chapter=getIntent().getIntExtra(EXTRA_CHAPTER_NUMBER,1);
        if(chapter<1||chapter>18){finish();return;}
        heading.setText("अध्याय "+chapter+" • भगवद्गीता");
        loadChapter(chapter);
    }

    private void loadChapter(int number) {
        executor.execute(() -> {
            try {
                JSONArray verses=new JSONArray(readAsset("gita/gita_verses.json"));
                JSONObject catalog=new JSONObject(readAsset("gita/gita_catalog.json"));
                String title="";
                JSONArray chapters=catalog.getJSONArray("chapters");
                for(int i=0;i<chapters.length();i++){
                    JSONObject ch=chapters.getJSONObject(i);
                    if(ch.optInt("chapter")==number){title=ch.optString("name_sa");break;}
                }
                final String chapterTitle=title;
                runOnUiThread(() -> {
                    if(isFinishing()||isDestroyed())return;
                    heading.setText("अध्याय "+number+"\n"+chapterTitle);
                    progress.setVisibility(View.GONE);
                });
                int count=0;
                for(int i=0;i<verses.length();i++){
                    JSONObject verse=verses.getJSONObject(i);
                    if(verse.optInt("chapter")!=number)continue;
                    View card=createCard(verse,number);
                    runOnUiThread(() -> {
                        if(!isFinishing()&&!isDestroyed())content.addView(card);
                    });
                    count++;
                }
                if(count==0)runOnUiThread(() -> {
                    if(!isFinishing()&&!isDestroyed())content.addView(text("इस अध्याय की सामग्री उपलब्ध नहीं है।",16,true));
                });
            } catch(Exception e) {
                runOnUiThread(() -> {
                    if(isFinishing()||isDestroyed())return;
                    progress.setVisibility(View.GONE);
                    Toast.makeText(this,"गीता डेटा पढ़ने में त्रुटि हुई।",Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        });
    }

    private View createCard(JSONObject v,int chapter) {
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16),dp(14),dp(16),dp(14));
        card.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(dp(12),dp(8),dp(12),dp(8));
        card.setLayoutParams(lp);
        section(card,"श्लोक "+chapter+"."+v.optInt("verse"),18,true);
        section(card,"मूल संस्कृत",14,true);
        section(card,v.optString("sa"),20,false);
        section(card,"लिप्यंतरण",14,true);
        section(card,v.optString("transliteration"),14,false);
        section(card,"हिंदी अनुवाद",14,true);
        section(card,value(v,"hi","हिंदी अनुवाद अभी उपलब्ध नहीं है।"),16,false);
        section(card,"English translation",14,true);
        section(card,value(v,"en","English translation is not available yet."),16,false);
        section(card,"ગુજરાતી અનુવાદ",14,true);
        section(card,value(v,"gu","ગુજરાતી અનુવાદ હજી ઉપલબ્ધ નથી."),16,false);
        section(card,"हिंदी व्याख्या",14,true);
        section(card,value(v,"meaning_hi","हिंदी व्याख्या अभी उपलब्ध नहीं है।"),15,false);
        section(card,"English explanation",14,true);
        section(card,value(v,"meaning_en","English explanation is not available yet."),15,false);
        section(card,"ગુજરાતી સમજૂતી",14,true);
        section(card,value(v,"meaning_gu","ગુજરાતી સમજૂતી હજી ઉપલબ્ધ નથી."),15,false);
        return card;
    }
    private String value(JSONObject o,String k,String fallback){String s=o.optString(k,"").trim();return s.isEmpty()?fallback:s;}
    private void section(LinearLayout p,String s,int size,boolean bold){
        TextView t=text(s,size,bold);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(6);p.addView(t,lp);
    }
    private TextView text(String s,int size,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.rgb(59,33,23));t.setLineSpacing(dp(4),1.05f);t.setTextIsSelectable(true);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private String readAsset(String path)throws Exception{
        StringBuilder b=new StringBuilder();try(InputStream in=getAssets().open(path);BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){String line;while((line=r.readLine())!=null)b.append(line);}return b.toString();
    }
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override protected void onDestroy(){executor.shutdownNow();super.onDestroy();}
}