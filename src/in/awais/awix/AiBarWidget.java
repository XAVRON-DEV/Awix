package in.awais.awix;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.widget.RemoteViews;

public class AiBarWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        refresh(context);
    }

    public static void refresh(Context context) {
        int bg = ThemeStore.widgetBg(context);
        int surface = ThemeStore.surface(context);
        int accent = ThemeStore.accent(context);
        int text = ThemeStore.text(context);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_ai_bar);
        ThemeStore.applyCard(context, views, R.id.aib_bg, R.id.aib_rim);
        ThemeStore.tint(views, R.id.aib_pill_bg, accent);
        views.setTextColor(R.id.aib_pill_txt, ThemeStore.contrastOn(accent));

        int[] tiles = {R.id.aib_tile1, R.id.aib_tile2, R.id.aib_tile3};
        int[] icons = {R.id.aib_ico1, R.id.aib_ico2, R.id.aib_ico3};
        for (int i = 0; i < tiles.length; i++) {
            ThemeStore.tint(views, tiles[i], surface);
            ThemeStore.tint(views, icons[i], text);
        }

        views.setOnClickPendingIntent(R.id.aib_btn0, AiApps.pendingLaunch(context, 100, "chatgpt"));
        views.setOnClickPendingIntent(R.id.aib_btn1, AiApps.pendingLaunch(context, 101, "gemini"));
        views.setOnClickPendingIntent(R.id.aib_btn2, AiApps.pendingLaunch(context, 102, "grok"));
        views.setOnClickPendingIntent(R.id.aib_btn3, AiApps.pendingLaunch(context, 103, "deepseek"));

        AppWidgetManager.getInstance(context).updateAppWidget(new ComponentName(context, AiBarWidget.class), views);
    }
}
