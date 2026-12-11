package com.sanskritisathi.app;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;

public class GitaAdapter extends RecyclerView.Adapter<GitaAdapter.GitaViewHolder> {
    private final Context context;
    private final ArrayList<Gita> allChapters;
    private final ArrayList<Gita> visibleChapters;
    private int language = 0;
    private String currentQuery = "";

    public GitaAdapter(Context context, ArrayList<Gita> chapters) {
        this.context = context;
        this.allChapters = new ArrayList<>(chapters);
        this.visibleChapters = new ArrayList<>(chapters);
    }

    public void setLanguage(int selectedLanguage) {
        language = Math.max(0, Math.min(3, selectedLanguage));
        applyFilter();
    }

    public void filter(CharSequence query) {
        currentQuery = query == null ? "" : query.toString().trim();
        applyFilter();
    }

    private void applyFilter() {
        visibleChapters.clear();
        if (TextUtils.isEmpty(currentQuery)) {
            visibleChapters.addAll(allChapters);
        } else {
            String needle = currentQuery.toLowerCase(Locale.ROOT);
            for (Gita chapter : allChapters) {
                String chapterLabel = language == 2
                        ? "chapter " + chapter.getChapterNumber()
                        : language == 3 ? "અધ્યાય " + chapter.getChapterNumber()
                        : "अध्याय " + chapter.getChapterNumber();
                String searchable = chapterLabel + " "
                        + chapter.getDisplayName(language) + " "
                        + chapter.getSummary(language);
                if (searchable.toLowerCase(Locale.ROOT).contains(needle)) {
                    visibleChapters.add(chapter);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull @Override
    public GitaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new GitaViewHolder(LayoutInflater.from(context)
                .inflate(R.layout.item_gita, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull GitaViewHolder holder, int position) {
        Gita chapter = visibleChapters.get(position);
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

    @Override public int getItemCount() { return visibleChapters.size(); }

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