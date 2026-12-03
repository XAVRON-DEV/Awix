package in.awais.awix;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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
        public final int drawableRes; // 0 = procedural HD

        public WallDef(String id, String title, int drawableRes) {
            this.id = id;
            this.title = title;
            this.drawableRes = drawableRes;
        }
    }

    public static final WallDef[] WALLS = {
            new WallDef("spidey_hood", "Spider-Man Comic", R.drawable.wall_spidey_hood),
            new WallDef("spidey_dark", "Black Suit Emblem", R.drawable.wall_spidey_dark),
            new WallDef("spidey_red", "Spidey Headphones", R.drawable.wall_spidey_red),
            new WallDef("luffy_dark", "Luffy Shadow", R.drawable.wall_luffy_dark),
            new WallDef("luffy_red", "Luffy Crimson", R.drawable.wall_luffy_red),
            new WallDef("luffy_throne", "Pirate King Throne", R.drawable.wall_luffy_throne),
            new WallDef("eclipse", "Golden Eclipse", 0),
            new WallDef("nebula", "Midnight Nebula", 0),
            new WallDef("aurora", "Emerald Aurora", 0),
            new WallDef("grid", "Amoled Horizon", 0)
    };

    public static Bitmap renderThumb(Context c, int idx, int accentColor) {
        WallDef def = WALLS[idx];
        if (def.drawableRes != 0) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 2;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeResource(c.getResources(), def.drawableRes, opts);
        }
        return renderProcedural(def.id, 270, 480, accentColor);
    }

    public static Bitmap renderFull(Context c, int idx, int accentColor) {
        WallDef def = WALLS[idx];
        if (def.drawableRes != 0) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            opts.inScaled = false;
            return BitmapFactory.decodeResource(c.getResources(), def.drawableRes, opts);
        }
        return renderProcedural(def.id, 1080, 2160, accentColor);
    }

    private static Bitmap renderProcedural(String id, int w, int h, int accentColor) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        if (id.equals("eclipse")) {
            p.setShader(new LinearGradient(0, 0, 0, h, 0xFF060608, 0xFF1A1408, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h, p);
            p.setShader(new RadialGradient(w * 0.5f, h * 0.42f, w * 0.55f,
                    new int[]{0xFFFBBF24, 0xAAEA580C, 0x00000000}, new float[]{0f, 0.42f, 1f}, Shader.TileMode.CLAMP));
            c.drawCircle(w * 0.5f, h * 0.42f, w * 0.55f, p);
            p.setShader(null);
            p.setColor(0xFF08080A);
            c.drawCircle(w * 0.5f, h * 0.42f, w * 0.24f, p);
        } else if (id.equals("nebula")) {
            p.setShader(new LinearGradient(0, 0, 0, h, 0xFF050816, 0xFF1E1B4B, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h, p);
            p.setShader(new RadialGradient(w * 0.75f, h * 0.35f, w * 0.6f,
                    0xAA8B5CF6, 0x00000000, Shader.TileMode.CLAMP));
            c.drawCircle(w * 0.75f, h * 0.35f, w * 0.6f, p);
            p.setShader(new RadialGradient(w * 0.22f, h * 0.65f, w * 0.55f,
                    0x9938BDF8, 0x00000000, Shader.TileMode.CLAMP));
            c.drawCircle(w * 0.22f, h * 0.65f, w * 0.55f, p);
            p.setShader(null);
            drawStars(c, p, w, h, 45);
        } else if (id.equals("aurora")) {
            p.setShader(new LinearGradient(0, 0, 0, h, 0xFF030712, 0xFF064E3B, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h, p);
            p.setShader(new LinearGradient(0, h * 0.2f, w, h * 0.7f,
                    new int[]{0x0010B981, 0xCC34D399, 0x55A7F3D0, 0x00064E3B}, null, Shader.TileMode.CLAMP));
            drawWave(c, p, w, h, 0.42f, 0.14f);
            p.setShader(null);
            drawStars(c, p, w, h, 30);
        } else {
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
        }
        return bmp;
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
