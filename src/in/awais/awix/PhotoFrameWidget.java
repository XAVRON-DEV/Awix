package in.awais.awix;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.widget.RemoteViews;
import java.io.File;

public class PhotoFrameWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        refresh(context);
    }

    public static File photoFile(Context c) {
        return new File(c.getFilesDir(), "widget_photo.jpg");
    }

    public static Bitmap buildFramedBitmap(Context c, Bitmap src, boolean circle, boolean accentFrame, int sizePx) {
        int size = Math.max(120, sizePx);
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);

        int sw = src.getWidth();
        int sh = src.getHeight();
        int crop = Math.min(sw, sh);
        int sx = (sw - crop) / 2;
        int sy = (sh - crop) / 2;
        Bitmap sq = Bitmap.createBitmap(src, sx, sy, crop, crop);
        Bitmap scaled = Bitmap.createScaledBitmap(sq, size, size, true);
        if (sq != src && sq != scaled) {
            sq.recycle();
        }

        float stroke = Math.max(4f, size * 0.032f);
        float half = stroke / 2f;
        float corner = size * 0.16f;

        Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        imgPaint.setShader(new BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));

        RectF rect = new RectF(half, half, size - half, size - half);
        if (circle) {
            float r = (size - stroke) / 2f;
            canvas.drawCircle(size / 2f, size / 2f, r, imgPaint);
        } else {
            canvas.drawRoundRect(rect, corner, corner, imgPaint);
        }

        Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(stroke);
        rimPaint.setColor(accentFrame ? ThemeStore.accent(c) : ThemeStore.surface(c));
        if (circle) {
            float r = (size - stroke) / 2f;
            canvas.drawCircle(size / 2f, size / 2f, r, rimPaint);
        } else {
            canvas.drawRoundRect(rect, corner, corner, rimPaint);
        }
        return out;
    }

    public static void refresh(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("qr", 0);
        boolean circle = prefs.getBoolean("photo_circle", false);
        boolean accentFrame = prefs.getBoolean("photo_accent_frame", true);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_photo);
        ThemeStore.applyCard(context, views, R.id.pho_bg, R.id.pho_rim);

        File f = photoFile(context);
        if (f.exists()) {
            Bitmap raw = BitmapFactory.decodeFile(f.getAbsolutePath());
            if (raw != null) {
                Bitmap framed = buildFramedBitmap(context, raw, circle, accentFrame, 420);
                views.setImageViewBitmap(R.id.pho_img, framed);
                views.setViewVisibility(R.id.pho_img, 0);
                views.setViewVisibility(R.id.pho_placeholder, 8);
            } else {
                showEmpty(context, views);
            }
        } else {
            showEmpty(context, views);
        }

        PendingIntent pi = PendingIntent.getActivity(
                context,
                80,
                new Intent(context, PhotoConfigActivity.class).addFlags(0x10008000),
                0x0c000000
        );
        views.setOnClickPendingIntent(R.id.pho_root, pi);
        AppWidgetManager.getInstance(context).updateAppWidget(new ComponentName(context, PhotoFrameWidget.class), views);
    }

    private static void showEmpty(Context c, RemoteViews views) {
        views.setViewVisibility(R.id.pho_img, 8);
        views.setViewVisibility(R.id.pho_placeholder, 0);
        views.setTextColor(R.id.pho_placeholder, ThemeStore.accent(c));
    }
}
