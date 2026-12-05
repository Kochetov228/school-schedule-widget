package com.schoolschedule.app;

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

        holder.number.setText(String.valueOf(position + 1));
        holder.start.setText(lesson.startText());
        holder.end.setText(lesson.endText());
        holder.subject.setText(lesson.subject);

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
