package in.awais.awix;

import android.app.Activity;
import android.app.Dialog;
import android.app.WallpaperManager;
import android.appwidget.AppWidgetManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends Activity {
    private static final int BG_DARK = 0xFF0B0B0D;
    private static final int SURFACE = 0xFF1C1C1F;
    private static final int SURFACE_ALT = 0xFF2A2A2E;
    private static final int BORDER = 0xFF2C2C2E;
    private static final int MUTED = 0xFF8E8E93;

    private static final int[] STUDIO_ACCENTS = {
            0xFFFBBF24, 0xFFFFFFFF, 0xFF38BDF8, 0xFF34D399, 0xFFFB7185, 0xFFA78BFA, 0xFFFB923C, 0xFFA3E635
    };
    private static final int[] STUDIO_BGS = {
            0xFF0D0D10, 0xFF000000, 0xFF09111E, 0xFF081410, 0xFF14090D, 0xFF100B1C, 0xFF140D08, 0xFF1C1C22
    };
    private static final int[] STUDIO_SURFACES = {
            0xFF26262B, 0xFF1C1C1F, 0xFF162338, 0xFF142921, 0xFF2B151D, 0xFF221938, 0xFF2B1C12, 0xFF35353C
    };
    private static final int[] STUDIO_TEXTS = {
            0xFFFFFFFF, 0xFFF8FAFC, 0xFFFDE68A, 0xFFBAE6FD, 0xFFA7F3D0, 0xFFFECDD3, 0xFFDDD6FE, 0xFFE5E7EB
    };

    private SharedPreferences prefs;
    private LinearLayout contentContainer;
    private TextView headerTitle;
    private ImageView searchToggleBtn;
    private EditText searchBox;

    private final FrameLayout[] dockCircles = new FrameLayout[3];
    private final ImageView[] dockIcons = new ImageView[3];
    private FrameLayout pencilFab;
    private ImageView pencilIcon;

    private int activePage = 0; // 0=Widgets, 1=Wallpapers, 2=Settings, 3=Customize
    private int widgetCatIdx = 0; // 0=All, 1=Ai, 2=Pay, 3=Tools, 4=Saved
    private int wallSubTab = 1; // 0=Favs, 1=All
    private int customSubTab = 0; // 0=Themes, 1=Studio
    private int themeCatIdx = 0; // 0=All, 1=Dark, 2=Pastel, 3=Vibrant
    private String searchQuery = "";
    private boolean searchVisible = false;
    private String liveQrAmount = "";

    private int studioAccent;
    private int studioBg;
    private int studioSurface;
    private int studioText;

    private final List<Integer> wallOrder = new ArrayList<>();
    private final Bitmap[] wallThumbs = new Bitmap[WallpaperArt.WALLS.length];
    private int cachedThumbAccent = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.prefs = getSharedPreferences("qr", 0);
        for (int i = 0; i < WallpaperArt.WALLS.length; i++) {
            this.wallOrder.add(i);
        }
        syncStudioFromStore();

        Window w = getWindow();
        w.setStatusBarColor(BG_DARK);
        w.setNavigationBarColor(BG_DARK);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG_DARK);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(14), dp(16), dp(104));

        page.addView(buildHeader());
        page.addView(buildSearchBox());

        this.contentContainer = new LinearLayout(this);
        this.contentContainer.setOrientation(LinearLayout.VERTICAL);
        page.addView(this.contentContainer);

        scroll.addView(page);
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        root.addView(buildFloatingDock());

        setContentView(root);
        render();
        AppUpdater.checkOnStartup(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncStudioFromStore();
        render();
        AppUpdater.resumePendingInstall(this);
    }

    private void syncStudioFromStore() {
        this.studioAccent = ThemeStore.accent(this);
        this.studioBg = ThemeStore.widgetBg(this);
        this.studioSurface = ThemeStore.surface(this);
        this.studioText = ThemeStore.text(this);
    }

    private LinearLayout buildHeader() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(2), dp(4), dp(2), dp(12));

        this.headerTitle = new TextView(this);
        this.headerTitle.setTextColor(Color.WHITE);
        this.headerTitle.setTextSize(28);
        this.headerTitle.setTypeface(null, Typeface.BOLD);
        this.headerTitle.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        bar.addView(this.headerTitle);

        this.searchToggleBtn = new ImageView(this);
        this.searchToggleBtn.setImageResource(R.drawable.ic_search);
        this.searchToggleBtn.setPadding(dp(10), dp(8), dp(4), dp(8));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(42), dp(42));
        slp.leftMargin = dp(4);
        this.searchToggleBtn.setLayoutParams(slp);
        this.searchToggleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchVisible = !searchVisible;
                searchBox.setVisibility(searchVisible ? View.VISIBLE : View.GONE);
                if (!searchVisible) {
                    searchQuery = "";
                    searchBox.setText("");
                }
                render();
            }
        });
        bar.addView(this.searchToggleBtn);
        return bar;
    }

    private EditText buildSearchBox() {
        this.searchBox = new EditText(this);
        this.searchBox.setHint("Search widgets...");
        this.searchBox.setHintTextColor(MUTED);
        this.searchBox.setTextColor(Color.WHITE);
        this.searchBox.setTextSize(14);
        this.searchBox.setSingleLine(true);
        this.searchBox.setPadding(dp(16), dp(10), dp(16), dp(10));
        this.searchBox.setBackground(roundRect(SURFACE, 14, BORDER));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        this.searchBox.setLayoutParams(lp);
        this.searchBox.setVisibility(View.GONE);
        this.searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase();
                if (activePage == 0) {
                    render();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        return this.searchBox;
    }

    private FrameLayout buildFloatingDock() {
        FrameLayout wrapper = new FrameLayout(this);
        FrameLayout.LayoutParams wlp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        wlp.setMargins(dp(18), 0, dp(18), dp(16));
        wrapper.setLayoutParams(wlp);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setBackground(roundRect(SURFACE, 32, BORDER));
        pill.setPadding(dp(8), dp(6), dp(8), dp(6));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, -2, 1f);
        plp.rightMargin = dp(12);
        pill.setLayoutParams(plp);

        int[] iconRes = {R.drawable.ic_grid, R.drawable.ic_wallpaper, R.drawable.ic_settings};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            FrameLayout item = new FrameLayout(this);
            item.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1f));

            FrameLayout circle = new FrameLayout(this);
            circle.setLayoutParams(new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.CENTER));

            ImageView icon = new ImageView(this);
            icon.setImageResource(iconRes[i]);
            circle.addView(icon, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));

            item.addView(circle);
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activePage = idx;
                    render();
                }
            });

            this.dockCircles[i] = circle;
            this.dockIcons[i] = icon;
            pill.addView(item);
        }
        row.addView(pill);

        this.pencilFab = new FrameLayout(this);
        this.pencilFab.setLayoutParams(new LinearLayout.LayoutParams(dp(56), dp(56)));
        this.pencilIcon = new ImageView(this);
        this.pencilIcon.setImageResource(R.drawable.ic_edit);
        this.pencilFab.addView(this.pencilIcon, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        this.pencilFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activePage = 3;
                render();
            }
        });
        row.addView(this.pencilFab);

        wrapper.addView(row);
        return wrapper;
    }

    private void render() {
        int accent = ThemeStore.accent(this);
        int onAccent = ThemeStore.contrastOn(accent);

        String[] titles = {"Awix", "Wallpapers", "Settings", "Customize"};
        this.headerTitle.setText(titles[this.activePage]);

        boolean onWidgets = this.activePage == 0;
        this.searchToggleBtn.setVisibility(onWidgets ? View.VISIBLE : View.GONE);
        this.searchBox.setVisibility(onWidgets && this.searchVisible ? View.VISIBLE : View.GONE);

        for (int i = 0; i < 3; i++) {
            boolean sel = i == this.activePage;
            this.dockCircles[i].setBackground(sel ? roundRect(accent, 22, 0) : null);
            this.dockIcons[i].setColorFilter(sel ? onAccent : MUTED, PorterDuff.Mode.SRC_IN);
        }

        boolean onCust = this.activePage == 3;
        this.pencilFab.setBackground(onCust ? roundRect(accent, 28, 0) : roundRect(SURFACE, 28, BORDER));
        this.pencilIcon.setColorFilter(onCust ? onAccent : accent, PorterDuff.Mode.SRC_IN);

        this.contentContainer.removeAllViews();
        if (this.activePage == 0) {
            renderWidgetsPage(accent);
        } else if (this.activePage == 1) {
            renderWallpapersPage(accent);
        } else if (this.activePage == 2) {
            renderSettingsPage(accent);
        } else {
            renderCustomizePage(accent);
        }
    }

    // ==================== 1. WIDGETS HOMEPAGE ====================

    private void renderWidgetsPage(int accent) {
        this.contentContainer.addView(buildWidgetCategoryTabs(accent));

        List<WidgetCatalog.WidgetDef> filtered = new ArrayList<>();
        for (WidgetCatalog.WidgetDef w : WidgetCatalog.WIDGETS) {
            boolean catOk = this.widgetCatIdx == 0
                    || (this.widgetCatIdx == 1 && w.category.equals("Ai"))
                    || (this.widgetCatIdx == 2 && w.category.equals("Pay"))
                    || (this.widgetCatIdx == 3 && w.category.equals("Tools"))
                    || (this.widgetCatIdx == 4 && this.prefs.getBoolean("fav_" + w.id, false));
            boolean searchOk = this.searchQuery.isEmpty()
                    || w.title.toLowerCase().contains(this.searchQuery)
                    || w.category.toLowerCase().contains(this.searchQuery);
            if (catOk && searchOk) {
                filtered.add(w);
            }
        }

        if (filtered.isEmpty()) {
            this.contentContainer.addView(emptyCard(this.widgetCatIdx == 4
                    ? "Tap the heart icon on any widget to save it here"
                    : "No widgets match \"" + this.searchQuery + "\""));
            return;
        }

        int i = 0;
        while (i < filtered.size()) {
            WidgetCatalog.WidgetDef cur = filtered.get(i);
            if (!cur.wide && i + 1 < filtered.size() && !filtered.get(i + 1).wide) {
                LinearLayout pairRow = new LinearLayout(this);
                pairRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
                rlp.bottomMargin = dp(12);
                pairRow.setLayoutParams(rlp);

                View left = buildCompactWidgetCard(cur, i + 1, accent, true);
                LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, -2, 1f);
                llp.rightMargin = dp(6);
                left.setLayoutParams(llp);
                pairRow.addView(left);

                View right = buildCompactWidgetCard(filtered.get(i + 1), i + 2, accent, true);
                LinearLayout.LayoutParams rrlp = new LinearLayout.LayoutParams(0, -2, 1f);
                rrlp.leftMargin = dp(6);
                right.setLayoutParams(rrlp);
                pairRow.addView(right);

                this.contentContainer.addView(pairRow);
                i += 2;
            } else {
                View card = buildCompactWidgetCard(cur, i + 1, accent, false);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
                clp.bottomMargin = dp(12);
                card.setLayoutParams(clp);
                this.contentContainer.addView(card);
                i++;
            }
        }
    }

    private HorizontalScrollView buildWidgetCategoryTabs(int accent) {
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 0, 0, dp(12));

        String[] labels = {"All · 7", "Ai · 3", "Pay · 2", "Tools · 2", "Saved"};
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            boolean sel = i == this.widgetCatIdx;
            row.addView(underlineTab(labels[i], sel, accent, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    widgetCatIdx = idx;
                    render();
                }
            }));
        }
        hsv.addView(row);
        return hsv;
    }

    private FrameLayout buildCompactWidgetCard(final WidgetCatalog.WidgetDef w, int index, int accent, boolean halfWidth) {
        final boolean fav = this.prefs.getBoolean("fav_" + w.id, false);
        int onAccent = ThemeStore.contrastOn(accent);

        FrameLayout wrap = new FrameLayout(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundRect(SURFACE, 18, BORDER));
        card.setPadding(dp(10), dp(10), dp(10), dp(10));
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showWidgetDetailDialog(w);
            }
        });

        View preview = WidgetCatalog.buildPreview(this, w.id, false);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, halfWidth ? dp(164) : -2);
        preview.setLayoutParams(plp);
        card.addView(preview);

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-1, -2);
        flp.topMargin = dp(8);
        footer.setLayoutParams(flp);

        LinearLayout meta = new LinearLayout(this);
        meta.setOrientation(LinearLayout.VERTICAL);
        meta.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        TextView title = new TextView(this);
        title.setText(w.title);
        title.setTextColor(Color.WHITE);
        title.setTextSize(halfWidth ? 13 : 15);
        title.setTypeface(null, Typeface.BOLD);
        title.setSingleLine(true);
        meta.addView(title);

        TextView sub = new TextView(this);
        sub.setText(w.sizeLabel);
        sub.setTextColor(MUTED);
        sub.setTextSize(11);
        sub.setSingleLine(true);
        meta.addView(sub);
        footer.addView(meta);

        ImageView heart = new ImageView(this);
        heart.setImageResource(fav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        if (fav) {
            heart.setColorFilter(accent, PorterDuff.Mode.SRC_IN);
        }
        heart.setPadding(dp(6), dp(4), dp(2), dp(4));
        heart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putBoolean("fav_" + w.id, !fav).apply();
                render();
            }
        });
        footer.addView(heart);

        card.addView(footer);
        wrap.addView(card);

        TextView badge = new TextView(this);
        badge.setText(String.valueOf(index));
        badge.setTextColor(onAccent);
        badge.setTextSize(10);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(roundRect(accent, 11, 0));
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.TOP | Gravity.END);
        blp.setMargins(0, dp(6), dp(6), 0);
        badge.setLayoutParams(blp);
        wrap.addView(badge);

        return wrap;
    }

    private void showWidgetDetailDialog(final WidgetCatalog.WidgetDef w) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        int accent = ThemeStore.accent(this);
        int onAccent = ThemeStore.contrastOn(accent);
        boolean isPay = w.category.equals("Pay");
        boolean isAi = w.category.equals("Ai");
        String id = this.prefs.getString("id", "");
        String name = this.prefs.getString("name", "Awix");
        boolean configured = !id.isEmpty();

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(SURFACE, 24, BORDER));
        box.setPadding(dp(18), dp(18), dp(18), dp(18));

        TextView title = new TextView(this);
        title.setText(w.title);
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, Typeface.BOLD);
        box.addView(title);

        TextView sub = new TextView(this);
        if (isPay) {
            sub.setText(configured ? id + " · " + name : "Add to Home Screen, then tap widget to configure");
            sub.setTextColor(configured ? MUTED : accent);
        } else if (isAi) {
            sub.setText(w.sizeLabel + " · One-tap launcher for AI apps & web");
            sub.setTextColor(MUTED);
        } else {
            sub.setText(w.sizeLabel + " · Live home-screen widget");
            sub.setTextColor(MUTED);
        }
        sub.setTextSize(12);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.topMargin = dp(3);
        slp.bottomMargin = dp(14);
        sub.setLayoutParams(slp);
        box.addView(sub);

        View preview = WidgetCatalog.buildPreview(this, w.id, true);
        box.addView(preview);

        if (isAi) {
            TextView tryLbl = new TextView(this);
            tryLbl.setText("Quick Launch AI Tools:");
            tryLbl.setTextColor(MUTED);
            tryLbl.setTextSize(11);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
            tlp.topMargin = dp(12);
            tlp.bottomMargin = dp(6);
            tryLbl.setLayoutParams(tlp);
            box.addView(tryLbl);

            HorizontalScrollView hsv = new HorizontalScrollView(this);
            hsv.setHorizontalScrollBarEnabled(false);
            LinearLayout aiRow = new LinearLayout(this);
            aiRow.setOrientation(LinearLayout.HORIZONTAL);
            for (final AiApps.AiTool tool : AiApps.TOOLS) {
                TextView chip = pillButton(tool.name, SURFACE_ALT, Color.WHITE);
                chip.setTextSize(12);
                chip.setPadding(dp(12), dp(7), dp(12), dp(7));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
                clp.rightMargin = dp(6);
                chip.setLayoutParams(clp);
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(new Intent(MainActivity.this, LaunchActivity.class).putExtra("ai_key", tool.key));
                    }
                });
                aiRow.addView(chip);
            }
            hsv.addView(aiRow);
            box.addView(hsv);
        }

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brlp = new LinearLayout.LayoutParams(-1, -2);
        brlp.topMargin = dp(16);
        btnRow.setLayoutParams(brlp);

        if (isPay && configured) {
            TextView editBtn = pillButton("Edit UPI", SURFACE_ALT, Color.WHITE);
            editBtn.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams eblp = new LinearLayout.LayoutParams(0, dp(46), 1f);
            eblp.rightMargin = dp(8);
            editBtn.setLayoutParams(eblp);
            editBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    showSetupDialog();
                }
            });
            btnRow.addView(editBtn);
        } else {
            TextView custBtn = pillButton("Colors", SURFACE_ALT, Color.WHITE);
            custBtn.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(0, dp(46), 1f);
            cblp.rightMargin = dp(8);
            custBtn.setLayoutParams(cblp);
            custBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    activePage = 3;
                    render();
                }
            });
            btnRow.addView(custBtn);
        }

        TextView addBtn = pillButton("Add to Home Screen", accent, onAccent);
        addBtn.setGravity(Gravity.CENTER);
        addBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(46), 1.6f));
        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                pinWidgetToHomeScreen(w.provider, w.title);
            }
        });
        btnRow.addView(addBtn);
        box.addView(btnRow);

        TextView closeTv = new TextView(this);
        closeTv.setText("Close");
        closeTv.setTextColor(MUTED);
        closeTv.setTextSize(13);
        closeTv.setGravity(Gravity.CENTER);
        closeTv.setPadding(0, dp(12), 0, dp(2));
        closeTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        box.addView(closeTv);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(dp(336), -2);
        }
        dialog.show();
    }

    // ==================== 2. WALLPAPERS PAGE ====================

    private void renderWallpapersPage(int accent) {
        if (this.cachedThumbAccent != accent) {
            this.wallThumbs[7] = null; // Amoled Horizon adapts to accent
            this.cachedThumbAccent = accent;
        }

        LinearLayout subTabs = new LinearLayout(this);
        subTabs.setOrientation(LinearLayout.HORIZONTAL);
        subTabs.setGravity(Gravity.CENTER_VERTICAL);
        subTabs.setPadding(0, 0, 0, dp(14));

        FrameLayout favTab = new FrameLayout(this);
        favTab.setLayoutParams(new LinearLayout.LayoutParams(0, dp(40), 1f));
        ImageView favIco = new ImageView(this);
        favIco.setImageResource(this.wallSubTab == 0 ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        favIco.setColorFilter(this.wallSubTab == 0 ? accent : Color.WHITE, PorterDuff.Mode.SRC_IN);
        favTab.addView(favIco, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        View favLine = new View(this);
        favLine.setBackgroundColor(this.wallSubTab == 0 ? accent : Color.TRANSPARENT);
        favTab.addView(favLine, new FrameLayout.LayoutParams(dp(44), dp(2), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
        favTab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                wallSubTab = 0;
                render();
            }
        });
        subTabs.addView(favTab);

        FrameLayout shufTab = new FrameLayout(this);
        shufTab.setLayoutParams(new LinearLayout.LayoutParams(0, dp(40), 1f));
        ImageView shufIco = new ImageView(this);
        shufIco.setImageResource(R.drawable.ic_refresh);
        shufIco.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
        shufTab.addView(shufIco, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        shufTab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Collections.shuffle(wallOrder);
                render();
            }
        });
        subTabs.addView(shufTab);

        FrameLayout allTab = new FrameLayout(this);
        allTab.setLayoutParams(new LinearLayout.LayoutParams(0, dp(40), 1f));
        TextView allTv = new TextView(this);
        allTv.setText("All");
        allTv.setTextColor(this.wallSubTab == 1 ? Color.WHITE : MUTED);
        allTv.setTextSize(15);
        allTv.setTypeface(null, this.wallSubTab == 1 ? Typeface.BOLD : Typeface.NORMAL);
        allTv.setGravity(Gravity.CENTER);
        allTab.addView(allTv, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        View allLine = new View(this);
        allLine.setBackgroundColor(this.wallSubTab == 1 ? accent : Color.TRANSPARENT);
        allTab.addView(allLine, new FrameLayout.LayoutParams(dp(44), dp(2), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
        allTab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                wallSubTab = 1;
                render();
            }
        });
        subTabs.addView(allTab);

        this.contentContainer.addView(subTabs);

        List<Integer> show = new ArrayList<>();
        for (int idx : this.wallOrder) {
            if (this.wallSubTab == 1 || this.prefs.getBoolean("wfav_" + WallpaperArt.WALLS[idx].id, false)) {
                show.add(idx);
            }
        }
        if (show.isEmpty()) {
            this.contentContainer.addView(emptyCard("Tap the heart on any wallpaper to save it to favorites"));
            return;
        }

        for (int i = 0; i < show.size(); i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
            rlp.bottomMargin = dp(12);
            row.setLayoutParams(rlp);

            View left = buildWallpaperCard(show.get(i), accent);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, dp(240), 1f);
            llp.rightMargin = dp(6);
            left.setLayoutParams(llp);
            row.addView(left);

            if (i + 1 < show.size()) {
                View right = buildWallpaperCard(show.get(i + 1), accent);
                LinearLayout.LayoutParams rrlp = new LinearLayout.LayoutParams(0, dp(240), 1f);
                rrlp.leftMargin = dp(6);
                right.setLayoutParams(rrlp);
                row.addView(right);
            } else {
                View spacer = new View(this);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, dp(240), 1f);
                slp.leftMargin = dp(6);
                spacer.setLayoutParams(slp);
                row.addView(spacer);
            }
            this.contentContainer.addView(row);
        }
    }

    private FrameLayout buildWallpaperCard(final int wallIdx, int accent) {
        final WallpaperArt.WallDef def = WallpaperArt.WALLS[wallIdx];
        final boolean fav = this.prefs.getBoolean("wfav_" + def.id, false);
        if (this.wallThumbs[wallIdx] == null) {
            this.wallThumbs[wallIdx] = WallpaperArt.render(wallIdx, 270, 480, accent);
        }

        FrameLayout card = new FrameLayout(this);
        card.setBackground(roundRect(SURFACE, 18, 0));
        card.setClipToOutline(true);

        ImageView img = new ImageView(this);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        img.setImageBitmap(this.wallThumbs[wallIdx]);
        card.addView(img, new FrameLayout.LayoutParams(-1, -1));

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showWallpaperDialog(wallIdx);
            }
        });

        ImageView heart = new ImageView(this);
        heart.setImageResource(fav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        heart.setColorFilter(fav ? accent : Color.WHITE, PorterDuff.Mode.SRC_IN);
        FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(dp(34), dp(34), Gravity.BOTTOM | Gravity.START);
        hlp.setMargins(dp(8), 0, 0, dp(8));
        heart.setLayoutParams(hlp);
        heart.setPadding(dp(6), dp(6), dp(6), dp(6));
        heart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putBoolean("wfav_" + def.id, !fav).apply();
                render();
            }
        });
        card.addView(heart);
        return card;
    }

    private void showWallpaperDialog(final int wallIdx) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        final int accent = ThemeStore.accent(this);
        final int onAccent = ThemeStore.contrastOn(accent);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(SURFACE, 24, BORDER));
        box.setPadding(dp(16), dp(16), dp(16), dp(16));

        TextView title = new TextView(this);
        title.setText(WallpaperArt.WALLS[wallIdx].title);
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
        tlp.bottomMargin = dp(12);
        title.setLayoutParams(tlp);
        box.addView(title);

        FrameLayout previewWrap = new FrameLayout(this);
        previewWrap.setBackground(roundRect(0xFF000000, 18, 0));
        previewWrap.setClipToOutline(true);
        LinearLayout.LayoutParams pwl = new LinearLayout.LayoutParams(-1, dp(320));
        previewWrap.setLayoutParams(pwl);

        ImageView preview = new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        preview.setImageBitmap(WallpaperArt.render(wallIdx, 540, 960, accent));
        previewWrap.addView(preview, new FrameLayout.LayoutParams(-1, -1));
        box.addView(previewWrap);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = dp(14);
        row.setLayoutParams(rlp);

        TextView homeBtn = pillButton("Home", SURFACE_ALT, Color.WHITE);
        homeBtn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        hlp.rightMargin = dp(6);
        homeBtn.setLayoutParams(hlp);
        homeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                applyWallpaperAsync(wallIdx, accent, 1);
            }
        });
        row.addView(homeBtn);

        TextView lockBtn = pillButton("Lock", SURFACE_ALT, Color.WHITE);
        lockBtn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        llp.rightMargin = dp(6);
        lockBtn.setLayoutParams(llp);
        lockBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                applyWallpaperAsync(wallIdx, accent, 2);
            }
        });
        row.addView(lockBtn);

        TextView bothBtn = pillButton("Both", accent, onAccent);
        bothBtn.setGravity(Gravity.CENTER);
        bothBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1f));
        bothBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                applyWallpaperAsync(wallIdx, accent, 3);
            }
        });
        row.addView(bothBtn);
        box.addView(row);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(dp(330), -2);
        }
        dialog.show();
    }

    private void applyWallpaperAsync(final int wallIdx, final int accent, final int targetFlag) {
        Toast.makeText(this, "Applying wallpaper...", Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Bitmap hd = WallpaperArt.render(wallIdx, 1080, 2160, accent);
                    WallpaperManager wm = WallpaperManager.getInstance(MainActivity.this);
                    if (Build.VERSION.SDK_INT >= 24) {
                        wm.setBitmap(hd, null, true, targetFlag);
                    } else {
                        wm.setBitmap(hd);
                    }
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, "Wallpaper applied", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, "Could not apply wallpaper", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }

    // ==================== 3. SETTINGS PAGE ====================

    private void renderSettingsPage(final int accent) {
        String id = this.prefs.getString("id", "");
        String name = this.prefs.getString("name", "Awix");

        // Card 1: UPI Account
        LinearLayout upiCard = settingsCard("UPI Payment", id.isEmpty() ? "Not set" : id);
        upiCard.addView(settingsRow("Configure UPI ID & Name", id.isEmpty() ? "Setup" : name, accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSetupDialog();
            }
        }));
        upiCard.addView(settingsRow("Open Live Scannable QR", "QR", accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLiveQrModal();
            }
        }));
        upiCard.addView(settingsRow("Reset Widget Amount", "Clear", accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().remove("amount").remove("draft").apply();
                ThemeStore.refreshAllWidgets(MainActivity.this);
                Toast.makeText(MainActivity.this, "QR widget reset to normal", Toast.LENGTH_SHORT).show();
            }
        }));
        this.contentContainer.addView(upiCard);

        // Card 2: App & Updates
        final String ver = "V" + AppUpdater.currentVersionName(this) + " (" + AppUpdater.currentVersionCode(this) + ")";
        LinearLayout appCard = settingsCard("App", ver);
        appCard.addView(settingsRow("Tap To Check Update", "OTA", accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppUpdater.check(MainActivity.this, false);
            }
        }));
        appCard.addView(settingsRow("Whats New", "Notes", accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showWhatsNewDialog(ver);
            }
        }));
        appCard.addView(settingsRow("Customize Colors & Themes", "Open", accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activePage = 3;
                render();
            }
        }));
        appCard.addView(settingsRow("How to Add Widgets", "Guide", accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showManualAddGuide("Awix Widgets");
            }
        }));
        appCard.addView(settingsRow("Reset Theme to Default", "Reset", accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ThemeStore.applyTheme(MainActivity.this, ThemeStore.THEMES[0]);
                syncStudioFromStore();
                Toast.makeText(MainActivity.this, "Default theme restored", Toast.LENGTH_SHORT).show();
                render();
            }
        }));
        this.contentContainer.addView(appCard);

        // Card 3: Widget Sync & System
        boolean pinOk = Build.VERSION.SDK_INT >= 26
                && AppWidgetManager.getInstance(this) != null
                && AppWidgetManager.getInstance(this).isRequestPinAppWidgetSupported();
        LinearLayout sysCard = settingsCard("Widget Engine", "All Free");
        sysCard.addView(settingsRow("One-Tap Home Pinning", pinOk ? "Ready" : "Manual", accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pinWidgetToHomeScreen(QrWidget.class, "UPI Payment QR");
            }
        }));
        sysCard.addView(settingsRow("Sync All Home Widgets", "Sync", accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ThemeStore.refreshAllWidgets(MainActivity.this);
                Toast.makeText(MainActivity.this, "All widgets synced", Toast.LENGTH_SHORT).show();
            }
        }));
        sysCard.addView(settingsRow("System App Settings", "Open", accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", getPackageName(), null));
                startActivity(i);
            }
        }));
        this.contentContainer.addView(sysCard);
    }

    private LinearLayout settingsCard(String title, String rightMeta) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundRect(SURFACE, 20, BORDER));
        card.setPadding(dp(16), dp(14), dp(16), dp(8));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.bottomMargin = dp(14);
        card.setLayoutParams(clp);

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setPadding(0, 0, 0, dp(8));
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(MUTED);
        t.setTextSize(13);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        hdr.addView(t);

        TextView r = new TextView(this);
        r.setText(rightMeta);
        r.setTextColor(MUTED);
        r.setTextSize(12);
        hdr.addView(r);
        card.addView(hdr);
        return card;
    }

    private LinearLayout settingsRow(String label, String pill, int accent, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(11), 0, dp(11));
        row.setOnClickListener(listener);

        TextView dot = new TextView(this);
        dot.setText("●");
        dot.setTextColor(accent);
        dot.setTextSize(10);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-2, -2);
        dlp.rightMargin = dp(12);
        dot.setLayoutParams(dlp);
        row.addView(dot);

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(15);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(tv);

        TextView badge = new TextView(this);
        badge.setText(pill);
        badge.setTextColor(Color.WHITE);
        badge.setTextSize(11);
        badge.setBackground(roundRect(SURFACE_ALT, 12, 0));
        badge.setPadding(dp(10), dp(4), dp(10), dp(4));
        row.addView(badge);
        return row;
    }

    // ==================== 4. CUSTOMIZE PAGE (PENCIL) ====================

    private void renderCustomizePage(int accent) {
        LinearLayout subRow = new LinearLayout(this);
        subRow.setOrientation(LinearLayout.HORIZONTAL);
        subRow.setPadding(0, 0, 0, dp(16));

        String[] subs = {"Themes", "Studio"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            View tab = underlineTab(subs[i], this.customSubTab == i, accent, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    customSubTab = idx;
                    render();
                }
            });
            tab.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
            subRow.addView(tab);
        }
        this.contentContainer.addView(subRow);

        if (this.customSubTab == 0) {
            renderThemesSubTab(accent);
        } else {
            renderStudioSubTab(accent);
        }
    }

    private void renderThemesSubTab(int accent) {
        int onAccent = ThemeStore.contrastOn(accent);

        TextView activeLbl = new TextView(this);
        activeLbl.setText("ACTIVE THEME");
        activeLbl.setTextColor(MUTED);
        activeLbl.setTextSize(11);
        activeLbl.setTypeface(null, Typeface.BOLD);
        this.contentContainer.addView(activeLbl);

        String activeId = ThemeStore.activeId(this);
        String activeName = "Custom Studio";
        for (ThemeStore.ThemeDef t : ThemeStore.THEMES) {
            if (t.id.equals(activeId)) {
                activeName = t.name;
                break;
            }
        }
        LinearLayout activeCard = themeRowCard(activeName, null,
                ThemeStore.accent(this), ThemeStore.widgetBg(this), ThemeStore.surface(this), ThemeStore.text(this),
                false, accent);
        LinearLayout.LayoutParams aclp = new LinearLayout.LayoutParams(-1, -2);
        aclp.topMargin = dp(8);
        aclp.bottomMargin = dp(18);
        activeCard.setLayoutParams(aclp);
        this.contentContainer.addView(activeCard);

        TextView catLbl = new TextView(this);
        catLbl.setText("CATEGORIES");
        catLbl.setTextColor(MUTED);
        catLbl.setTextSize(11);
        catLbl.setTypeface(null, Typeface.BOLD);
        this.contentContainer.addView(catLbl);

        HorizontalScrollView catScroll = new HorizontalScrollView(this);
        catScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout catRow = new LinearLayout(this);
        catRow.setOrientation(LinearLayout.HORIZONTAL);
        catRow.setPadding(0, dp(8), 0, dp(18));
        String[] cats = {"All", "Dark", "Pastel", "Vibrant"};
        for (int i = 0; i < cats.length; i++) {
            final int idx = i;
            boolean sel = i == this.themeCatIdx;
            TextView pill = pillButton(cats[i], sel ? accent : SURFACE, sel ? onAccent : MUTED);
            pill.setTextSize(13);
            pill.setPadding(dp(16), dp(8), dp(16), dp(8));
            if (!sel) {
                pill.setBackground(roundRect(SURFACE, 20, BORDER));
            }
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-2, -2);
            plp.rightMargin = dp(8);
            pill.setLayoutParams(plp);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    themeCatIdx = idx;
                    render();
                }
            });
            catRow.addView(pill);
        }
        catScroll.addView(catRow);
        this.contentContainer.addView(catScroll);

        List<ThemeStore.ThemeDef> list = new ArrayList<>();
        for (ThemeStore.ThemeDef t : ThemeStore.THEMES) {
            if (this.themeCatIdx == 0 || t.cat.equals(cats[this.themeCatIdx])) {
                list.add(t);
            }
        }

        TextView countLbl = new TextView(this);
        countLbl.setText(list.size() + " THEMES · ALL FREE");
        countLbl.setTextColor(MUTED);
        countLbl.setTextSize(11);
        countLbl.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.bottomMargin = dp(8);
        countLbl.setLayoutParams(clp);
        this.contentContainer.addView(countLbl);

        for (final ThemeStore.ThemeDef t : list) {
            boolean isSel = t.id.equals(activeId);
            LinearLayout card = themeRowCard(t.name, "FREE", t.accent, t.bg, t.surface, t.text, isSel, accent);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
            tlp.bottomMargin = dp(10);
            card.setLayoutParams(tlp);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ThemeStore.applyTheme(MainActivity.this, t);
                    syncStudioFromStore();
                    render();
                }
            });
            this.contentContainer.addView(card);
        }
    }

    private LinearLayout themeRowCard(String name, String cornerTag, int c1, int c2, int c3, int c4, boolean selected, int activeAccent) {
        FrameLayout wrap = new FrameLayout(this);
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.HORIZONTAL);
        inner.setGravity(Gravity.CENTER_VERTICAL);
        inner.setBackground(roundRect(SURFACE, 18, selected ? activeAccent : BORDER));
        inner.setPadding(dp(16), dp(16), dp(16), dp(16));

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        TextView t = new TextView(this);
        t.setText(name);
        t.setTextColor(Color.WHITE);
        t.setTextSize(16);
        t.setTypeface(null, Typeface.BOLD);
        left.addView(t);

        if (cornerTag != null) {
            TextView sub = new TextView(this);
            sub.setText(selected ? "ACTIVE · FREE" : "FREE");
            sub.setTextColor(selected ? activeAccent : MUTED);
            sub.setTextSize(11);
            left.addView(sub);
        }
        inner.addView(left);

        int[] swatches = {c1, c2, c3, c4};
        for (int s : swatches) {
            View circle = new View(this);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(s);
            gd.setStroke(dp(1), 0xFF3A3A40);
            circle.setBackground(gd);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(28), dp(28));
            slp.leftMargin = dp(6);
            circle.setLayoutParams(slp);
            inner.addView(circle);
        }

        wrap.addView(inner);
        if (cornerTag != null) {
            TextView tag = new TextView(this);
            tag.setText(cornerTag);
            tag.setTextColor(ThemeStore.contrastOn(activeAccent));
            tag.setTextSize(9);
            tag.setTypeface(null, Typeface.BOLD);
            tag.setBackground(roundRect(activeAccent, 8, 0));
            tag.setPadding(dp(8), dp(2), dp(8), dp(2));
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
            flp.setMargins(0, dp(1), dp(12), 0);
            tag.setLayoutParams(flp);
            wrap.addView(tag);
        }
        outer.addView(wrap);
        return outer;
    }

    private void renderStudioSubTab(int accent) {
        TextView pLbl = new TextView(this);
        pLbl.setText("LIVE WIDGET PREVIEW");
        pLbl.setTextColor(MUTED);
        pLbl.setTextSize(11);
        pLbl.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, -2);
        plp.bottomMargin = dp(8);
        pLbl.setLayoutParams(plp);
        this.contentContainer.addView(pLbl);

        View aiPreview = WidgetCatalog.buildPreview(this, "aibar", false,
                this.studioBg, this.studioSurface, this.studioAccent, this.studioText);
        LinearLayout.LayoutParams ailp = new LinearLayout.LayoutParams(-1, -2);
        ailp.bottomMargin = dp(10);
        aiPreview.setLayoutParams(ailp);
        this.contentContainer.addView(aiPreview);

        View clkPreview = WidgetCatalog.buildPreview(this, "clock", false,
                this.studioBg, this.studioSurface, this.studioAccent, this.studioText);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, dp(110));
        clp.bottomMargin = dp(16);
        clkPreview.setLayoutParams(clp);
        this.contentContainer.addView(clkPreview);

        this.contentContainer.addView(studioPickerRow("Accent Color", STUDIO_ACCENTS, this.studioAccent, 0));
        this.contentContainer.addView(studioPickerRow("Widget Background", STUDIO_BGS, this.studioBg, 1));
        this.contentContainer.addView(studioPickerRow("Button / Tile Surface", STUDIO_SURFACES, this.studioSurface, 2));
        this.contentContainer.addView(studioPickerRow("Main Text Color", STUDIO_TEXTS, this.studioText, 3));

        TextView applyBtn = pillButton("Apply Custom Colors to App & Widgets", this.studioAccent, ThemeStore.contrastOn(this.studioAccent));
        applyBtn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(-1, dp(48));
        alp.topMargin = dp(8);
        applyBtn.setLayoutParams(alp);
        applyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ThemeStore.applyCustom(MainActivity.this, studioAccent, studioBg, studioSurface, studioText);
                Toast.makeText(MainActivity.this, "Custom colors applied everywhere", Toast.LENGTH_SHORT).show();
                render();
            }
        });
        this.contentContainer.addView(applyBtn);
    }

    private LinearLayout studioPickerRow(String label, int[] colors, int selected, final int slot) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundRect(SURFACE, 16, BORDER));
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.bottomMargin = dp(10);
        card.setLayoutParams(clp);

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(13);
        tv.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
        tlp.bottomMargin = dp(10);
        tv.setLayoutParams(tlp);
        card.addView(tv);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (final int col : colors) {
            boolean isSel = col == selected;
            View dot = new View(this);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(col);
            gd.setStroke(dp(isSel ? 3 : 1), isSel ? Color.WHITE : 0xFF3E3E46);
            dot.setBackground(gd);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(32), dp(32));
            dlp.rightMargin = dp(8);
            dot.setLayoutParams(dlp);
            dot.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (slot == 0) studioAccent = col;
                    else if (slot == 1) studioBg = col;
                    else if (slot == 2) studioSurface = col;
                    else studioText = col;
                    render();
                }
            });
            row.addView(dot);
        }
        card.addView(row);
        return card;
    }

    // ==================== MODALS & HELPERS ====================

    private void showLiveQrModal() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        final int accent = ThemeStore.accent(this);
        final int onAccent = ThemeStore.contrastOn(accent);

        final String id = this.prefs.getString("id", "");
        final String name = this.prefs.getString("name", "Awix");
        final boolean configured = !id.isEmpty();

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setBackground(roundRect(SURFACE, 24, BORDER));
        box.setPadding(dp(18), dp(18), dp(18), dp(18));

        TextView title = new TextView(this);
        title.setText(configured ? name : "Awix");
        title.setTextColor(accent);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        box.addView(title);

        TextView sub = new TextView(this);
        sub.setText(configured ? id : "Tap below to configure your UPI ID");
        sub.setTextColor(MUTED);
        sub.setTextSize(12);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, -2);
        slp.bottomMargin = dp(12);
        sub.setLayoutParams(slp);
        box.addView(sub);

        FrameLayout qrFrame = new FrameLayout(this);
        qrFrame.setBackground(roundRect(configured ? Color.WHITE : SURFACE_ALT, 16, 0));
        qrFrame.setPadding(dp(10), dp(10), dp(10), dp(10));
        qrFrame.setLayoutParams(new LinearLayout.LayoutParams(dp(210), dp(210)));

        final ImageView qrImg = new ImageView(this);
        if (configured) {
            final String link = Upi.link(id, name, this.liveQrAmount);
            qrImg.setImageBitmap(QrWidget.bitmap(link));
            qrFrame.addView(qrImg, new FrameLayout.LayoutParams(-1, -1));
        } else {
            TextView ph = new TextView(this);
            ph.setText("Tap to configure");
            ph.setTextColor(accent);
            ph.setTextSize(16);
            ph.setTypeface(null, Typeface.BOLD);
            ph.setGravity(Gravity.CENTER);
            qrFrame.addView(ph, new FrameLayout.LayoutParams(-1, -1));
            qrFrame.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    showSetupDialog();
                }
            });
        }
        box.addView(qrFrame);

        if (configured) {
            LinearLayout amtRow = new LinearLayout(this);
            amtRow.setOrientation(LinearLayout.HORIZONTAL);
            amtRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams arlp = new LinearLayout.LayoutParams(-1, -2);
            arlp.topMargin = dp(12);
            amtRow.setLayoutParams(arlp);

            final EditText amtInput = styledInput("Amount (optional)", 8194, 10);
            amtInput.setText(this.liveQrAmount);
            LinearLayout.LayoutParams ailp = new LinearLayout.LayoutParams(0, -2, 1f);
            ailp.rightMargin = dp(8);
            amtInput.setLayoutParams(ailp);
            amtRow.addView(amtInput);

            TextView applyBtn = pillButton("Apply", accent, onAccent);
            applyBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String val = amtInput.getText().toString().trim();
                    if (val.isEmpty() || Upi.validAmount(val)) {
                        liveQrAmount = val;
                        qrImg.setImageBitmap(QrWidget.bitmap(Upi.link(id, name, liveQrAmount)));
                    } else {
                        Toast.makeText(MainActivity.this, "Enter a valid amount", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            amtRow.addView(applyBtn);
            box.addView(amtRow);

            TextView copyBtn = pillButton("Copy UPI Link", SURFACE_ALT, Color.WHITE);
            copyBtn.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(-1, dp(44));
            cblp.topMargin = dp(12);
            copyBtn.setLayoutParams(cblp);
            copyBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("UPI Link",
                                Upi.link(id, name, liveQrAmount)));
                        Toast.makeText(MainActivity.this, "UPI link copied", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            box.addView(copyBtn);
        } else {
            TextView cfgBtn = pillButton("Configure UPI", accent, onAccent);
            cfgBtn.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams cflp = new LinearLayout.LayoutParams(-1, dp(44));
            cflp.topMargin = dp(14);
            cfgBtn.setLayoutParams(cflp);
            cfgBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    showSetupDialog();
                }
            });
            box.addView(cfgBtn);
        }

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(dp(320), -2);
        }
        dialog.show();
    }

    private void showSetupDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        int accent = ThemeStore.accent(this);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(SURFACE, 22, BORDER));
        box.setPadding(dp(20), dp(20), dp(20), dp(20));

        TextView title = new TextView(this);
        title.setText("UPI Setup");
        title.setTextColor(Color.WHITE);
        title.setTextSize(19);
        title.setTypeface(null, Typeface.BOLD);
        box.addView(title);

        final EditText idInput = styledInput("UPI ID (name@bank)", 33, 80);
        idInput.setText(this.prefs.getString("id", ""));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(-1, -2);
        ilp.topMargin = dp(12);
        idInput.setLayoutParams(ilp);
        box.addView(idInput);

        final EditText nameInput = styledInput("Name", 1, 30);
        nameInput.setText(this.prefs.getString("name", "Awix"));
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-1, -2);
        nlp.topMargin = dp(10);
        nameInput.setLayoutParams(nlp);
        box.addView(nameInput);

        Button saveBtn = new Button(this);
        saveBtn.setText("SAVE");
        saveBtn.setTextColor(ThemeStore.contrastOn(accent));
        saveBtn.setTypeface(null, Typeface.BOLD);
        saveBtn.setBackground(roundRect(accent, 22, 0));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, dp(46));
        slp.topMargin = dp(16);
        saveBtn.setLayoutParams(slp);
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String vpa = idInput.getText().toString().trim();
                String nm = nameInput.getText().toString().trim();
                if (!Upi.validId(vpa)) {
                    idInput.setError("Enter a valid UPI ID, e.g. name@bank");
                    idInput.requestFocus();
                    return;
                }
                prefs.edit()
                        .putString("id", vpa)
                        .putString("name", nm.isEmpty() ? "Awix" : nm)
                        .remove("draft")
                        .apply();
                ThemeStore.refreshAllWidgets(MainActivity.this);
                Toast.makeText(MainActivity.this, "Saved", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                render();
            }
        });
        box.addView(saveBtn);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(dp(320), -2);
        }
        dialog.show();
    }

    private void pinWidgetToHomeScreen(Class<?> providerClass, String widgetName) {
        if (Build.VERSION.SDK_INT >= 26) {
            AppWidgetManager awm = AppWidgetManager.getInstance(this);
            if (awm != null && awm.isRequestPinAppWidgetSupported()) {
                ComponentName provider = new ComponentName(this, providerClass);
                if (awm.requestPinAppWidget(provider, null, null)) {
                    return;
                }
            }
        }
        showManualAddGuide(widgetName);
    }

    private void showWhatsNewDialog(String ver) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        int accent = ThemeStore.accent(this);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(SURFACE, 22, BORDER));
        box.setPadding(dp(20), dp(20), dp(20), dp(20));

        TextView title = new TextView(this);
        title.setText("Awix " + ver);
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        box.addView(title);

        TextView body = new TextView(this);
        body.setText("• 7 Live Home-Screen Widgets (AI Bar, AI Folder, AI Dock 5, UPI Pay Keypad, Personal QR, Clock Hybrid, Habit Streak)\n• Dynamic Themes & Color Studio syncing app + widgets\n• Procedural HD Wallpapers (Home / Lock / Both)\n• Automatic GitHub OTA Updater (1-tap updates)");
        body.setTextColor(MUTED);
        body.setTextSize(13);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = dp(10);
        body.setLayoutParams(blp);
        box.addView(body);

        TextView okBtn = pillButton("Close", accent, ThemeStore.contrastOn(accent));
        okBtn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(-1, dp(44));
        olp.topMargin = dp(16);
        okBtn.setLayoutParams(olp);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        box.addView(okBtn);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(dp(320), -2);
        }
        dialog.show();
    }

    private void showManualAddGuide(String widgetName) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        int accent = ThemeStore.accent(this);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(roundRect(SURFACE, 22, BORDER));
        box.setPadding(dp(20), dp(20), dp(20), dp(20));

        TextView title = new TextView(this);
        title.setText("Add Widget to Home");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        box.addView(title);

        TextView body = new TextView(this);
        body.setText("1. Long-press an empty spot on your Home Screen\n2. Tap Widgets\n3. Find Awix and drag '" + widgetName + "' onto your screen");
        body.setTextColor(MUTED);
        body.setTextSize(14);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = dp(10);
        body.setLayoutParams(blp);
        box.addView(body);

        TextView okBtn = pillButton("Got it", accent, ThemeStore.contrastOn(accent));
        okBtn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(-1, dp(44));
        olp.topMargin = dp(16);
        okBtn.setLayoutParams(olp);
        okBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        box.addView(okBtn);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(dp(320), -2);
        }
        dialog.show();
    }

    private LinearLayout underlineTab(String label, boolean selected, int accent, View.OnClickListener listener) {
        LinearLayout tab = new LinearLayout(this);
        tab.setOrientation(LinearLayout.VERTICAL);
        tab.setGravity(Gravity.CENTER_HORIZONTAL);
        tab.setPadding(dp(12), dp(6), dp(12), dp(2));

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(selected ? Color.WHITE : MUTED);
        tv.setTextSize(14);
        tv.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
        tab.addView(tv);

        View line = new View(this);
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(dp(44), dp(2));
        ulp.topMargin = dp(6);
        line.setLayoutParams(ulp);
        line.setBackgroundColor(selected ? accent : Color.TRANSPARENT);
        tab.addView(line);
        tab.setOnClickListener(listener);
        return tab;
    }

    private LinearLayout emptyCard(String msgText) {
        LinearLayout empty = new LinearLayout(this);
        empty.setOrientation(LinearLayout.VERTICAL);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(24), dp(36), dp(24), dp(36));
        empty.setBackground(roundRect(SURFACE, 18, BORDER));
        TextView msg = new TextView(this);
        msg.setText(msgText);
        msg.setTextColor(MUTED);
        msg.setTextSize(14);
        msg.setGravity(Gravity.CENTER);
        empty.addView(msg);
        return empty;
    }

    private EditText styledInput(String hint, int inputType, int maxLen) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setHintTextColor(MUTED);
        et.setTextColor(Color.WHITE);
        et.setTextSize(15);
        et.setInputType(inputType);
        et.setSingleLine(true);
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLen)});
        et.setPadding(dp(14), dp(12), dp(14), dp(12));
        et.setBackground(roundRect(SURFACE_ALT, 12, 0));
        return et;
    }

    private TextView pillButton(String text, int bgColor, int textColor) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(textColor);
        tv.setTextSize(14);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setPadding(dp(16), dp(10), dp(16), dp(10));
        tv.setBackground(roundRect(bgColor, 22, 0));
        return tv;
    }

    private GradientDrawable roundRect(int color, int radiusDp, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) {
            d.setStroke(dp(1), strokeColor);
        }
        return d;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
