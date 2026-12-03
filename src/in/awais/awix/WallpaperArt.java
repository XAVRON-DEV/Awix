package in.awais.awix;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

public final class WallpaperArt {
    public static final class WallDef {
        public final String id;
        public final String title;

        public WallDef(String id, String title) {
            this.id = id;
            this.title = title;
        }
    }

    public static final WallDef[] WALLS = {
            new WallDef("eclipse", "Golden Eclipse"),
            new WallDef("ember", "Crimson Ridge"),
            new WallDef("ocean", "Deep Ocean"),
            new WallDef("nebula", "Midnight Nebula"),
            new WallDef("aurora", "Emerald Aurora"),
            new WallDef("monolith", "Solar Arch"),
            new WallDef("dusk", "Pastel Dusk"),
            new WallDef("grid", "Amoled Horizon")
    };

    public static Bitmap render(int idx, int w, int h, int accentColor) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        switch (idx) {
            case 0: // Golden Eclipse
                p.setShader(new LinearGradient(0, 0, 0, h, 0xFF060608, 0xFF1A1408, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(new RadialGradient(w * 0.5f, h * 0.42f, w * 0.55f,
                        new int[]{0xFFFBBF24, 0xAAEA580C, 0x00000000}, new float[]{0f, 0.42f, 1f}, Shader.TileMode.CLAMP));
                c.drawCircle(w * 0.5f, h * 0.42f, w * 0.55f, p);
                p.setShader(null);
                p.setColor(0xFF08080A);
                c.drawCircle(w * 0.5f, h * 0.42f, w * 0.24f, p);
                break;

            case 1: // Crimson Ridge
                p.setShader(new LinearGradient(0, 0, 0, h, 0xFFFB7185, 0xFF7C2D12, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(new RadialGradient(w * 0.72f, h * 0.30f, w * 0.45f,
                        0xFFFDBA74, 0x00EA580C, Shader.TileMode.CLAMP));
                c.drawCircle(w * 0.72f, h * 0.30f, w * 0.45f, p);
                p.setShader(null);
                p.setColor(0xFF280B0C);
                drawMountain(c, p, w, h, 0.58f, 0.45f);
                p.setColor(0xFF120506);
                drawMountain(c, p, w, h, 0.72f, 0.62f);
                break;

            case 2: // Deep Ocean
                p.setShader(new LinearGradient(0, 0, w, h, 0xFF042F2E, 0xFF082F49, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(new RadialGradient(w * 0.3f, h * 0.25f, w * 0.65f,
                        0xFF2DD4BF, 0x000F172A, Shader.TileMode.CLAMP));
                c.drawCircle(w * 0.3f, h * 0.25f, w * 0.65f, p);
                p.setShader(null);
                p.setColor(0x3367E8F9);
                drawWave(c, p, w, h, 0.55f, 0.08f);
                p.setColor(0x5506B6D4);
                drawWave(c, p, w, h, 0.68f, 0.07f);
                p.setColor(0xFF04151F);
                drawWave(c, p, w, h, 0.80f, 0.06f);
                break;

            case 3: // Midnight Nebula
                p.setShader(new LinearGradient(0, 0, w, h, 0xFF050816, 0xFF1E1B4B, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(new RadialGradient(w * 0.75f, h * 0.35f, w * 0.6f,
                        0xAA8B5CF6, 0x00000000, Shader.TileMode.CLAMP));
                c.drawCircle(w * 0.75f, h * 0.35f, w * 0.6f, p);
                p.setShader(new RadialGradient(w * 0.22f, h * 0.65f, w * 0.55f,
                        0x9938BDF8, 0x00000000, Shader.TileMode.CLAMP));
                c.drawCircle(w * 0.22f, h * 0.65f, w * 0.55f, p);
                p.setShader(null);
                drawStars(c, p, w, h, 45);
                break;

            case 4: // Emerald Aurora
                p.setShader(new LinearGradient(0, 0, 0, h, 0xFF030712, 0xFF064E3B, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(new LinearGradient(0, h * 0.2f, w, h * 0.7f,
                        new int[]{0x0010B981, 0xCC34D399, 0x55A7F3D0, 0x00064E3B}, null, Shader.TileMode.CLAMP));
                drawWave(c, p, w, h, 0.42f, 0.14f);
                p.setShader(null);
                drawStars(c, p, w, h, 30);
                break;

            case 5: // Solar Arch
                p.setShader(new LinearGradient(0, 0, 0, h, 0xFF111114, 0xFF1F1B14, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(Math.max(2f, w * 0.01f));
                for (int i = 1; i <= 6; i++) {
                    p.setColor(Color.argb(30 + i * 28, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)));
                    float r = w * (0.12f * i);
                    c.drawCircle(w * 0.5f, h * 0.48f, r, p);
                }
                p.setStyle(Paint.Style.FILL);
                p.setColor(accentColor);
                c.drawCircle(w * 0.5f, h * 0.48f, w * 0.07f, p);
                break;

            case 6: // Pastel Dusk
                p.setShader(new LinearGradient(0, 0, 0, h, 0xFF312E81, 0xFFF472B6, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(new RadialGradient(w * 0.5f, h * 0.55f, w * 0.5f,
                        0x99FDE68A, 0x00F472B6, Shader.TileMode.CLAMP));
                c.drawCircle(w * 0.5f, h * 0.55f, w * 0.5f, p);
                p.setShader(null);
                p.setColor(0xFF1E1B3A);
                drawWave(c, p, w, h, 0.78f, 0.05f);
                break;

            default: // Amoled Horizon (adapts to accent)
                c.drawColor(0xFF000000);
                p.setShader(new RadialGradient(w * 0.5f, h * 0.55f, w * 0.7f,
                        Color.argb(120, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)),
                        0x00000000, Shader.TileMode.CLAMP));
                c.drawCircle(w * 0.5f, h * 0.55f, w * 0.7f, p);
                p.setShader(null);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(Math.max(1.5f, w * 0.004f));
                p.setColor(Color.argb(90, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)));
                float hy = h * 0.55f;
                c.drawLine(0, hy, w, hy, p);
                for (int i = -4; i <= 4; i++) {
                    c.drawLine(w * 0.5f + i * w * 0.08f, hy, w * 0.5f + i * w * 0.35f, h, p);
                }
                for (int row = 1; row <= 6; row++) {
                    float y = hy + (h - hy) * (row * row / 36f);
                    c.drawLine(0, y, w, y, p);
                }
                break;
        }
        return bmp;
    }

    private static void drawMountain(Canvas c, Paint p, int w, int h, float baseY, float peakY) {
        Path path = new Path();
        path.moveTo(0, h);
        path.lineTo(0, h * baseY);
        path.lineTo(w * 0.28f, h * (baseY - 0.08f));
        path.lineTo(w * 0.55f, h * peakY);
        path.lineTo(w * 0.80f, h * (baseY - 0.05f));
        path.lineTo(w, h * (baseY + 0.03f));
        path.lineTo(w, h);
        path.close();
        c.drawPath(path, p);
    }

    private static void drawWave(Canvas c, Paint p, int w, int h, float yFrac, float amp) {
        Path path = new Path();
        float y = h * yFrac;
        path.moveTo(0, h);
        path.lineTo(0, y);
        path.cubicTo(w * 0.33f, y - h * amp, w * 0.66f, y + h * amp, w, y - h * amp * 0.3f);
        path.lineTo(w, h);
        path.close();
        c.drawPath(path, p);
    }

    private static void drawStars(Canvas c, Paint p, int w, int h, int count) {
        long seed = 1337L;
        for (int i = 0; i < count; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            float x = (seed % 1000) / 1000f * w;
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            float y = (seed % 1000) / 1000f * (h * 0.65f);
            float r = Math.max(1f, w * 0.004f) * (1 + (i % 3) * 0.5f);
            p.setColor(Color.argb(120 + (i % 4) * 30, 255, 255, 255));
            c.drawCircle(x, y, r, p);
        }
    }
}
