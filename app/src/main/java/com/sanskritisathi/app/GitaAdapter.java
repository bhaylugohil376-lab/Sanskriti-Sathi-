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
    private final Context context;
    private final ArrayList<Gita> chapters;
    private int language = 0;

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
        String chapterLabel = language == 2 ? "Chapter " + chapter.getChapterNumber()
                : language == 3 ? "અધ્યાય " + chapter.getChapterNumber()
                : language == 0 ? "अध्याय " + chapter.getChapterNumber()
                : "अध्याय " + chapter.getChapterNumber();
        String verseUnit = language == 2 ? "verses" : language == 3 ? "શ્લોક" : "श्लोक";
        holder.chapterArtwork.setImageResource(chapterArtwork(chapter.getChapterNumber()));
        holder.chapterArtwork.setContentDescription(chapterLabel + " artwork");
        holder.chapter.setText(chapterLabel + "  •  " + chapter.getVerseCount() + " " + verseUnit);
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

    private static int chapterArtwork(int chapterNumber) {
        switch (chapterNumber) {
            case 1: return R.drawable.gita_chapter_01;
            case 2: return R.drawable.gita_chapter_02;
            case 3: return R.drawable.gita_chapter_03;
            case 4: return R.drawable.gita_chapter_04;
            case 5: return R.drawable.gita_chapter_05;
            case 6: return R.drawable.gita_chapter_06;
            case 7: return R.drawable.gita_chapter_07;
            case 8: return R.drawable.gita_chapter_08;
            case 9: return R.drawable.gita_chapter_09;
            case 10: return R.drawable.gita_chapter_10;
            case 11: return R.drawable.gita_chapter_11;
            case 12: return R.drawable.gita_chapter_12;
            case 13: return R.drawable.gita_chapter_13;
            case 14: return R.drawable.gita_chapter_14;
            case 15: return R.drawable.gita_chapter_15;
            case 16: return R.drawable.gita_chapter_16;
            case 17: return R.drawable.gita_chapter_17;
            case 18: return R.drawable.gita_chapter_18;
            default: return R.drawable.gita;
        }
    }

    @Override public int getItemCount() { return chapters == null ? 0 : chapters.size(); }

    static class GitaViewHolder extends RecyclerView.ViewHolder {
        final android.widget.ImageView chapterArtwork;
        final TextView chapter, title, introduction, teachings, explanation;
        GitaViewHolder(@NonNull View itemView) {
            super(itemView);
            chapterArtwork = itemView.findViewById(R.id.gitaChapterArtwork);
            chapter = itemView.findViewById(R.id.gitaChapter);
            title = itemView.findViewById(R.id.gitaTitle);
            introduction = itemView.findViewById(R.id.gitaIntroduction);
            teachings = itemView.findViewById(R.id.gitaTeachings);
            explanation = itemView.findViewById(R.id.gitaExplanation);
        }
    }
}
