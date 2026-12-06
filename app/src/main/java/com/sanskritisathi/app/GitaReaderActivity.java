package com.sanskritisathi.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GitaReaderActivity extends AppCompatActivity {
    public static final String EXTRA_CHAPTER_NUMBER="gita_chapter_number";
    private final ExecutorService executor=Executors.newSingleThreadExecutor();
    private RecyclerView recycler;
    private TextView heading;
    private ProgressBar progress;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_gita_reader);
        recycler=findViewById(R.id.gitaReaderRecycler);
        heading=findViewById(R.id.gitaReaderHeading);
        progress=findViewById(R.id.gitaReaderProgress);
        recycler.setLayoutManager(new LinearLayoutManager(this));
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
                ArrayList<JSONObject> selected=new ArrayList<>();
                for(int i=0;i<verses.length();i++){
                    JSONObject verse=verses.getJSONObject(i);
                    if(verse.optInt("chapter")==number)selected.add(verse);
                }
                final String chapterTitle=title;
                runOnUiThread(() -> {
                    if(isFinishing()||isDestroyed())return;
                    heading.setText("अध्याय "+number+"\n"+chapterTitle);
                    progress.setVisibility(View.GONE);
                    if(selected.isEmpty()){
                        Toast.makeText(this,"इस अध्याय की सामग्री उपलब्ध नहीं है।",Toast.LENGTH_LONG).show();
                        return;
                    }
                    recycler.setAdapter(new GitaVerseAdapter(selected,number));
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

    private String readAsset(String path)throws Exception{
        StringBuilder b=new StringBuilder();
        try(InputStream in=getAssets().open(path);
            BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){
            String line;while((line=r.readLine())!=null)b.append(line);
        }
        return b.toString();
    }

    @Override protected void onDestroy(){executor.shutdownNow();super.onDestroy();}
}