package com.sanskritisathi.app;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class GitaAdapter extends RecyclerView.Adapter<GitaAdapter.GitaViewHolder> {
 private final Context context; private final ArrayList<Gita> gitaList;
 public GitaAdapter(Context context,ArrayList<Gita> gitaList){this.context=context;this.gitaList=gitaList;}
 @NonNull @Override public GitaViewHolder onCreateViewHolder(@NonNull ViewGroup parent,int type){
  return new GitaViewHolder(LayoutInflater.from(context).inflate(R.layout.item_gita,parent,false));
 }
 @Override public void onBindViewHolder(@NonNull GitaViewHolder h,int position){
  Gita g=gitaList.get(position);h.chapter.setText(g.getChapter());h.title.setText(g.getTitle());
  h.introduction.setText("परिचय\n"+g.getIntroduction());h.teachings.setText("मुख्य शिक्षाएँ\n"+g.getTeachings());
  h.explanation.setText("सरल व्याख्या\n"+g.getExplanation());
  h.itemView.setOnClickListener(v->{String n=g.getChapter().replaceAll("[^0-9]","");
   if(n.isEmpty())return;Intent i=new Intent(context,GitaReaderActivity.class);
   i.putExtra(GitaReaderActivity.EXTRA_CHAPTER_NUMBER,Integer.parseInt(n));context.startActivity(i);
  });
 }
 @Override public int getItemCount(){return gitaList.size();}
 static class GitaViewHolder extends RecyclerView.ViewHolder{
  final TextView chapter,title,introduction,teachings,explanation;
  GitaViewHolder(@NonNull View v){super(v);chapter=v.findViewById(R.id.gitaChapter);title=v.findViewById(R.id.gitaTitle);
   introduction=v.findViewById(R.id.gitaIntroduction);teachings=v.findViewById(R.id.gitaTeachings);explanation=v.findViewById(R.id.gitaExplanation);}
 }
}