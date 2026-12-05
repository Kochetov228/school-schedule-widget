package com.schoolschedule.app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.ViewHolder> {

    public interface OnLessonClick {
        void onLessonClick(Lesson lesson);
    }

    private final List<Lesson> items = new ArrayList<>();
    private final OnLessonClick listener;

    public LessonAdapter(OnLessonClick listener) {
        this.listener = listener;
    }

    public void setItems(List<Lesson> lessons) {
        items.clear();
        items.addAll(lessons);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lesson, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Lesson lesson = items.get(position);
        Context context = holder.itemView.getContext();
        AppTheme.Preset theme = AppTheme.preset(context);
        int accent = AppTheme.accent(context);

        holder.itemView.setBackground(AppTheme.rounded(context, theme.surface, 16));
        holder.number.setText(String.valueOf(position + 1));
        holder.number.setTextColor(accent);
        holder.number.setBackground(AppTheme.rounded(
                context,
                AppTheme.blend(theme.surface, accent, 0.16f),
                1000
        ));

        holder.start.setText(lesson.startText());
        holder.end.setText(lesson.endText());
        holder.subject.setText(lesson.subject);

        holder.start.setTextColor(theme.textPrimary);
        holder.end.setTextColor(theme.textSecondary);
        holder.subject.setTextColor(theme.textPrimary);
        holder.room.setTextColor(theme.textSecondary);

        if (lesson.room == null || lesson.room.trim().isEmpty()) {
            holder.room.setVisibility(View.GONE);
        } else {
            holder.room.setVisibility(View.VISIBLE);
            holder.room.setText("каб. " + lesson.room);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onLessonClick(lesson);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView number;
        final TextView start;
        final TextView end;
        final TextView subject;
        final TextView room;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            number = itemView.findViewById(R.id.lessonNumber);
            start = itemView.findViewById(R.id.lessonStart);
            end = itemView.findViewById(R.id.lessonEnd);
            subject = itemView.findViewById(R.id.lessonSubject);
            room = itemView.findViewById(R.id.lessonRoom);
        }
    }
}
