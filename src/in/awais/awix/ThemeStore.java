package in.awais.awix;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.widget.RemoteViews;

public final class ThemeStore {
    public static final class ThemeDef {
        public final String id;
        public final String name;
        public final String cat; // Dark, Pastel, Vibrant
        public final int accent;
        public final int bg;
        public final int surface;
        public final int text;

        public ThemeDef(String id, String name, String cat, int accent, int bg, int surface, int text) {
            this.id = id;
            this.name = name;
            this.cat = cat;
            this.accent = accent;
            this.bg = bg;
            this.surface = surface;
            this.text = text;
        }
    }

    public static final ThemeDef[] THEMES = {
            new ThemeDef("default", "Default", "Dark", 0xFFFBBF24, 0xFF0D0D10, 0xFF26262B, 0xFFFFFFFF),
            new ThemeDef("pure_black", "Pure Black", "Dark", 0xFFFFFFFF, 0xFF000000, 0xFF1C1C1F, 0xFFFFFFFF),
            new ThemeDef("midnight_blue", "Midnight Blue", "Dark", 0xFF38BDF8, 0xFF09111E, 0xFF162338, 0xFFF8FAFC),
            new ThemeDef("emerald_mint", "Emerald Mint", "Dark", 0xFF34D399, 0xFF081410, 0xFF142921, 0xFFECFDF5),
            new ThemeDef("crimson", "Crimson Pulse", "Vibrant", 0xFFFB7185, 0xFF14090D, 0xFF2B151D, 0xFFFFF1F2),
            new ThemeDef("violet", "Cyber Violet", "Vibrant", 0xFFA78BFA, 0xFF100B1C, 0xFF221938, 0xFFF5F3FF),
            new ThemeDef("sunset", "Sunset Amber", "Vibrant", 0xFFFB923C, 0xFF140D08, 0xFF2B1C12, 0xFFFFF7ED),
            new ThemeDef("pastel_lavender", "Pastel Lavender", "Pastel", 0xFFC4B5FD, 0xFF161522, 0xFF2A283E, 0xFFFFFFFF),
            new ThemeDef("pastel_sage", "Pastel Sage", "Pastel", 0xFFA7F3D0, 0xFF111A17, 0xFF21302B, 0xFFFFFFFF),
            new ThemeDef("neon_lime", "Neon Lime", "Vibrant", 0xFFA3E635, 0xFF0B1107, 0xFF1D2915, 0xFFF7FEE7)
    };

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("qr", 0);
    }

    public static String activeId(Context c) {
        return prefs(c).getString("theme_id", "default");
    }

    public static int accent(Context c) {
        return prefs(c).getInt("theme_accent", THEMES[0].accent);
    }

    public static int widgetBg(Context c) {
        return prefs(c).getInt("theme_bg", THEMES[0].bg);
    }

    public static int surface(Context c) {
        return prefs(c).getInt("theme_surface", THEMES[0].surface);
    }

    public static int text(Context c) {
        return prefs(c).getInt("theme_text", THEMES[0].text);
    }

    public static int opacityPct(Context c) {
        return prefs(c).getInt("theme_opacity", 82);
    }

    public static int opacityAlpha(Context c) {
        return Math.max(35, Math.min(255, Math.round(opacityPct(c) * 2.55f)));
    }

    public static int radiusDp(Context c) {
        return prefs(c).getInt("theme_radius", 26);
    }

    public static boolean glassRim(Context c) {
        return prefs(c).getBoolean("theme_rim", true);
    }

    public static int contrastOn(int color) {
        double lum = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0;
        return lum > 0.58 ? 0xFF000000 : 0xFFFFFFFF;
    }

    public static void applyTheme(Context c, ThemeDef t) {
        prefs(c).edit()
                .putString("theme_id", t.id)
                .putInt("theme_accent", t.accent)
                .putInt("theme_bg", t.bg)
                .putInt("theme_surface", t.surface)
                .putInt("theme_text", t.text)
                .apply();
        refreshAllWidgets(c);
    }

    public static void applyCustom(Context c, int accent, int bg, int surface, int text, int opacityPct, int radiusDp, boolean glassRim) {
        prefs(c).edit()
                .putString("theme_id", "custom")
                .putInt("theme_accent", accent)
                .putInt("theme_bg", bg)
                .putInt("theme_surface", surface)
                .putInt("theme_text", text)
                .putInt("theme_opacity", Math.max(15, Math.min(100, opacityPct)))
                .putInt("theme_radius", radiusDp)
                .putBoolean("theme_rim", glassRim)
                .apply();
        refreshAllWidgets(c);
    }

    public static void resetAll(Context c) {
        ThemeDef t = THEMES[0];
        prefs(c).edit()
                .putString("theme_id", t.id)
                .putInt("theme_accent", t.accent)
                .putInt("theme_bg", t.bg)
                .putInt("theme_surface", t.surface)
                .putInt("theme_text", t.text)
                .putInt("theme_opacity", 82)
                .putInt("theme_radius", 26)
                .putBoolean("theme_rim", true)
                .apply();
        refreshAllWidgets(c);
    }

    public static void refreshAllWidgets(Context c) {
        QrWidget.refresh(c);
        CompactQrWidget.refresh(c);
        ClockWidget.refresh(c);
        HabitWidget.refresh(c);
        AiBarWidget.refresh(c);
        AiFolderWidget.refresh(c);
        AiDockWidget.refresh(c);
        PhotoFrameWidget.refresh(c);
    }

    public static void applyCard(Context c, RemoteViews views, int bgId, int rimId) {
        int rad = radiusDp(c);
        int bgRes = R.drawable.shape_round_26;
        int rimRes = R.drawable.rim_round_26;
        if (rad <= 10) {
            bgRes = R.drawable.shape_round_8;
            rimRes = R.drawable.rim_round_8;
        } else if (rad <= 18) {
            bgRes = R.drawable.shape_round_16;
            rimRes = R.drawable.rim_round_16;
        } else if (rad >= 30) {
            bgRes = R.drawable.shape_round_34;
            rimRes = R.drawable.rim_round_34;
        }

        views.setImageViewResource(bgId, bgRes);
        tint(views, bgId, widgetBg(c));
        views.setInt(bgId, "setImageAlpha", opacityAlpha(c));

        if (glassRim(c)) {
            views.setViewVisibility(rimId, 0);
            views.setImageViewResource(rimId, rimRes);
            tint(views, rimId, 0xFFFFFFFF);
            views.setInt(rimId, "setImageAlpha", 72);
        } else {
            views.setViewVisibility(rimId, 8);
        }
    }

    public static void tint(RemoteViews views, int viewId, int color) {
        views.setInt(viewId, "setColorFilter", color);
    }
}
