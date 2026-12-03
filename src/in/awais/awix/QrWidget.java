package in.awais.awix;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.widget.RemoteViews;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

public class QrWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        refresh(context);
    }

    public static void refresh(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("qr", 0);
        String id = prefs.getString("id", "");
        String name = prefs.getString("name", "Awix");
        String amount = prefs.getString("amount", "");
        String draft = prefs.getString("draft", null);
        boolean configured = !id.isEmpty();

        int bg = ThemeStore.widgetBg(context);
        int surface = ThemeStore.surface(context);
        int accent = ThemeStore.accent(context);
        int text = ThemeStore.text(context);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_qr);
        ThemeStore.applyCard(context, views, R.id.bg_img, R.id.bg_rim);
        views.setTextColor(R.id.name, accent);
        views.setTextColor(R.id.amount, text);
        views.setTextViewText(R.id.name, name + "  ⚙");

        PendingIntent editPi = PendingIntent.getActivity(
                context,
                0,
                new Intent(context, EditActivity.class).addFlags(0x10008000),
                0x0c000000
        );

        if (configured) {
            views.setViewVisibility(R.id.qr_placeholder, 8);
            ThemeStore.tint(views, R.id.qr_paper, 0xFFFFFFFF);
            if (draft == null) {
                views.setImageViewBitmap(R.id.qr, bitmap(Upi.link(id, name, amount)));
                views.setViewVisibility(R.id.qr, 0);
                views.setViewVisibility(R.id.qr_paper, 0);
                views.setTextViewText(R.id.amount, amount.isEmpty() ? "Enter Amount" : "₹" + amount);
            } else {
                views.setViewVisibility(R.id.qr, 4);
                views.setViewVisibility(R.id.qr_paper, 4);
                views.setTextViewText(R.id.amount, "₹" + draft);
            }
        } else {
            views.setViewVisibility(R.id.qr, 8);
            ThemeStore.tint(views, R.id.qr_paper, surface);
            views.setViewVisibility(R.id.qr_paper, 0);
            views.setViewVisibility(R.id.qr_placeholder, 0);
            views.setTextColor(R.id.qr_placeholder, accent);
            views.setTextViewText(R.id.amount, "Tap to configure");
            views.setOnClickPendingIntent(R.id.root, editPi);
            views.setOnClickPendingIntent(R.id.qr_placeholder, editPi);
            views.setOnClickPendingIntent(R.id.amount, editPi);
        }

        views.setOnClickPendingIntent(R.id.name, editPi);

        int[] textIds = {
                R.id.k0, R.id.k1, R.id.k2, R.id.k3, R.id.k4,
                R.id.k5, R.id.k6, R.id.k7, R.id.k8, R.id.k9,
                R.id.k00, R.id.kdot, R.id.kback, R.id.kclear, R.id.kok
        };
        int[] bgIds = {
                R.id.bg_k0, R.id.bg_k1, R.id.bg_k2, R.id.bg_k3, R.id.bg_k4,
                R.id.bg_k5, R.id.bg_k6, R.id.bg_k7, R.id.bg_k8, R.id.bg_k9,
                R.id.bg_k00, R.id.bg_kdot, R.id.bg_kback, R.id.bg_kclear, R.id.bg_kok
        };
        String[] keys = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "00", ".", "B", "C", "OK"};
        int onAccent = ThemeStore.contrastOn(accent);

        for (int i = 0; i < textIds.length; i++) {
            boolean isOk = i == textIds.length - 1;
            ThemeStore.tint(views, bgIds[i], isOk ? accent : surface);
            views.setTextColor(textIds[i], isOk ? onAccent : text);

            PendingIntent pi = configured
                    ? PendingIntent.getBroadcast(
                            context,
                            i + 1,
                            new Intent(context, KeyReceiver.class).putExtra("key", keys[i]),
                            0x0c000000)
                    : editPi;
            views.setOnClickPendingIntent(textIds[i], pi);
        }

        AppWidgetManager.getInstance(context).updateAppWidget(new ComponentName(context, QrWidget.class), views);
    }

    static Bitmap bitmap(String content) {
        try {
            BitMatrix matrix = Upi.matrix(content, 400);
            int w = matrix.getWidth();
            int h = matrix.getHeight();
            int[] pixels = new int[w * h];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    pixels[y * w + x] = matrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF;
                }
            }
            return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.RGB_565);
        } catch (WriterException e) {
            throw new IllegalStateException(e);
        }
    }
}
