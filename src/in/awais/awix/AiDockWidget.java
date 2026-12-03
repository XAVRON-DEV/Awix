package in.awais.awix;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.widget.RemoteViews;

public class AiDockWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        refresh(context);
    }

    public static void refresh(Context context) {
        int bg = ThemeStore.widgetBg(context);
        int surface = ThemeStore.surface(context);
        int text = ThemeStore.text(context);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_ai_dock);
        ThemeStore.applyCard(context, views, R.id.aid_bg, R.id.aid_rim);

        int[] tiles = {R.id.aid_tile0, R.id.aid_tile1, R.id.aid_tile2, R.id.aid_tile3, R.id.aid_tile4};
        int[] icons = {R.id.aid_ico0, R.id.aid_ico1, R.id.aid_ico2, R.id.aid_ico3, R.id.aid_ico4};
        int[] btns = {R.id.aid_btn0, R.id.aid_btn1, R.id.aid_btn2, R.id.aid_btn3, R.id.aid_btn4};
        String[] keys = {"chatgpt", "gemini", "grok", "perplexity", "claude"};

        for (int i = 0; i < 5; i++) {
            ThemeStore.tint(views, tiles[i], surface);
            ThemeStore.tint(views, icons[i], text);
            views.setOnClickPendingIntent(btns[i], AiApps.pendingLaunch(context, 120 + i, keys[i]));
        }

        AppWidgetManager.getInstance(context).updateAppWidget(new ComponentName(context, AiDockWidget.class), views);
    }
}
