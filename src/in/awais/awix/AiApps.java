package in.awais.awix;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

public final class AiApps {
    public static final class AiTool {
        public final String key;
        public final String name;
        public final String pkg;
        public final String url;
        public final int iconRes;

        public AiTool(String key, String name, String pkg, String url, int iconRes) {
            this.key = key;
            this.name = name;
            this.pkg = pkg;
            this.url = url;
            this.iconRes = iconRes;
        }
    }

    public static final AiTool[] TOOLS = {
            new AiTool("chatgpt", "ChatGPT", "com.openai.chatgpt", "https://chatgpt.com", R.drawable.ic_ai_chatgpt),
            new AiTool("gemini", "Gemini", "com.google.android.apps.bard", "https://gemini.google.com", R.drawable.ic_ai_gemini),
            new AiTool("grok", "Grok", "ai.x.grok", "https://grok.com", R.drawable.ic_ai_grok),
            new AiTool("perplexity", "Perplexity", "ai.perplexity.app.android", "https://www.perplexity.ai", R.drawable.ic_ai_perplexity),
            new AiTool("claude", "Claude", "com.anthropic.claude", "https://claude.ai", R.drawable.ic_ai_claude),
            new AiTool("deepseek", "DeepSeek", "com.deepseek.chat", "https://chat.deepseek.com", R.drawable.ic_ai_deepseek)
    };

    public static AiTool find(String key) {
        for (AiTool t : TOOLS) {
            if (t.key.equals(key)) {
                return t;
            }
        }
        return TOOLS[0];
    }

    public static PendingIntent pendingLaunch(Context c, int reqCode, String key) {
        Intent i = new Intent(c, LaunchActivity.class)
                .putExtra("ai_key", key)
                .addFlags(0x10008000);
        return PendingIntent.getActivity(c, reqCode, i, 0x0c000000);
    }
}
