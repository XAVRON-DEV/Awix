package in.awais.awix;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashSet;

public class HabitWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        refresh(context);
    }

    static HashSet<String> loadDates(SharedPreferences prefs) {
        String raw = prefs.getString("habit_dates", "");
        HashSet<String> set = new HashSet<>();
        if (!raw.isEmpty()) {
            set.addAll(Arrays.asList(raw.split(",")));
        }
        return set;
    }

    static String keyFor(Calendar cal) {
        return cal.get(Calendar.YEAR) + "-" + cal.get(Calendar.DAY_OF_YEAR);
    }

    static void toggleToday(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("qr", 0);
        HashSet<String> set = loadDates(prefs);
        String today = keyFor(Calendar.getInstance());
        if (set.contains(today)) {
            set.remove(today);
        } else {
            set.add(today);
        }
        StringBuilder sb = new StringBuilder();
        for (String s : set) {
            if (!s.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append(",");
                }
                sb.append(s);
            }
        }
        prefs.edit().putString("habit_dates", sb.toString()).apply();
        refresh(context);
    }

    static int streakCount(HashSet<String> set) {
        Calendar c = Calendar.getInstance();
        int count = 0;
        if (!set.contains(keyFor(c))) {
            c.add(Calendar.DAY_OF_YEAR, -1);
        }
        while (set.contains(keyFor(c))) {
            count++;
            c.add(Calendar.DAY_OF_YEAR, -1);
        }
        return count;
    }

    public static void refresh(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("qr", 0);
        HashSet<String> set = loadDates(prefs);

        int bg = ThemeStore.widgetBg(context);
        int surface = ThemeStore.surface(context);
        int accent = ThemeStore.accent(context);
        int text = ThemeStore.text(context);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_habit);
        ThemeStore.applyCard(context, views, R.id.hab_bg, R.id.hab_rim);
        views.setTextColor(R.id.hab_title, text);
        views.setTextColor(R.id.hab_streak, accent);

        int streak = streakCount(set);
        views.setTextViewText(R.id.hab_streak, streak + (streak == 1 ? " DAY" : " DAYS"));

        Calendar week = Calendar.getInstance();
        int todayDow = week.get(Calendar.DAY_OF_WEEK) - 1;
        week.add(Calendar.DAY_OF_YEAR, -todayDow);

        int[] dotIds = {R.id.hab_dot0, R.id.hab_dot1, R.id.hab_dot2, R.id.hab_dot3, R.id.hab_dot4, R.id.hab_dot5, R.id.hab_dot6};
        int[] lblIds = {R.id.hab_lbl0, R.id.hab_lbl1, R.id.hab_lbl2, R.id.hab_lbl3, R.id.hab_lbl4, R.id.hab_lbl5, R.id.hab_lbl6};
        for (int i = 0; i < 7; i++) {
            boolean done = set.contains(keyFor(week));
            views.setImageViewResource(dotIds[i], done ? R.drawable.shape_circle : R.drawable.shape_ring);
            ThemeStore.tint(views, dotIds[i], done ? accent : surface);
            views.setTextColor(lblIds[i], i == todayDow ? text : 0xFF8E8E93);
            week.add(Calendar.DAY_OF_YEAR, 1);
        }

        boolean todayDone = set.contains(keyFor(Calendar.getInstance()));
        ThemeStore.tint(views, R.id.hab_btn_bg, todayDone ? accent : surface);
        views.setTextColor(R.id.hab_btn_txt, todayDone ? ThemeStore.contrastOn(accent) : text);

        PendingIntent togglePi = PendingIntent.getBroadcast(
                context,
                70,
                new Intent(context, KeyReceiver.class).putExtra("habit_toggle", true),
                0x0c000000
        );
        views.setOnClickPendingIntent(R.id.hab_btn, togglePi);
        AppWidgetManager.getInstance(context).updateAppWidget(new ComponentName(context, HabitWidget.class), views);
    }
}
