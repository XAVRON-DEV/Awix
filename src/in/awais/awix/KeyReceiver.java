package in.awais.awix;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

public class KeyReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences("qr", 0);
        if (intent.getBooleanExtra("habit_toggle", false)) {
            HabitWidget.toggleToday(context);
            return;
        }
        String key = intent.getStringExtra("key");
        if (key == null) {
            return;
        }
        if (key.equals("C")) {
            prefs.edit().remove("draft").remove("amount").apply();
            QrWidget.refresh(context);
            return;
        }
        String draft = prefs.getString("draft", null);
        if (key.equals("OK")) {
            if (draft == null) {
                return;
            }
            if (draft.endsWith(".")) {
                draft = draft.substring(0, draft.length() - 1);
            }
            if (!Upi.validAmount(draft)) {
                Toast.makeText(context, "Enter a valid amount", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putString("amount", draft).remove("draft").apply();
            QrWidget.refresh(context);
            return;
        }
        String cur = draft != null ? draft : (key.equals("B") ? prefs.getString("amount", "") : "");
        prefs.edit().putString("draft", Keys.press(cur, key)).apply();
        QrWidget.refresh(context);
    }
}
