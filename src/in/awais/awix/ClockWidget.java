package in.awais.awix;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public class ClockWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        refresh(context);
    }

    public static void refresh(Context context) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_clock);
        ThemeStore.tint(views, R.id.clk_bg, ThemeStore.widgetBg(context));
        views.setTextColor(R.id.clk_time, ThemeStore.text(context));
        views.setTextColor(R.id.clk_date, ThemeStore.accent(context));

        PendingIntent pi = PendingIntent.getActivity(
                context,
                60,
                new Intent(context, MainActivity.class).addFlags(0x10008000),
                0x0c000000
        );
        views.setOnClickPendingIntent(R.id.clk_root, pi);
        AppWidgetManager.getInstance(context).updateAppWidget(new ComponentName(context, ClockWidget.class), views);
    }
}
