package in.awais.awix;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class WidgetCatalog {
    public static final class WidgetDef {
        public final String id;
        public final String title;
        public final String sizeLabel;
        public final String category; // Ai, Pay, Tools
        public final boolean wide;
        public final Class<?> provider;

        public WidgetDef(String id, String title, String sizeLabel, String category, boolean wide, Class<?> provider) {
            this.id = id;
            this.title = title;
            this.sizeLabel = sizeLabel;
            this.category = category;
            this.wide = wide;
            this.provider = provider;
        }
    }

    public static final WidgetDef[] WIDGETS = {
            new WidgetDef("habit", "Habit Streak", "3×1  FREE", "Tools", true, HabitWidget.class),
            new WidgetDef("cqr", "Personal QR Code", "2×2  FREE", "Pay", false, CompactQrWidget.class),
            new WidgetDef("clock", "Clock Hybrid", "2×2  FREE", "Tools", false, ClockWidget.class),
            new WidgetDef("aibar", "AI Bar", "4×1  FREE", "Ai", true, AiBarWidget.class),
            new WidgetDef("photo", "Photo Frame", "2×2  FREE", "Tools", false, PhotoFrameWidget.class),
            new WidgetDef("aifolder", "AI Folder 2×2", "2×2  FREE", "Ai", false, AiFolderWidget.class),
            new WidgetDef("qrfull", "UPI Pay Keypad", "2×3  FREE", "Pay", true, QrWidget.class),
            new WidgetDef("aidock", "AI Dock 5", "4×1  FREE", "Ai", true, AiDockWidget.class)
    };

    public static View buildPreview(Context c, String widgetId, boolean large) {
        return buildPreview(c, widgetId, large,
                ThemeStore.widgetBg(c),
                ThemeStore.surface(c),
                ThemeStore.accent(c),
                ThemeStore.text(c),
                ThemeStore.opacityPct(c),
                ThemeStore.radiusDp(c),
                ThemeStore.glassRim(c));
    }

    public static View buildPreview(Context c, String widgetId, boolean large,
                                    int bg, int surface, int accent, int text,
                                    int opacityPct, int radiusDp, boolean glassRim) {
        float d = c.getResources().getDisplayMetrics().density;
        SharedPreferences prefs = c.getSharedPreferences("qr", 0);
        String upiId = prefs.getString("id", "");
        String name = prefs.getString("name", "Awix");
        boolean configured = !upiId.isEmpty();
        int onAccent = ThemeStore.contrastOn(accent);

        int alpha = Math.max(35, Math.min(255, Math.round(opacityPct * 2.55f)));
        int previewRadius = Math.round(Math.max(6, Math.round(radiusDp * 0.65f)) * d);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(GlassUi.withAlpha(bg, alpha));
        cardBg.setCornerRadius(previewRadius);
        if (glassRim) {
            cardBg.setStroke(Math.max(1, Math.round(d)), 0x45FFFFFF);
        }

        LinearLayout frame = new LinearLayout(c);
        frame.setOrientation(LinearLayout.VERTICAL);
        frame.setGravity(Gravity.CENTER);
        frame.setBackground(cardBg);
        int pad = Math.round((large ? 14 : 10) * d);
        frame.setPadding(pad, pad, pad, pad);

        if (widgetId.equals("photo")) {
            File f = PhotoFrameWidget.photoFile(c);
            if (f.exists()) {
                Bitmap raw = BitmapFactory.decodeFile(f.getAbsolutePath());
                if (raw != null) {
                    boolean circle = prefs.getBoolean("photo_circle", false);
                    boolean accFrame = prefs.getBoolean("photo_accent_frame", true);
                    int sz = Math.round((large ? 150 : 106) * d);
                    ImageView iv = new ImageView(c);
                    iv.setImageBitmap(PhotoFrameWidget.buildFramedBitmap(c, raw, circle, accFrame, sz));
                    iv.setLayoutParams(new LinearLayout.LayoutParams(sz, sz));
                    frame.addView(iv);
                    return frame;
                }
            }
            TextView ph = new TextView(c);
            ph.setText("Tap to add\nphoto");
            ph.setTextColor(accent);
            ph.setTextSize(large ? 14 : 11);
            ph.setTypeface(null, Typeface.BOLD);
            ph.setGravity(Gravity.CENTER);
            frame.addView(ph);
            return frame;
        }

        if (widgetId.equals("habit")) {
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout left = new LinearLayout(c);
            left.setOrientation(LinearLayout.VERTICAL);
            left.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

            LinearLayout top = new LinearLayout(c);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER);
            TextView t1 = new TextView(c);
            t1.setText("DAILY HABIT  ");
            t1.setTextColor(text);
            t1.setTextSize(large ? 11 : 9);
            t1.setTypeface(null, Typeface.BOLD);
            TextView t2 = new TextView(c);
            t2.setText("3 DAYS");
            t2.setTextColor(accent);
            t2.setTextSize(large ? 11 : 9);
            t2.setTypeface(null, Typeface.BOLD);
            top.addView(t1);
            top.addView(t2);
            left.addView(top);

            LinearLayout days = new LinearLayout(c);
            days.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, -2);
            dlp.topMargin = Math.round(6 * d);
            days.setLayoutParams(dlp);
            String[] dLbls = {"S", "M", "T", "W", "T", "F", "S"};
            for (int i = 0; i < 7; i++) {
                LinearLayout col = new LinearLayout(c);
                col.setOrientation(LinearLayout.VERTICAL);
                col.setGravity(Gravity.CENTER);
                col.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
                TextView dl = new TextView(c);
                dl.setText(dLbls[i]);
                dl.setTextColor(0xFF8E8E93);
                dl.setTextSize(8);
                col.addView(dl);
                View dot = new View(c);
                int sz = Math.round((large ? 14 : 11) * d);
                LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(sz, sz);
                dotLp.topMargin = Math.round(3 * d);
                dot.setLayoutParams(dotLp);
                GradientDrawable gd = new GradientDrawable();
                gd.setCornerRadius(sz);
                if (i >= 4) {
                    gd.setColor(accent);
                } else {
                    gd.setColor(Color.TRANSPARENT);
                    gd.setStroke(Math.round(1.5f * d), surface);
                }
                dot.setBackground(gd);
                col.addView(dot);
                days.addView(col);
            }
            left.addView(days);
            row.addView(left);

            TextView chk = new TextView(c);
            chk.setText("✓");
            chk.setTextColor(onAccent);
            chk.setTextSize(large ? 20 : 16);
            chk.setTypeface(null, Typeface.BOLD);
            chk.setGravity(Gravity.CENTER);
            chk.setBackground(roundRect(accent, Math.round(12 * d)));
            int bsz = Math.round((large ? 44 : 38) * d);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(bsz, bsz);
            blp.leftMargin = Math.round(8 * d);
            chk.setLayoutParams(blp);
            row.addView(chk);

            frame.addView(row);
            return frame;
        }

        if (widgetId.equals("cqr")) {
            TextView lbl = new TextView(c);
            lbl.setText(configured ? name : "Awix");
            lbl.setTextColor(configured ? text : accent);
            lbl.setTextSize(large ? 12 : 9);
            lbl.setTypeface(null, Typeface.BOLD);
            lbl.setSingleLine(true);
            frame.addView(lbl);

            FrameLayout qrBox = new FrameLayout(c);
            qrBox.setBackground(roundRect(configured ? Color.WHITE : surface, Math.round(10 * d)));
            int qsz = Math.round((large ? 130 : 86) * d);
            LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(qsz, qsz);
            qlp.topMargin = Math.round(5 * d);
            qrBox.setLayoutParams(qlp);
            qrBox.setPadding(Math.round(4 * d), Math.round(4 * d), Math.round(4 * d), Math.round(4 * d));
            if (configured) {
                ImageView iv = new ImageView(c);
                iv.setImageBitmap(QrWidget.bitmap(Upi.link(upiId, name, "")));
                qrBox.addView(iv, new FrameLayout.LayoutParams(-1, -1));
            } else {
                TextView ph = new TextView(c);
                ph.setText("Tap to\nconfigure");
                ph.setTextColor(text);
                ph.setTextSize(large ? 12 : 10);
                ph.setTypeface(null, Typeface.BOLD);
                ph.setGravity(Gravity.CENTER);
                qrBox.addView(ph, new FrameLayout.LayoutParams(-1, -1));
            }
            frame.addView(qrBox);
            return frame;
        }

        if (widgetId.equals("clock")) {
            Date now = new Date();
            TextView tm = new TextView(c);
            tm.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(now));
            tm.setTextColor(text);
            tm.setTextSize(large ? 34 : 26);
            tm.setTypeface(null, Typeface.BOLD);
            frame.addView(tm);

            TextView dt = new TextView(c);
            dt.setText(new SimpleDateFormat("dd EEE", Locale.getDefault()).format(now).toUpperCase(Locale.getDefault()));
            dt.setTextColor(accent);
            dt.setTextSize(large ? 13 : 10);
            dt.setTypeface(null, Typeface.BOLD);
            frame.addView(dt);
            return frame;
        }

        if (widgetId.equals("qrfull")) {
            TextView lbl = new TextView(c);
            lbl.setText(name + "  ⚙");
            lbl.setTextColor(accent);
            lbl.setTextSize(large ? 13 : 10);
            lbl.setTypeface(null, Typeface.BOLD);
            frame.addView(lbl);

            FrameLayout qrBox = new FrameLayout(c);
            qrBox.setBackground(roundRect(configured ? Color.WHITE : surface, Math.round(10 * d)));
            int qsz = Math.round((large ? 116 : 86) * d);
            LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(qsz, qsz);
            qlp.topMargin = Math.round(5 * d);
            qlp.bottomMargin = Math.round(5 * d);
            qrBox.setLayoutParams(qlp);
            qrBox.setPadding(Math.round(4 * d), Math.round(4 * d), Math.round(4 * d), Math.round(4 * d));
            if (configured) {
                ImageView iv = new ImageView(c);
                iv.setImageBitmap(QrWidget.bitmap(Upi.link(upiId, name, "")));
                qrBox.addView(iv, new FrameLayout.LayoutParams(-1, -1));
            } else {
                TextView ph = new TextView(c);
                ph.setText("Tap to\nconfigure");
                ph.setTextColor(accent);
                ph.setTextSize(large ? 12 : 10);
                ph.setTypeface(null, Typeface.BOLD);
                ph.setGravity(Gravity.CENTER);
                qrBox.addView(ph, new FrameLayout.LayoutParams(-1, -1));
            }
            frame.addView(qrBox);

            TextView amt = new TextView(c);
            amt.setText(configured ? "Enter Amount" : "Tap to configure");
            amt.setTextColor(text);
            amt.setTextSize(large ? 13 : 11);
            amt.setTypeface(null, Typeface.BOLD);
            frame.addView(amt);

            String[][] rows = large
                    ? new String[][]{{"1", "2", "3", "⌫"}, {"4", "5", "6", "C"}, {"7", "8", "9", "."}, {"00", "0", "✓"}}
                    : new String[][]{{"1", "2", "3", "⌫"}, {"4", "5", "6", "C"}, {"00", "0", "✓"}};
            int kw = Math.round((large ? 174 : 186) * d);
            int kh = Math.round((large ? 22 : 18) * d);
            for (String[] r : rows) {
                LinearLayout kr = new LinearLayout(c);
                kr.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(kw, kh);
                klp.topMargin = Math.round(3 * d);
                kr.setLayoutParams(klp);
                for (String k : r) {
                    boolean ok = k.equals("✓");
                    TextView kt = new TextView(c);
                    kt.setText(k);
                    kt.setGravity(Gravity.CENTER);
                    kt.setTextSize(large ? 10 : 9);
                    kt.setTextColor(ok ? onAccent : text);
                    kt.setBackground(roundRect(ok ? accent : surface, Math.round(7 * d)));
                    LinearLayout.LayoutParams cell = new LinearLayout.LayoutParams(0, -1, ok ? 2f : 1f);
                    cell.setMargins(Math.round(1.5f * d), 0, Math.round(1.5f * d), 0);
                    kt.setLayoutParams(cell);
                    kr.addView(kt);
                }
                frame.addView(kr);
            }
            return frame;
        }

        if (widgetId.equals("aibar")) {
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);

            TextView gpt = new TextView(c);
            gpt.setText("ChatGPT");
            gpt.setTextColor(onAccent);
            gpt.setTextSize(large ? 14 : 12);
            gpt.setTypeface(null, Typeface.BOLD);
            gpt.setGravity(Gravity.CENTER);
            gpt.setBackground(roundRect(accent, Math.round(10 * d)));
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(0, Math.round((large ? 40 : 34) * d), 2.1f);
            glp.rightMargin = Math.round(6 * d);
            gpt.setLayoutParams(glp);
            row.addView(gpt);

            int[] icos = {R.drawable.ic_ai_gemini, R.drawable.ic_ai_grok, R.drawable.ic_ai_deepseek};
            int tsz = Math.round((large ? 40 : 34) * d);
            for (int ico : icos) {
                row.addView(aiTile(c, ico, tsz, surface, text, d, 3));
            }
            frame.addView(row);
            return frame;
        }

        if (widgetId.equals("aifolder")) {
            int[][] icos = {
                    {R.drawable.ic_ai_gemini, R.drawable.ic_ai_chatgpt},
                    {R.drawable.ic_ai_grok, R.drawable.ic_ai_claude}
            };
            int tsz = Math.round((large ? 56 : 40) * d);
            for (int[] rowIco : icos) {
                LinearLayout row = new LinearLayout(c);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER);
                for (int ico : rowIco) {
                    row.addView(aiTile(c, ico, tsz, surface, text, d, 4));
                }
                frame.addView(row);
            }
            return frame;
        }

        // aidock
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        int[] icos = {R.drawable.ic_ai_chatgpt, R.drawable.ic_ai_gemini, R.drawable.ic_ai_grok, R.drawable.ic_ai_perplexity, R.drawable.ic_ai_claude};
        int tsz = Math.round((large ? 44 : 36) * d);
        for (int ico : icos) {
            row.addView(aiTile(c, ico, tsz, surface, text, d, 3));
        }
        frame.addView(row);
        return frame;
    }

    private static FrameLayout aiTile(Context c, int iconRes, int sizePx, int surface, int text, float d, int marginDp) {
        FrameLayout tile = new FrameLayout(c);
        tile.setBackground(roundRect(surface, Math.round(10 * d)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(sizePx, sizePx);
        int m = Math.round(marginDp * d);
        lp.setMargins(m, m, m, m);
        tile.setLayoutParams(lp);
        ImageView iv = new ImageView(c);
        iv.setImageResource(iconRes);
        iv.setColorFilter(text, PorterDuff.Mode.SRC_IN);
        int isz = Math.round(sizePx * 0.52f);
        tile.addView(iv, new FrameLayout.LayoutParams(isz, isz, Gravity.CENTER));
        return tile;
    }

    private static GradientDrawable roundRect(int color, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusPx);
        return d;
    }
}
