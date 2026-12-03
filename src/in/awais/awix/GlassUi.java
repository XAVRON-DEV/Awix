package in.awais.awix;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

public final class GlassUi {
    public static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static GradientDrawable glassCard(Context c, int radiusDp) {
        return glassCard(c, radiusDp, 0x38FFFFFF);
    }

    public static GradientDrawable glassCard(Context c, int radiusDp, int strokeColor) {
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0x9E262730, 0x7814141A}
        );
        gd.setCornerRadius(dp(c, radiusDp));
        gd.setStroke(dp(c, 1), strokeColor);
        return gd;
    }

    public static GradientDrawable glassDock(Context c, int radiusDp) {
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xB8252630, 0x9E141419}
        );
        gd.setCornerRadius(dp(c, radiusDp));
        gd.setStroke(dp(c, 1), 0x48FFFFFF);
        return gd;
    }

    public static GradientDrawable glassChip(Context c, int radiusDp) {
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x8A32333D, 0x6E202128}
        );
        gd.setCornerRadius(dp(c, radiusDp));
        gd.setStroke(dp(c, 1), 0x30FFFFFF);
        return gd;
    }

    public static GradientDrawable glassAccent(Context c, int accent, int radiusDp) {
        int top = blendLight(accent, 0.18f);
        int bot = blendDark(accent, 0.14f);
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{top, bot}
        );
        gd.setCornerRadius(dp(c, radiusDp));
        gd.setStroke(dp(c, 1), 0x60FFFFFF);
        return gd;
    }

    public static GradientDrawable glassModal(Context c, int radiusDp) {
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xEA22232B, 0xDE121217}
        );
        gd.setCornerRadius(dp(c, radiusDp));
        gd.setStroke(dp(c, 1), 0x45FFFFFF);
        return gd;
    }

    public static int withAlpha(int color, int alpha255) {
        return Color.argb(Math.max(0, Math.min(255, alpha255)), Color.red(color), Color.green(color), Color.blue(color));
    }

    private static int blendLight(int c, float ratio) {
        int r = Math.min(255, (int) (Color.red(c) + (255 - Color.red(c)) * ratio));
        int g = Math.min(255, (int) (Color.green(c) + (255 - Color.green(c)) * ratio));
        int b = Math.min(255, (int) (Color.blue(c) + (255 - Color.blue(c)) * ratio));
        return Color.rgb(r, g, b);
    }

    private static int blendDark(int c, float ratio) {
        int r = Math.max(0, (int) (Color.red(c) * (1f - ratio)));
        int g = Math.max(0, (int) (Color.green(c) * (1f - ratio)));
        int b = Math.max(0, (int) (Color.blue(c) * (1f - ratio)));
        return Color.rgb(r, g, b);
    }
}
