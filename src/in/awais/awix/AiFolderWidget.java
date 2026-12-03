package in.awais.awix;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.widget.RemoteViews;

public class AiFolderWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        refresh(context);
    }

    public static void refresh(Context context) {
        int bg = ThemeStore.widgetBg(context);
        int surface = ThemeStore.surface(context);
        int text = ThemeStore.text(context);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_ai_folder);
        ThemeStore.applyCard(context, views, R.id.aif_bg, R.id.aif_rim);

        int[] tiles = {R.id.aif_tile0, R.id.aif_tile1, R.id.aif_tile2, R.id.aif_tile3};
        int[] icons = {R.id.aif_ico0, R.id.aif_ico1, R.id.aif_ico2, R.id.aif_ico3};
        int[] btns = {R.id.aif_btn0, R.id.aif_btn1, R.id.aif_btn2, R.id.aif_btn3};
        String[] keys = {"gemini", "chatgpt", "grok", "claude"};

        for (int i = 0; i < 4; i++) {
            ThemeStore.tint(views, tiles[i], surface);
            ThemeStore.tint(views, icons[i], text);
            views.setOnClickPendingIntent(btns[i], AiApps.pendingLaunch(context, 110 + i, keys[i]));
        }

        AppWidgetManager.getInstance(context).updateAppWidget(new ComponentName(context, AiFolderWidget.class), views);
    }
}
