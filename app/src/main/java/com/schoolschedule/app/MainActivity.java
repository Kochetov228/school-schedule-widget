package com.schoolschedule.app;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String[] DAY_SHORT = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};
    private static final int REQ_NOTIFICATIONS = 501;

    private static final String[] JOKES = {
            "k0sada одобряет этот урок.",
            "Перемена — тоже часть учебного процесса.",
            "Будильник уже всё знает. Он всегда знает.",
            "Учителя тоже люди. Иногда.",
            "∞ — потому что уроки бесконечны.",
            "Ты нашёл пасхалку. k0sada +100 к карме.",
            "SCHOOL ENGINE работает на кофе и бесконечности."
    };

    private final List<Lesson> allLessons = new ArrayList<>();
    private final Random random = new Random();

    private int selectedDay = 1;
    private int appliedTheme;
    private int appliedAccent;
    private int footerTaps = 0;

    private LinearLayout daysRow;
    private RecyclerView lessonsList;
    private View emptyView;
    private TextView emptyText;
    private TextView emptyHint;
    private LessonAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppTheme.applyActivity(this);
        setContentView(R.layout.activity_main);

        appliedTheme = AppPrefs.getThemeIndex(this);
        appliedAccent = AppPrefs.getAccentIndex(this);
        selectedDay = LocalDate.now().getDayOfWeek().getValue();

        daysRow = findViewById(R.id.daysRow);
        lessonsList = findViewById(R.id.lessonsList);
        emptyView = findViewById(R.id.emptyView);
        emptyText = findViewById(R.id.emptyText);
        emptyHint = findViewById(R.id.emptyHint);

        applyColors();
        buildDayChips();

        adapter = new LessonAdapter(new LessonAdapter.OnLessonClick() {
            @Override
            public void onLessonClick(Lesson lesson) {
                showEditDialog(lesson);
            }
        });
        lessonsList.setLayoutManager(new LinearLayoutManager(this));
        lessonsList.setAdapter(adapter);

        FloatingActionButton addButton = findViewById(R.id.addButton);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog(null);
            }
        });

        findViewById(R.id.settingsButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });

        findViewById(R.id.gamesButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, GameActivity.class));
            }
        });

        findViewById(R.id.title).setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                showEasterEgg();
                return true;
            }
        });

        findViewById(R.id.footer).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                footerTaps++;
                if (footerTaps >= 5) {
                    footerTaps = 0;
                    unlockKosada();
                }
            }
        });

        if (AppPrefs.remindersEnabled(this)) {
            NotificationScheduler.requestNotificationPermission(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (AppPrefs.getThemeIndex(this) != appliedTheme
                || AppPrefs.getAccentIndex(this) != appliedAccent) {
            recreate();
            return;
        }
        loadLessons();
        refreshList();
        WidgetUpdater.updateAll(this);
        if (AppPrefs.remindersEnabled(this)) {
            NotificationScheduler.scheduleAll(this);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_NOTIFICATIONS) {
            if (grantResults.length > 0
                    && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                NotificationScheduler.scheduleAll(this);
            } else {
                Toast.makeText(this, "Уведомления выключены — включить можно в настройках",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void applyColors() {
        AppTheme.Preset theme = AppTheme.preset(this);
        int accent = AppTheme.accent(this);

        findViewById(R.id.root).setBackgroundColor(theme.background);
        tint(R.id.title, theme.textPrimary);
        tint(R.id.subtitle, theme.textSecondary);
        tint(R.id.gamesButton, theme.textSecondary);
        tint(R.id.settingsButton, theme.textSecondary);
        tint(R.id.footer, theme.textSecondary);
        tint(R.id.emptyText, theme.textPrimary);
        tint(R.id.emptyHint, theme.textSecondary);
        tint(R.id.emptyEmoji, theme.textSecondary);

        FloatingActionButton addButton = findViewById(R.id.addButton);
        addButton.setBackgroundTintList(ColorStateList.valueOf(accent));
        addButton.setImageTintList(ColorStateList.valueOf(AppTheme.contrastText(accent)));

        applySystemBars(theme);
    }

    private void buildDayChips() {
        daysRow.removeAllViews();
        for (int i = 0; i < 7; i++) {
            final int day = i + 1;
            TextView chip = new TextView(this);
            chip.setText(DAY_SHORT[i]);
            chip.setTextSize(14);
            chip.setTypeface(null, android.graphics.Typeface.BOLD);
            chip.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(50), dp(40));
            params.setMargins(dp(3), 0, dp(3), 0);
            chip.setLayoutParams(params);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedDay = day;
                    refreshChips();
                    refreshList();
                }
            });
            daysRow.addView(chip);
        }
        refreshChips();
    }

    private void refreshChips() {
        AppTheme.Preset theme = AppTheme.preset(this);
        int accent = AppTheme.accent(this);
        for (int i = 0; i < daysRow.getChildCount(); i++) {
            TextView chip = (TextView) daysRow.getChildAt(i);
            boolean selected = (i + 1) == selectedDay;
            chip.setBackground(AppTheme.rounded(this, selected ? accent : theme.surface, 13));
            chip.setTextColor(selected ? AppTheme.contrastText(accent) : theme.textSecondary);
            chip.setAlpha(selected ? 1f : 0.95f);
        }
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

        if (empty) {
            if (selectedDay == 6 || selectedDay == 7) {
                emptyText.setText("Выходной");
                emptyHint.setText("k0sada одобряет отдых ∞");
            } else {
                emptyText.setText("Уроков нет");
                emptyHint.setText("Нажми +, чтобы добавить");
            }
        }
    }

    private void showEditDialog(final Lesson existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_lesson, null);
        final EditText subjectInput = view.findViewById(R.id.subjectInput);
        final EditText roomInput = view.findViewById(R.id.roomInput);
        final Button startButton = view.findViewById(R.id.startButton);
        final Button endButton = view.findViewById(R.id.endButton);
        final TextView deleteButton = view.findViewById(R.id.deleteButton);

        AppTheme.Preset theme = AppTheme.preset(this);
        int accent = AppTheme.accent(this);

        subjectInput.setTextColor(theme.textPrimary);
        subjectInput.setHintTextColor(theme.textSecondary);
        roomInput.setTextColor(theme.textPrimary);
        roomInput.setHintTextColor(theme.textSecondary);
        startButton.setTextColor(accent);
        endButton.setTextColor(accent);
        deleteButton.setTextColor(android.graphics.Color.parseColor("#EF5350"));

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
                NotificationScheduler.scheduleAll(MainActivity.this);
                dialog.dismiss();
            }
        });

        dialog.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            @Override
            public void onShow(android.content.DialogInterface d) {
                Window window = dialog.getWindow();
                if (window != null) {
                    window.setBackgroundDrawable(AppTheme.rounded(MainActivity.this, theme.surface, 24));
                }
                TextView title = dialog.findViewById(androidx.appcompat.R.id.alertTitle);
                if (title != null) {
                    title.setTextColor(theme.textPrimary);
                }
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(accent);
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(theme.textSecondary);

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
                            allLessons.add(new Lesson(selectedDay, startMinutes[0],
                                    endMinutes[0], subject, room));
                        }

                        ScheduleStore.save(MainActivity.this, allLessons);
                        loadLessons();
                        refreshList();
                        WidgetUpdater.updateAll(MainActivity.this);
                        NotificationScheduler.scheduleAll(MainActivity.this);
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
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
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

    private void showEasterEgg() {
        String joke = JOKES[random.nextInt(JOKES.length)];
        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Пасхалка ∞")
                .setMessage(joke)
                .setPositiveButton("Ок", null)
                .create();
        dialog.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            @Override
            public void onShow(android.content.DialogInterface d) {
                AppTheme.Preset theme = AppTheme.preset(MainActivity.this);
                Window window = dialog.getWindow();
                if (window != null) {
                    window.setBackgroundDrawable(AppTheme.rounded(MainActivity.this, theme.surface, 24));
                }
                TextView title = dialog.findViewById(androidx.appcompat.R.id.alertTitle);
                if (title != null) {
                    title.setTextColor(theme.textPrimary);
                }
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setTextColor(AppTheme.accent(MainActivity.this));
            }
        });
        dialog.show();
    }

    private void unlockKosada() {
        if (!AppPrefs.kosadaUnlocked(this)) {
            AppPrefs.setKosadaUnlocked(this, true);
            Toast.makeText(this, "k0sada mode unlocked ∞ Загляни в темы",
                    Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, JOKES[random.nextInt(JOKES.length)],
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void applySystemBars(AppTheme.Preset theme) {
        getWindow().setStatusBarColor(theme.background);
        getWindow().setNavigationBarColor(theme.background);

        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                controller.setSystemBarsAppearance(theme.dark ? 0 : mask, mask);
            }
        } else {
            View decor = getWindow().getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (theme.dark) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            } else {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    private void tint(int viewId, int color) {
        ((TextView) findViewById(viewId)).setTextColor(color);
    }

    private int dp(int value) {
        return Math.round(AppTheme.dp(this, value));
    }
}
