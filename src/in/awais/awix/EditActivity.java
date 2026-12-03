package in.awais.awix;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class EditActivity extends Activity {
    private EditText id;
    private EditText name;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.prefs = getSharedPreferences("qr", 0);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        int accent = ThemeStore.accent(this);
        int pad = dp(20);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setMinimumWidth(dp(300));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF1C1C1F);
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), 0xFF2C2C2E);
        root.setBackground(bg);

        TextView title = new TextView(this);
        title.setText("UPI Setup");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, 0, 0, dp(10));
        root.addView(title);

        this.id = field(root, "UPI ID (name@bank)", 33, 80);
        this.name = field(root, "Name", 1, 30);
        this.id.setText(this.prefs.getString("id", ""));
        this.name.setText(this.prefs.getString("name", "Awais"));

        Button saveBtn = new Button(this);
        saveBtn.setText("SAVE");
        saveBtn.setTextColor(ThemeStore.contrastOn(accent));
        saveBtn.setTypeface(null, Typeface.BOLD);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(accent);
        btnBg.setCornerRadius(dp(22));
        saveBtn.setBackground(btnBg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(46));
        lp.topMargin = dp(16);
        saveBtn.setLayoutParams(lp);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EditActivity.this.save();
            }
        });
        root.addView(saveBtn);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(root);
        setContentView(scrollView);
    }

    private EditText field(LinearLayout parent, String hint, int inputType, int maxLen) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setHintTextColor(0xFF8E8E93);
        et.setTextColor(Color.WHITE);
        et.setInputType(inputType);
        et.setSingleLine(true);
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLen)});
        et.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF2A2A2E);
        bg.setCornerRadius(dp(12));
        et.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(10);
        et.setLayoutParams(lp);
        parent.addView(et);
        return et;
    }

    private void save() {
        String vpa = this.id.getText().toString().trim();
        String nm = this.name.getText().toString().trim();
        if (!Upi.validId(vpa)) {
            this.id.setError("Enter a valid UPI ID, e.g. name@bank");
            this.id.requestFocus();
            return;
        }
        this.prefs.edit()
                .putString("id", vpa)
                .putString("name", nm.isEmpty() ? "Awais" : nm)
                .remove("draft")
                .apply();
        ThemeStore.refreshAllWidgets(this);
        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
        finish();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
