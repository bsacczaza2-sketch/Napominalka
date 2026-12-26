package ru.motivatsiya.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    public static final String PREFS = "motivation_data";
    public static final String KEY_LAST = "last_quote";
    public static final String KEY_FAVORITES = "favorites";
    public static final String KEY_ENABLED = "reminders_enabled";
    public static final String KEY_HOUR = "reminder_hour";
    public static final String KEY_MINUTE = "reminder_minute";

    private SharedPreferences prefs;
    private TextView quoteText, dateText, reminderStatus;
    private Button favoriteButton;
    private String currentQuote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        buildScreen();
        showRandomQuote();
        updateReminderStatus();
    }

    private void buildScreen() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(22), dp(24), dp(22), dp(22));
        page.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(17, 24, 39), Color.rgb(9, 12, 22)}));

        TextView logo = new TextView(this);
        logo.setText("✦  МОТИВАЦИЯ");
        logo.setTextColor(Color.rgb(255, 178, 76));
        logo.setTextSize(15);
        logo.setLetterSpacing(0.12f);
        logo.setTypeface(Typeface.DEFAULT_BOLD);
        logo.setGravity(Gravity.CENTER);
        page.addView(logo, new LinearLayout.LayoutParams(-1, dp(42)));

        TextView heading = new TextView(this);
        heading.setText("ТВОЙ ДЕНЬ.\nТВОЙ ВЫБОР.");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(29);
        heading.setLineSpacing(dp(3), 1f);
        heading.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.setMargins(0, dp(20), 0, dp(18));
        page.addView(heading, hp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(22), dp(24), dp(22), dp(24));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.rgb(29, 38, 56));
        cardBg.setCornerRadius(dp(24));
        cardBg.setStroke(dp(1), Color.rgb(57, 69, 91));
        card.setBackground(cardBg);

        TextView mark = new TextView(this);
        mark.setText("“");
        mark.setTextColor(Color.rgb(255, 178, 76));
        mark.setTextSize(56);
        mark.setGravity(Gravity.CENTER);
        card.addView(mark, new LinearLayout.LayoutParams(-1, dp(52)));

        quoteText = new TextView(this);
        quoteText.setTextColor(Color.WHITE);
        quoteText.setTextSize(22);
        quoteText.setLineSpacing(dp(7), 1.05f);
        quoteText.setGravity(Gravity.CENTER);
        quoteText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        card.addView(quoteText, new LinearLayout.LayoutParams(-1, -2));

        dateText = new TextView(this);
        dateText.setTextColor(Color.rgb(155, 168, 190));
        dateText.setTextSize(12);
        dateText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dpms = new LinearLayout.LayoutParams(-1, dp(36));
        dpms.topMargin = dp(15);
        card.addView(dateText, dpms);

        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, 0, 1f);
        cp.setMargins(0, dp(4), 0, dp(16));
        page.addView(card, cp);

        Button next = button("НОВАЯ МОТИВАЦИЯ", true);
        next.setOnClickListener(v -> showRandomQuote());
        page.addView(next, buttonParams());

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        favoriteButton = button("♡  В избранное", false);
        favoriteButton.setOnClickListener(v -> toggleFavorite());
        Button favorites = button("Избранное", false);
        favorites.setOnClickListener(v -> showFavorites());
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, dp(52), 1);
        half.setMargins(0, dp(10), dp(5), 0);
        row.addView(favoriteButton, half);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0, dp(52), 1);
        half2.setMargins(dp(5), dp(10), 0, 0);
        row.addView(favorites, half2);
        page.addView(row);

        Button share = button("Поделиться фразой", false);
        share.setOnClickListener(v -> shareQuote());
        LinearLayout.LayoutParams sp = buttonParams();
        sp.topMargin = dp(8);
        page.addView(share, sp);

        TextView settingsTitle = new TextView(this);
        settingsTitle.setText("ЕЖЕДНЕВНОЕ НАПОМИНАНИЕ");
        settingsTitle.setTextColor(Color.rgb(255, 178, 76));
        settingsTitle.setTextSize(12);
        settingsTitle.setTypeface(Typeface.DEFAULT_BOLD);
        settingsTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams stp = new LinearLayout.LayoutParams(-1, dp(34));
        stp.topMargin = dp(12);
        page.addView(settingsTitle, stp);

        reminderStatus = new TextView(this);
        reminderStatus.setTextColor(Color.LTGRAY);
        reminderStatus.setTextSize(13);
        reminderStatus.setGravity(Gravity.CENTER);
        page.addView(reminderStatus, new LinearLayout.LayoutParams(-1, dp(28)));

        Button reminder = button("Настроить время и уведомления", false);
        reminder.setOnClickListener(v -> showReminderOptions());
        LinearLayout.LayoutParams rp = buttonParams();
        rp.topMargin = dp(4);
        page.addView(reminder, rp);

        setContentView(page);
    }

    private Button button(String text, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(primary ? Color.rgb(25, 28, 36) : Color.WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(15));
        bg.setColor(primary ? Color.rgb(255, 178, 76) : Color.rgb(39, 50, 70));
        b.setBackground(bg);
        return b;
    }

    private LinearLayout.LayoutParams buttonParams() {
        return new LinearLayout.LayoutParams(-1, dp(52));
    }

    private void showRandomQuote() {
        currentQuote = QuoteBank.randomDifferent(prefs.getString(KEY_LAST, ""));
        prefs.edit().putString(KEY_LAST, currentQuote).apply();
        quoteText.setText(currentQuote);
        dateText.setText(new SimpleDateFormat("d MMMM yyyy", new Locale("ru"))
                .format(new Date()).toUpperCase(new Locale("ru")));
        updateFavoriteButton();
    }

    private List<String> getFavorites() {
        List<String> list = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(prefs.getString(KEY_FAVORITES, "[]"));
            for (int i = 0; i < a.length(); i++) list.add(a.getString(i));
        } catch (Exception ignored) {}
        return list;
    }

    private void saveFavorites(List<String> list) {
        JSONArray a = new JSONArray();
        for (String s : list) a.put(s);
        prefs.edit().putString(KEY_FAVORITES, a.toString()).apply();
    }

    private void toggleFavorite() {
        List<String> list = getFavorites();
        if (list.contains(currentQuote)) {
            list.remove(currentQuote);
            Toast.makeText(this, "Удалено из избранного", Toast.LENGTH_SHORT).show();
        } else {
            list.add(currentQuote);
            Toast.makeText(this, "Сохранено в избранное", Toast.LENGTH_SHORT).show();
        }
        saveFavorites(list);
        updateFavoriteButton();
    }

    private void updateFavoriteButton() {
        if (favoriteButton != null && currentQuote != null)
            favoriteButton.setText(getFavorites().contains(currentQuote)
                    ? "♥  В избранном" : "♡  В избранное");
    }

    private void showFavorites() {
        List<String> list = getFavorites();
        if (list.isEmpty()) {
            new AlertDialog.Builder(this).setTitle("Избранное")
                    .setMessage("Пока здесь пусто. Сохрани понравившуюся фразу.")
                    .setPositiveButton("Хорошо", null).show();
            return;
        }
        String[] items = list.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Твои избранные фразы")
                .setItems(items, (d, which) -> {
                    currentQuote = items[which];
                    quoteText.setText(currentQuote);
                    updateFavoriteButton();
                }).setNegativeButton("Закрыть", null).show();
    }

    private void shareQuote() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, "Мотивация дня:\n\n«" + currentQuote + "»");
        startActivity(Intent.createChooser(send, "Поделиться фразой"));
    }

    private void showReminderOptions() {
        boolean enabled = prefs.getBoolean(KEY_ENABLED, false);
        int hour = prefs.getInt(KEY_HOUR, 8);
        int minute = prefs.getInt(KEY_MINUTE, 0);
        String[] options = enabled
                ? new String[]{"Изменить время", "Выключить напоминание"}
                : new String[]{"Включить и выбрать время"};
        new AlertDialog.Builder(this).setTitle("Ежедневная мотивация")
                .setItems(options, (dialog, which) -> {
                    if (enabled && which == 1) {
                        prefs.edit().putBoolean(KEY_ENABLED, false).apply();
                        AlarmScheduler.cancel(this);
                        updateReminderStatus();
                    } else {
                        new TimePickerDialog(this, (view, h, m) -> {
                            prefs.edit().putInt(KEY_HOUR, h).putInt(KEY_MINUTE, m)
                                    .putBoolean(KEY_ENABLED, true).apply();
                            requestNotificationPermissionThenSchedule();
                        }, hour, minute, true).show();
                    }
                }).setNegativeButton("Отмена", null).show();
    }

    private void requestNotificationPermissionThenSchedule() {
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 501);
            return;
        }
        enableExactAlarmAndSchedule();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 501) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                enableExactAlarmAndSchedule();
            } else {
                prefs.edit().putBoolean(KEY_ENABLED, false).apply();
                updateReminderStatus();
                Toast.makeText(this, "Без разрешения уведомления не появятся", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void enableExactAlarmAndSchedule() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            android.app.AlarmManager manager =
                    (android.app.AlarmManager) getSystemService(ALARM_SERVICE);
            if (manager != null && !manager.canScheduleExactAlarms()) {
                try {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "Разреши точные будильники в настройках Android", Toast.LENGTH_LONG).show();
                }
                return;
            }
        }
        AlarmScheduler.schedule(this);
        updateReminderStatus();
        Toast.makeText(this, "Напоминание настроено", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (prefs != null && prefs.getBoolean(KEY_ENABLED, false)) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                    ((android.app.AlarmManager) getSystemService(ALARM_SERVICE)).canScheduleExactAlarms()) {
                AlarmScheduler.schedule(this);
            }
            updateReminderStatus();
        }
    }

    private void updateReminderStatus() {
        if (reminderStatus == null) return;
        if (prefs.getBoolean(KEY_ENABLED, false)) {
            int h = prefs.getInt(KEY_HOUR, 8), m = prefs.getInt(KEY_MINUTE, 0);
            reminderStatus.setText(String.format(Locale.getDefault(),
                    "Включено · каждый день в %02d:%02d", h, m));
        } else {
            reminderStatus.setText("Выключено");
        }
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
