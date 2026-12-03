package in.awais.awix;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

public class LaunchActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String key = getIntent().getStringExtra("ai_key");
        AiApps.AiTool tool = AiApps.find(key != null ? key : "chatgpt");
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(tool.pkg);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launch);
            } else {
                Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse(tool.url));
                web.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(web);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open " + tool.name, Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
