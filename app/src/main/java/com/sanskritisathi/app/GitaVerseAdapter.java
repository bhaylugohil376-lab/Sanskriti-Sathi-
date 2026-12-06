package com.sanskritisathi.app;

import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONObject;
import java.util.ArrayList;

public class GitaVerseAdapter extends RecyclerView.Adapter<GitaVerseAdapter.Holder> {
    private final ArrayList<JSONObject> verses;
    private final int chapter;

    public GitaVerseAdapter(ArrayList<JSONObject> verses,int chapter){
        this.verses=verses;this.chapter=chapter;
    }

    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent,int type){
        TextView text=new TextView(parent.getContext());
        text.setTextColor(Color.rgb(59,33,23));
        text.setTextSize(16);
        text.setLineSpacing(8,1.0f);
        text.setTextIsSelectable(true);
        text.setPadding(dp(parent,16),dp(parent,14),dp(parent,16),dp(parent,14));
        text.setBackgroundColor(Color.WHITE);
        RecyclerView.LayoutParams lp=new RecyclerView.LayoutParams(-1,-2);
        lp.setMargins(dp(parent,12),dp(parent,7),dp(parent,12),dp(parent,7));
        text.setLayoutParams(lp);
        return new Holder(text);
    }

    @Override public void onBindViewHolder(@NonNull Holder holder,int position){
        JSONObject v=verses.get(position);
        StringBuilder b=new StringBuilder();
        append(b,"श्लोक "+chapter+"."+v.optInt("verse"),"");
        append(b,"मूल संस्कृत",v.optString("sa"));
        append(b,"लिप्यंतरण",v.optString("transliteration"));
        append(b,"हिंदी अनुवाद",value(v,"hi","हिंदी अनुवाद अभी उपलब्ध नहीं है।"));
        append(b,"English translation",value(v,"en","English translation is not available yet."));
        append(b,"ગુજરાતી અનુવાદ",value(v,"gu","ગુજરાતી અનુવાદ હજી ઉપલબ્ધ નથી."));
        append(b,"हिंदी व्याख्या",value(v,"meaning_hi","हिंदी व्याख्या अभी उपलब्ध नहीं है।"));
        append(b,"English explanation",value(v,"meaning_en","English explanation is not available yet."));
        append(b,"ગુજરાતી સમજૂતી",value(v,"meaning_gu","ગુજરાતી સમજૂતી હજી ઉપલબ્ધ નથી."));
        SpannableString styled=new SpannableString(b.toString());
        String[] labels={"श्लोक "+chapter+"."+v.optInt("verse"),"मूल संस्कृत","लिप्यंतरण","हिंदी अनुवाद","English translation","ગુજરાતી અનુવાદ","हिंदी व्याख्या","English explanation","ગુજરાતી સમજૂતી"};
        for(String label:labels){
            int start=b.indexOf(label);
            if(start>=0)styled.setSpan(new StyleSpan(Typeface.BOLD),start,start+label.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        holder.text.setText(styled);
    }

    private void append(StringBuilder b,String title,String value){
        if(b.length()>0)b.append("\n\n");
        b.append(title);
        if(!value.isEmpty())b.append("\n").append(value);
    }
    private String value(JSONObject o,String key,String fallback){
        String s=o.optString(key,"").trim();return s.isEmpty()?fallback:s;
    }
    private int dp(ViewGroup parent,int n){return Math.round(n*parent.getResources().getDisplayMetrics().density);}
    @Override public int getItemCount(){return verses.size();}
    static class Holder extends RecyclerView.ViewHolder{
        final TextView text;Holder(@NonNull TextView v){super(v);text=v;}
    }
}