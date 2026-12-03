package in.awais.awix;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class PhotoConfigActivity extends Activity {
    private static final int REQ_PICK = 901;

    private SharedPreferences prefs;
    private ImageView previewImg;
    private TextView previewPlaceholder;
    private TextView sqBtn;
    private TextView cirBtn;
    private TextView darkBtn;
    private TextView accBtn;

    private boolean circle;
    private boolean accentFrame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.prefs = getSharedPreferences("qr", 0);
        this.circle = this.prefs.getBoolean("photo_circle", false);
        this.accentFrame = this.prefs.getBoolean("photo_accent_frame", true);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        int pad = dp(20);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(pad, pad, pad, pad);
        root.setMinimumWidth(dp(310));
        root.setBackground(GlassUi.glassModal(this, 24));

        TextView title = new TextView(this);
        title.setText("Photo Frame Widget");
        title.setTextColor(Color.WHITE);
        title.setTextSize(19);
        title.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
        tlp.bottomMargin = dp(14);
        title.setLayoutParams(tlp);
        root.addView(title);

        FrameLayout previewBox = new FrameLayout(this);
        previewBox.setBackground(GlassUi.glassCard(this, 18));
        previewBox.setLayoutParams(new LinearLayout.LayoutParams(dp(170), dp(170)));
        previewBox.setPadding(dp(10), dp(10), dp(10), dp(10));

        this.previewImg = new ImageView(this);
        previewBox.addView(this.previewImg, new FrameLayout.LayoutParams(-1, -1));

        this.previewPlaceholder = new TextView(this);
        this.previewPlaceholder.setText("No photo chosen");
        this.previewPlaceholder.setTextColor(0xFF8E8E93);
        this.previewPlaceholder.setTextSize(13);
        this.previewPlaceholder.setGravity(Gravity.CENTER);
        previewBox.addView(this.previewPlaceholder, new FrameLayout.LayoutParams(-1, -1));
        previewBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickFromGallery();
            }
        });
        root.addView(previewBox);

        TextView pickBtn = new TextView(this);
        pickBtn.setText("Choose Photo from Gallery");
        pickBtn.setTextSize(14);
        pickBtn.setTypeface(null, Typeface.BOLD);
        pickBtn.setGravity(Gravity.CENTER);
        int accent = ThemeStore.accent(this);
        pickBtn.setTextColor(ThemeStore.contrastOn(accent));
        pickBtn.setBackground(GlassUi.glassAccent(this, accent, 22));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, dp(44));
        plp.topMargin = dp(14);
        pickBtn.setLayoutParams(plp);
        pickBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickFromGallery();
            }
        });
        root.addView(pickBtn);

        LinearLayout shapeRow = new LinearLayout(this);
        shapeRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams srlp = new LinearLayout.LayoutParams(-1, -2);
        srlp.topMargin = dp(12);
        shapeRow.setLayoutParams(srlp);
        this.sqBtn = chipBtn("Square", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                circle = false;
                saveAndRefresh(false);
            }
        });
        this.cirBtn = chipBtn("Circle", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                circle = true;
                saveAndRefresh(false);
            }
        });
        LinearLayout.LayoutParams c1 = new LinearLayout.LayoutParams(0, dp(38), 1f);
        c1.rightMargin = dp(6);
        this.sqBtn.setLayoutParams(c1);
        this.cirBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(38), 1f));
        shapeRow.addView(this.sqBtn);
        shapeRow.addView(this.cirBtn);
        root.addView(shapeRow);

        LinearLayout borderRow = new LinearLayout(this);
        borderRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brlp = new LinearLayout.LayoutParams(-1, -2);
        brlp.topMargin = dp(8);
        borderRow.setLayoutParams(brlp);
        this.darkBtn = chipBtn("Dark Frame", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                accentFrame = false;
                saveAndRefresh(false);
            }
        });
        this.accBtn = chipBtn("Accent Frame", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                accentFrame = true;
                saveAndRefresh(false);
            }
        });
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, dp(38), 1f);
        b1.rightMargin = dp(6);
        this.darkBtn.setLayoutParams(b1);
        this.accBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(38), 1f));
        borderRow.addView(this.darkBtn);
        borderRow.addView(this.accBtn);
        root.addView(borderRow);

        TextView doneBtn = new TextView(this);
        doneBtn.setText("Done");
        doneBtn.setTextColor(Color.WHITE);
        doneBtn.setTextSize(14);
        doneBtn.setTypeface(null, Typeface.BOLD);
        doneBtn.setGravity(Gravity.CENTER);
        doneBtn.setBackground(GlassUi.glassChip(this, 22));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, dp(42));
        dlp.topMargin = dp(14);
        doneBtn.setLayoutParams(dlp);
        doneBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveAndRefresh(true);
            }
        });
        root.addView(doneBtn);

        setContentView(root);
        updateUi();
    }

    private TextView chipBtn(String text, View.OnClickListener l) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(13);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setOnClickListener(l);
        return tv;
    }

    private void pickFromGallery() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(i, "Select Photo"), REQ_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK && resultCode == RESULT_OK && data != null && data.getData() != null) {
            if (importPhoto(data.getData())) {
                saveAndRefresh(false);
                Toast.makeText(this, "Photo updated", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Could not load selected image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean importPhoto(Uri uri) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            InputStream s1 = getContentResolver().openInputStream(uri);
            if (s1 == null) return false;
            BitmapFactory.decodeStream(s1, null, bounds);
            s1.close();

            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while (maxDim / sample > 1024) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            InputStream s2 = getContentResolver().openInputStream(uri);
            if (s2 == null) return false;
            Bitmap decoded = BitmapFactory.decodeStream(s2, null, opts);
            s2.close();
            if (decoded == null) return false;

            int crop = Math.min(decoded.getWidth(), decoded.getHeight());
            int x = (decoded.getWidth() - crop) / 2;
            int y = (decoded.getHeight() - crop) / 2;
            Bitmap sq = Bitmap.createBitmap(decoded, x, y, crop, crop);
            Bitmap finalBmp = Bitmap.createScaledBitmap(sq, 512, 512, true);

            File out = PhotoFrameWidget.photoFile(this);
            FileOutputStream fos = new FileOutputStream(out);
            finalBmp.compress(Bitmap.CompressFormat.JPEG, 92, fos);
            fos.flush();
            fos.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void saveAndRefresh(boolean close) {
        this.prefs.edit()
                .putBoolean("photo_circle", this.circle)
                .putBoolean("photo_accent_frame", this.accentFrame)
                .apply();
        PhotoFrameWidget.refresh(this);
        updateUi();
        if (close) {
            finish();
        }
    }

    private void updateUi() {
        int accent = ThemeStore.accent(this);
        int onAccent = ThemeStore.contrastOn(accent);

        this.sqBtn.setBackground(!this.circle ? GlassUi.glassAccent(this, accent, 16) : GlassUi.glassChip(this, 16));
        this.sqBtn.setTextColor(!this.circle ? onAccent : Color.WHITE);
        this.cirBtn.setBackground(this.circle ? GlassUi.glassAccent(this, accent, 16) : GlassUi.glassChip(this, 16));
        this.cirBtn.setTextColor(this.circle ? onAccent : Color.WHITE);

        this.darkBtn.setBackground(!this.accentFrame ? GlassUi.glassAccent(this, accent, 16) : GlassUi.glassChip(this, 16));
        this.darkBtn.setTextColor(!this.accentFrame ? onAccent : Color.WHITE);
        this.accBtn.setBackground(this.accentFrame ? GlassUi.glassAccent(this, accent, 16) : GlassUi.glassChip(this, 16));
        this.accBtn.setTextColor(this.accentFrame ? onAccent : Color.WHITE);

        File f = PhotoFrameWidget.photoFile(this);
        if (f.exists()) {
            Bitmap raw = BitmapFactory.decodeFile(f.getAbsolutePath());
            if (raw != null) {
                this.previewImg.setImageBitmap(PhotoFrameWidget.buildFramedBitmap(this, raw, this.circle, this.accentFrame, 320));
                this.previewImg.setVisibility(View.VISIBLE);
                this.previewPlaceholder.setVisibility(View.GONE);
                return;
            }
        }
        this.previewImg.setVisibility(View.GONE);
        this.previewPlaceholder.setVisibility(View.VISIBLE);
    }

    private int dp(int v) {
        return GlassUi.dp(this, v);
    }
}
