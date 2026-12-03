package in.awais.awix;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class CompactQrWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        refresh(context);
    }

    public static void refresh(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("qr", 0);
        String id = prefs.getString("id", "");
        String name = prefs.getString("name", "Awix");
        boolean configured = !id.isEmpty();

        int bg = ThemeStore.widgetBg(context);
        int surface = ThemeStore.surface(context);
        int accent = ThemeStore.accent(context);
        int text = ThemeStore.text(context);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_compact_qr);
        ThemeStore.applyCard(context, views, R.id.cqr_bg, R.id.cqr_rim);

        if (configured) {
            views.setTextColor(R.id.cqr_title, text);
            views.setTextViewText(R.id.cqr_title, name);
            ThemeStore.tint(views, R.id.cqr_paper, 0xFFFFFFFF);
            views.setViewVisibility(R.id.cqr_placeholder, 8);
            views.setViewVisibility(R.id.cqr_img, 0);
            views.setImageViewBitmap(R.id.cqr_img, QrWidget.bitmap(Upi.link(id, name, "")));
        } else {
            views.setTextColor(R.id.cqr_title, accent);
            views.setTextViewText(R.id.cqr_title, "Awix");
            ThemeStore.tint(views, R.id.cqr_paper, surface);
            views.setViewVisibility(R.id.cqr_img, 8);
            views.setViewVisibility(R.id.cqr_placeholder, 0);
            views.setTextColor(R.id.cqr_placeholder, text);
        }

        PendingIntent pi = PendingIntent.getActivity(
                context,
                50,
                new Intent(context, EditActivity.class).addFlags(0x10008000),
                0x0c000000
        );
        views.setOnClickPendingIntent(R.id.cqr_root, pi);
        AppWidgetManager.getInstance(context).updateAppWidget(new ComponentName(context, CompactQrWidget.class), views);
    }
}
