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
        String verseSuffix = language == 2 ? " verses" : language == 3 ? " શ્લોક"
                : language == 0 ? " श्लोक" : " श्लोक";
        holder.chapter.setText(chapterLabel + "  •  " + chapter.getVerseCount() + verseSuffix);
        holder.title.setText(chapter.getDisplayName(language));
        String summary = chapter.getSummary(language);
        holder.introduction.setText(summary);
        holder.introduction.setVisibility(summary.trim().isEmpty() ? View.GONE : View.VISIBLE);
        holder.teachings.setVisibility(View.GONE);
        holder.explanation.setVisibility(View.GONE);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, GitaDetailActivity.class);
            intent.putExtra(GitaDetailActivity.EXTRA_CHAPTER_NUMBER, chapter.getChapterNumber());
            intent.putExtra(GitaDetailActivity.EXTRA_CHAPTER, chapterLabel);
            intent.putExtra(GitaDetailActivity.EXTRA_TITLE, chapter.getDisplayName(language));
            intent.putExtra(GitaDetailActivity.EXTRA_INTRODUCTION, summary);
            intent.putExtra(GitaDetailActivity.EXTRA_LANGUAGE, language);
            context.startActivity(intent);
        });
    }

    @Override public int getItemCount() { return chapters == null ? 0 : chapters.size(); }

    static class GitaViewHolder extends RecyclerView.ViewHolder {
        final TextView chapter, title, introduction, teachings, explanation;
        GitaViewHolder(@NonNull View itemView) {
            super(itemView);
            chapter = itemView.findViewById(R.id.gitaChapter);
            title = itemView.findViewById(R.id.gitaTitle);
            introduction = itemView.findViewById(R.id.gitaIntroduction);
            teachings = itemView.findViewById(R.id.gitaTeachings);
            explanation = itemView.findViewById(R.id.gitaExplanation);
        }
    }
}
