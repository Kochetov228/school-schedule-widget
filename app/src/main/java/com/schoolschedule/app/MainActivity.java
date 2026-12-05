package com.schoolschedule.app;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String[] DAY_NAMES = {
            "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"
    };

    private final List<Lesson> allLessons = new ArrayList<>();
    private int selectedDay = 1;

    private Spinner daySpinner;
    private RecyclerView lessonsList;
    private TextView emptyView;
    private LessonAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        daySpinner = findViewById(R.id.daySpinner);
        lessonsList = findViewById(R.id.lessonsList);
        emptyView = findViewById(R.id.emptyView);
        FloatingActionButton addButton = findViewById(R.id.addButton);

        ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                DAY_NAMES
        );
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        daySpinner.setAdapter(dayAdapter);

        selectedDay = java.time.LocalDate.now().getDayOfWeek().getValue();
        daySpinner.setSelection(selectedDay - 1);

        daySpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                selectedDay = position + 1;
                refreshList();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        adapter = new LessonAdapter(new LessonAdapter.OnLessonClick() {
            @Override
            public void onLessonClick(Lesson lesson) {
                showEditDialog(lesson);
            }
        });
        lessonsList.setLayoutManager(new LinearLayoutManager(this));
        lessonsList.setAdapter(adapter);

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog(null);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLessons();
        refreshList();
        WidgetUpdater.updateAll(this);
    }

    private void loadLessons() {
        allLessons.clear();
        allLessons.addAll(ScheduleStore.load(this));
    }

    private void refreshList() {
        List<Lesson> dayLessons = ScheduleStore.forDay(allLessons, selectedDay);
        adapter.setItems(dayLessons);
        boolean empty = dayLessons.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        lessonsList.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void showEditDialog(final Lesson existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_lesson, null);
        final EditText subjectInput = view.findViewById(R.id.subjectInput);
        final EditText roomInput = view.findViewById(R.id.roomInput);
        final Button startButton = view.findViewById(R.id.startButton);
        final Button endButton = view.findViewById(R.id.endButton);
        final TextView deleteButton = view.findViewById(R.id.deleteButton);

        final int[] startMinutes = {8 * 60};
        final int[] endMinutes = {8 * 60 + 45};

        if (existing != null) {
            subjectInput.setText(existing.subject);
            roomInput.setText(existing.room);
            startMinutes[0] = existing.startMinutes;
            endMinutes[0] = existing.endMinutes;
            deleteButton.setVisibility(View.VISIBLE);
        } else {
            List<Lesson> dayLessons = ScheduleStore.forDay(allLessons, selectedDay);
            if (!dayLessons.isEmpty()) {
                Lesson last = dayLessons.get(dayLessons.size() - 1);
                startMinutes[0] = last.endMinutes + 5;
                if (startMinutes[0] >= 24 * 60) {
                    startMinutes[0] = 8 * 60;
                }
                endMinutes[0] = startMinutes[0] + 45;
            }
            deleteButton.setVisibility(View.GONE);
        }

        updateTimeButtons(startButton, endButton, startMinutes[0], endMinutes[0]);

        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTimePicker(startMinutes[0], new TimePicked() {
                    @Override
                    public void onPicked(int minutes) {
                        startMinutes[0] = minutes;
                        if (endMinutes[0] <= minutes) {
                            endMinutes[0] = Math.min(24 * 60 - 1, minutes + 45);
                        }
                        updateTimeButtons(startButton, endButton, startMinutes[0], endMinutes[0]);
                    }
                });
            }
        });

        endButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTimePicker(endMinutes[0], new TimePicked() {
                    @Override
                    public void onPicked(int minutes) {
                        endMinutes[0] = minutes;
                        updateTimeButtons(startButton, endButton, startMinutes[0], endMinutes[0]);
                    }
                });
            }
        });

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Новый урок" : "Изменить урок")
                .setView(view)
                .setPositiveButton("Сохранить", null)
                .setNegativeButton("Отмена", null)
                .create();

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                allLessons.remove(existing);
                ScheduleStore.save(MainActivity.this, allLessons);
                loadLessons();
                refreshList();
                WidgetUpdater.updateAll(MainActivity.this);
                dialog.dismiss();
            }
        });

        dialog.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            @Override
            public void onShow(android.content.DialogInterface d) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String subject = subjectInput.getText().toString().trim();
                        String room = roomInput.getText().toString().trim();

                        if (subject.isEmpty()) {
                            subjectInput.setError("Введи предмет");
                            return;
                        }
                        if (endMinutes[0] <= startMinutes[0]) {
                            Toast.makeText(MainActivity.this,
                                    "Конец урока должен быть позже начала",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (existing != null) {
                            existing.subject = subject;
                            existing.room = room;
                            existing.startMinutes = startMinutes[0];
                            existing.endMinutes = endMinutes[0];
                        } else {
                            allLessons.add(new Lesson(selectedDay, startMinutes[0], endMinutes[0], subject, room));
                        }

                        ScheduleStore.save(MainActivity.this, allLessons);
                        loadLessons();
                        refreshList();
                        WidgetUpdater.updateAll(MainActivity.this);
                        dialog.dismiss();
                    }
                });
            }
        });

        dialog.show();
    }

    private interface TimePicked {
        void onPicked(int minutes);
    }

    private void openTimePicker(int currentMinutes, final TimePicked callback) {
        int hour = currentMinutes / 60;
        int minute = currentMinutes % 60;
        TimePickerDialog picker = new TimePickerDialog(
                this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(android.widget.TimePicker view, int hourOfDay, int minute) {
                        callback.onPicked(hourOfDay * 60 + minute);
                    }
                },
                hour,
                minute,
                true
        );
        picker.show();
    }

    private void updateTimeButtons(Button start, Button end, int startMinutes, int endMinutes) {
        start.setText(Lesson.formatMinutes(startMinutes));
        end.setText(Lesson.formatMinutes(endMinutes));
    }
}
