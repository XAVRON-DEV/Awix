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
        String name = prefs.getString("name", "Awais");
        boolean configured = !id.isEmpty();

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_compact_qr);
        ThemeStore.tint(views, R.id.cqr_bg, ThemeStore.widgetBg(context));
        views.setTextColor(R.id.cqr_title, ThemeStore.text(context));
        views.setTextViewText(R.id.cqr_title, configured ? name : "Tap to setup");
        views.setImageViewBitmap(R.id.cqr_img, QrWidget.bitmap(Upi.link(configured ? id : "name@bank", name, "")));

        PendingIntent pi = PendingIntent.getActivity(
                context,
                50,
                new Intent(context, configured ? MainActivity.class : EditActivity.class).addFlags(0x10008000),
                0x0c000000
        );
        views.setOnClickPendingIntent(R.id.cqr_root, pi);
        AppWidgetManager.getInstance(context).updateAppWidget(new ComponentName(context, CompactQrWidget.class), views);
    }
}
