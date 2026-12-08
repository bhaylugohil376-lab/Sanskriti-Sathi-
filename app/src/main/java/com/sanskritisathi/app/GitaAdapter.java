package com.sanskritisathi.app;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class GitaAdapter extends RecyclerView.Adapter<GitaAdapter.GitaViewHolder> {
    private final Context context;
    private final ArrayList<Gita> chapters;
    private int language = 0;
    private static final int[] CHAPTER_ART = {
            R.drawable.gita_chapter_01, R.drawable.gita_chapter_02,
            R.drawable.gita_chapter_03, R.drawable.gita_chapter_04,
            R.drawable.gita_chapter_05, R.drawable.gita_chapter_06,
            R.drawable.gita_chapter_07, R.drawable.gita_chapter_08,
            R.drawable.gita_chapter_09, R.drawable.gita_chapter_10,
            R.drawable.gita_chapter_11, R.drawable.gita_chapter_12,
            R.drawable.gita_chapter_13, R.drawable.gita_chapter_14,
            R.drawable.gita_chapter_15, R.drawable.gita_chapter_16,
            R.drawable.gita_chapter_17, R.drawable.gita_chapter_18
    };

    public GitaAdapter(Context context, ArrayList<Gita> chapters) {
        this.context = context;
        this.chapters = chapters;
    }

    public void setLanguage(int selectedLanguage) {
        language = Math.max(0, Math.min(3, selectedLanguage));
        notifyDataSetChanged();
    }

    @NonNull @Override
    public GitaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new GitaViewHolder(LayoutInflater.from(context).inflate(R.layout.item_gita, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull GitaViewHolder holder, int position) {
        Gita chapter = chapters.get(position);
        int artIndex = Math.max(0, Math.min(CHAPTER_ART.length - 1,
                chapter.getChapterNumber() - 1));
        holder.chapterImage.setImageResource(CHAPTER_ART[artIndex]);
        String chapterLabel = language == 2 ? "Chapter " + chapter.getChapterNumber()
                : language == 3 ? "અધ્યાય " + chapter.getChapterNumber()
                : "अध्याय " + chapter.getChapterNumber();
        holder.chapter.setText(chapterLabel + "  •  " + chapter.getVerseCount()
                + (language == 2 ? " verses" : language == 3 ? " શ્લોક" : " श्लोक"));
        holder.title.setText(chapter.getDisplayName(language));
        holder.introduction.setText(chapter.getSummary(language));
        holder.teachings.setVisibility(View.GONE);
        holder.explanation.setVisibility(View.GONE);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, GitaDetailActivity.class);
            intent.putExtra(GitaDetailActivity.EXTRA_CHAPTER_NUMBER, chapter.getChapterNumber());
            intent.putExtra(GitaDetailActivity.EXTRA_CHAPTER, chapterLabel);
            intent.putExtra(GitaDetailActivity.EXTRA_TITLE, chapter.getDisplayName(language));
            intent.putExtra(GitaDetailActivity.EXTRA_INTRODUCTION, chapter.getSummary(language));
            intent.putExtra(GitaDetailActivity.EXTRA_LANGUAGE, language);
            context.startActivity(intent);
        });
    }

    @Override public int getItemCount() { return chapters == null ? 0 : chapters.size(); }

    static class GitaViewHolder extends RecyclerView.ViewHolder {
        final ImageView chapterImage;
        final TextView chapter, title, introduction, teachings, explanation;
        GitaViewHolder(@NonNull View itemView) {
            super(itemView);
            chapterImage = itemView.findViewById(R.id.gitaChapterImage);
            chapter = itemView.findViewById(R.id.gitaChapter);
            title = itemView.findViewById(R.id.gitaTitle);
            introduction = itemView.findViewById(R.id.gitaIntroduction);
            teachings = itemView.findViewById(R.id.gitaTeachings);
            explanation = itemView.findViewById(R.id.gitaExplanation);
        }
    }
}