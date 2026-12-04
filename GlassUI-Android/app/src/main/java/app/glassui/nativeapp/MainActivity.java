package app.glassui.nativeapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** A small native launcher shell; unlike the web preview, app tiles launch installed apps. */
public class MainActivity extends Activity {
    private static final String PREFS = "glassui_native";
    private static final String KEY_ACCENT = "accent";
    private static final String KEY_THEME = "theme";
    private static final String KEY_GLASS = "glassOpacity";
    private static final String KEY_BLUR = "wallpaperBlur";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView clockView;
    private TextView dateView;
    private GridLayout appGrid;
    private LinearLayout rootColumn;
    private SharedPreferences prefs;
    private int accent = Color.rgb(247, 178, 178);
    private int glassOpacity = 38;
    private int wallpaperBlur = 18;

    private final Runnable clockTick = new Runnable() {
        @Override public void run() {
            if (clockView != null) {
                Date now = new Date();
                clockView.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(now));
                dateView.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now));
            }
            handler.postDelayed(this, 30_000);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.rgb(18, 14, 23));
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        loadLook();
        applyWallpaperBlur();
        buildScreen();
    }

    @Override protected void onResume() {
        super.onResume();
        loadLook();
        if (rootColumn != null) applyAccent();
        if (appGrid != null) populateApps();
        handler.removeCallbacks(clockTick);
        handler.post(clockTick);
    }

    @Override protected void onPause() {
        handler.removeCallbacks(clockTick);
        super.onPause();
    }

    private void loadLook() {
        accent = prefs.getInt(KEY_ACCENT, Color.rgb(247, 178, 178));
        glassOpacity = prefs.getInt(KEY_GLASS, 38);
        wallpaperBlur = prefs.getInt(KEY_BLUR, 18);
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.TRANSPARENT);
        rootColumn = new LinearLayout(this);
        rootColumn.setOrientation(LinearLayout.VERTICAL);
        rootColumn.setPadding(dp(22), dp(22), dp(22), dp(28));
        scroll.addView(rootColumn);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("GLASSUI", 13, Color.WHITE, true);
        brand.setLetterSpacing(.18f);
        top.addView(brand, new LinearLayout.LayoutParams(0, dp(44), 1));
        TextView settings = text("⚙", 23, Color.WHITE, false);
        settings.setGravity(Gravity.CENTER);
        settings.setContentDescription("Customize GlassUI");
        settings.setBackground(glassShape(0.30f, 22));
        top.addView(settings, new LinearLayout.LayoutParams(dp(46), dp(44)));
        settings.setOnClickListener(v -> showCustomizeDialog());
        rootColumn.addView(top);

        clockView = text("00:00", 66, Color.WHITE, true);
        clockView.setLetterSpacing(-.055f);
        LinearLayout.LayoutParams clockParams = new LinearLayout.LayoutParams(-1, -2);
        clockParams.topMargin = dp(26);
        rootColumn.addView(clockView, clockParams);
        dateView = text("", 16, 0xE6FFFFFF, false);
        LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(-1, -2);
        dateParams.topMargin = dp(3);
        rootColumn.addView(dateView, dateParams);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(18), dp(16), dp(18), dp(16));
        hero.setBackground(glassShape(.22f, 24));
        TextView hello = text("Your space, your style", 18, Color.WHITE, true);
        hero.addView(hello);
        TextView hint = text("A glass-inspired home screen for your apps", 13, 0xD9FFFFFF, false);
        LinearLayout.LayoutParams hintP = new LinearLayout.LayoutParams(-1, -2);
        hintP.topMargin = dp(5);
        hero.addView(hint, hintP);
        LinearLayout.LayoutParams heroP = new LinearLayout.LayoutParams(-1, -2);
        heroP.topMargin = dp(24);
        rootColumn.addView(hero, heroP);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        Button wallpaper = actionButton("Set live wallpaper");
        Button customize = actionButton("Customize");
        LinearLayout.LayoutParams actionP = new LinearLayout.LayoutParams(0, dp(48), 1);
        actionP.topMargin = dp(12);
        actionP.rightMargin = dp(8);
        actions.addView(wallpaper, actionP);
        LinearLayout.LayoutParams actionP2 = new LinearLayout.LayoutParams(0, dp(48), 1);
        actionP2.topMargin = dp(12);
        actions.addView(customize, actionP2);
        wallpaper.setOnClickListener(v -> openWallpaperPicker());
        customize.setOnClickListener(v -> showCustomizeDialog());
        rootColumn.addView(actions);

        TextView appsTitle = text("Your apps", 19, Color.WHITE, true);
        LinearLayout.LayoutParams titleP = new LinearLayout.LayoutParams(-1, -2);
        titleP.topMargin = dp(28);
        titleP.bottomMargin = dp(12);
        rootColumn.addView(appsTitle, titleP);

        appGrid = new GridLayout(this);
        appGrid.setColumnCount(columnsForWidth());
        rootColumn.addView(appGrid, new LinearLayout.LayoutParams(-1, -2));
        populateApps();
        setContentView(scroll);
        applyAccent();
    }

    private int columnsForWidth() {
        float widthDp = getResources().getDisplayMetrics().widthPixels / getResources().getDisplayMetrics().density;
        return Math.max(3, Math.min(6, (int) (widthDp / 88f)));
    }

    private void populateApps() {
        if (appGrid == null) return;
        appGrid.removeAllViews();
        int columns = columnsForWidth();
        appGrid.setColumnCount(columns);
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager pm = getPackageManager();
        List<ResolveInfo> apps = new ArrayList<>(pm.queryIntentActivities(query, 0));
        apps.sort((a, b) -> String.CASE_INSENSITIVE_ORDER.compare(
                String.valueOf(a.loadLabel(pm)), String.valueOf(b.loadLabel(pm))));

        int screenWidthDp = Math.round(getResources().getDisplayMetrics().widthPixels
                / getResources().getDisplayMetrics().density);
        int cellWidth = dp((screenWidthDp - 44) / columns);
        for (ResolveInfo info : apps) {
            if (getPackageName().equals(info.activityInfo.packageName)) continue;
            String label = String.valueOf(info.loadLabel(pm));
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(5), dp(8), dp(5), dp(8));
            ImageView icon = new ImageView(this);
            icon.setImageDrawable(info.loadIcon(pm));
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams iconP = new LinearLayout.LayoutParams(dp(48), dp(48));
            cell.addView(icon, iconP);
            TextView name = text(label, 11, Color.WHITE, false);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(1);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams nameP = new LinearLayout.LayoutParams(-1, -2);
            nameP.topMargin = dp(5);
            cell.addView(name, nameP);
            cell.setBackground(glassShape(.16f, 19));
            GridLayout.LayoutParams gp = new GridLayout.LayoutParams();
            gp.width = cellWidth - dp(8);
            gp.height = dp(94);
            gp.setMargins(dp(4), dp(4), dp(4), dp(4));
            cell.setLayoutParams(gp);
            cell.setOnClickListener(v -> {
                try {
                    Intent launch = pm.getLaunchIntentForPackage(info.activityInfo.packageName);
                    if (launch != null) startActivity(launch);
                } catch (Exception ex) {
                    Toast.makeText(this, "That app could not be opened.", Toast.LENGTH_SHORT).show();
                }
            });
            appGrid.addView(cell);
        }
    }

    private void showCustomizeDialog() {
        String[] themes = {"Dusk rose", "Ocean", "Forest", "Lavender", "Pearl"};
        int selected = prefs.getInt(KEY_THEME, 0);
        new AlertDialog.Builder(this)
                .setTitle("Choose a glass tint")
                .setSingleChoiceItems(themes, selected, (dialog, which) -> {
                    int[] colors = {
                            Color.rgb(247, 178, 178), Color.rgb(120, 199, 245),
                            Color.rgb(139, 209, 124), Color.rgb(212, 184, 255), Color.WHITE
                    };
                    prefs.edit().putInt(KEY_THEME, which).putInt(KEY_ACCENT, colors[which]).apply();
                    accent = colors[which];
                    dialog.dismiss();
                    buildScreen();
                })
                .setNegativeButton("Wallpaper blur", (dialog, which) -> showBlurDialog())
                .setNeutralButton("Glass opacity", (dialog, which) -> showOpacityDialog())
                .setPositiveButton("Done", (dialog, which) -> buildScreen())
                .show();
    }

    private void showOpacityDialog() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(8), dp(20), dp(4));
        TextView caption = text("Glass opacity", 14, Color.WHITE, true);
        content.addView(caption);
        SeekBar strength = new SeekBar(this);
        strength.setMax(70);
        strength.setProgress(glassOpacity - 10);
        content.addView(strength);
        TextView value = text(glassOpacity + "%", 12, 0xCCFFFFFF, false);
        content.addView(value);
        strength.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                glassOpacity = progress + 10;
                value.setText(glassOpacity + "%");
                if (fromUser) prefs.edit().putInt(KEY_GLASS, glassOpacity).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        new AlertDialog.Builder(this)
                .setTitle("Glass opacity")
                .setView(content)
                .setPositiveButton("Done", (dialog, which) -> buildScreen())
                .show();
    }

    private void showBlurDialog() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(8), dp(20), dp(4));
        TextView caption = text(Build.VERSION.SDK_INT >= 31
                ? "Blur behind the home screen" : "Wallpaper blur needs Android 12 or newer",
                14, Color.WHITE, true);
        content.addView(caption);
        SeekBar slider = new SeekBar(this);
        slider.setMax(40);
        slider.setProgress(wallpaperBlur);
        slider.setEnabled(Build.VERSION.SDK_INT >= 31);
        content.addView(slider);
        TextView value = text(wallpaperBlur + " dp", 12, 0xCCFFFFFF, false);
        content.addView(value);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                wallpaperBlur = progress;
                value.setText(progress + " dp");
                if (fromUser) {
                    prefs.edit().putInt(KEY_BLUR, progress).apply();
                    applyWallpaperBlur();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        new AlertDialog.Builder(this)
                .setTitle("Wallpaper blur")
                .setView(content)
                .setPositiveButton("Done", (dialog, which) -> buildScreen())
                .show();
    }

    private void openWallpaperPicker() {
        Intent intent = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
        intent.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                new ComponentName(this, GlassWallpaperService.class));
        try {
            startActivity(intent);
        } catch (Exception e) {
            try {
                startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER));
            } catch (Exception ignored) {
                Toast.makeText(this, "This phone does not offer the live wallpaper picker.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private Button actionButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(12);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackground(glassShape(.34f, 18));
        return b;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return t;
    }

    private GradientDrawable glassShape(float opacity, int radiusDp) {
        int alpha = Math.max(0, Math.min(255, Math.round(opacity * (0.45f + glassOpacity / 100f) * 255)));
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.argb(alpha, 255, 255, 255), Color.argb(alpha / 2, 255, 255, 255)});
        d.setCornerRadius(dp(radiusDp));
        d.setStroke(dp(1), (0x55 << 24) | (accent & 0x00FFFFFF));
        return d;
    }

    private void applyAccent() {
        if (rootColumn == null) return;
        if (clockView != null) clockView.setTextColor(accent);
        rootColumn.setBackgroundColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.rgb(18, 14, 23));
    }

    private void applyWallpaperBlur() {
        if (Build.VERSION.SDK_INT >= 31) {
            getWindow().setBackgroundBlurRadius(dp(wallpaperBlur));
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
