package com.vyasos.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private LinearLayout root, grid;
    private boolean dark = false;
    private final int blue = Color.rgb(35, 112, 230);
    private final ArrayList<ResolveInfo> apps = new ArrayList<>();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildHome();
    }

    private int bg() { return dark ? Color.rgb(20, 22, 28) : Color.rgb(239, 243, 250); }
    private int fg() { return dark ? Color.WHITE : Color.rgb(28, 34, 45); }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(fg());
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 24, 18, 18);
        root.setBackgroundColor(bg());

        TextView status = text("VyasOS                                      ●  Wi-Fi  ▰", 12, true);
        root.addView(status);

        TextView clock = text("9:41", 48, false);
        clock.setGravity(Gravity.CENTER);
        root.addView(clock);
        TextView date = text("Thursday, December 10", 16, false);
        date.setGravity(Gravity.CENTER);
        root.addView(date);

        TextView search = text("⌕   Search apps", 16, false);
        search.setPadding(16, 13, 16, 13);
        search.setBackground(rounded(dark ? 0xFF303642 : Color.WHITE, 28));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, 22, 0, 16);
        root.addView(search, sp);
        search.setOnClickListener(v -> showSearch());

        TextView centre = text("Control Centre  ›", 14, true);
        centre.setPadding(14, 12, 14, 12);
        centre.setBackground(rounded(dark ? 0xFF303642 : Color.WHITE, 18));
        root.addView(centre);
        centre.setOnClickListener(v -> showControlCentre());

        TextView heading = text("Apps", 18, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.setMargins(2, 18, 0, 8);
        root.addView(heading, hp);

        ScrollView scroll = new ScrollView(this);
        grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        loadApps();

        TextView dock = text("  Phone        Messages        Browser        Camera  ", 14, true);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(8, 17, 8, 17);
        dock.setBackground(rounded(dark ? 0xFF303642 : 0xFFE1E8F4, 26));
        root.addView(dock);
        setContentView(root);
    }

    private void loadApps() {
        apps.clear();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found = getPackageManager().queryIntentActivities(intent, 0);
        Collections.sort(found, new Comparator<ResolveInfo>() {
            @Override public int compare(ResolveInfo a, ResolveInfo b) {
                return a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(
                    b.loadLabel(getPackageManager()).toString());
            }
        });
        apps.addAll(found);
        grid.removeAllViews();
        int columns = 3;
        for (int i = 0; i < apps.size(); i += columns) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER);
            for (int j = i; j < Math.min(i + columns, apps.size()); j++) {
                final ResolveInfo info = apps.get(j);
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER);
                cell.setPadding(5, 12, 5, 12);
                ImageView icon = new ImageView(this);
                try { icon.setImageDrawable(info.loadIcon(getPackageManager())); } catch (Exception ignored) {}
                cell.addView(icon, new LinearLayout.LayoutParams(54, 54));
                TextView name = text(info.loadLabel(getPackageManager()).toString(), 11, false);
                name.setGravity(Gravity.CENTER);
                name.setMaxLines(2);
                cell.addView(name);
                cell.setOnClickListener(v -> launch(info));
                row.addView(cell, new LinearLayout.LayoutParams(0, -2, 1));
            }
            grid.addView(row);
        }
    }

    private void launch(ResolveInfo info) {
        Intent launch = new Intent(Intent.ACTION_MAIN);
        launch.addCategory(Intent.CATEGORY_LAUNCHER);
        launch.setClassName(info.activityInfo.packageName, info.activityInfo.name);
        try { startActivity(launch); } catch (Exception ignored) {}
    }

    private void showSearch() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Type an app name");
        new AlertDialog.Builder(this).setTitle("Search apps").setView(input)
            .setPositiveButton("Search", (d, w) -> {
                String q = input.getText().toString().trim().toLowerCase();
                ArrayList<String> matches = new ArrayList<>();
                ArrayList<ResolveInfo> matchedApps = new ArrayList<>();
                for (ResolveInfo app : apps) {
                    String label = app.loadLabel(getPackageManager()).toString();
                    if (label.toLowerCase().contains(q)) {
                        matches.add(label); matchedApps.add(app);
                    }
                }
                if (matchedApps.size() == 1) launch(matchedApps.get(0));
                else new AlertDialog.Builder(this).setTitle("Matching apps")
                    .setItems(matches.toArray(new String[0]), (dialog, which) -> launch(matchedApps.get(which)))
                    .setNegativeButton("Close", null).show();
            }).setNegativeButton("Cancel", null).show();
    }

    private void showControlCentre() {
        String[] options = {"Wi-Fi and network settings", "Bluetooth settings", "Display settings",
                            "Sound settings", "Toggle VyasOS dark mode"};
        new AlertDialog.Builder(this).setTitle("VyasOS Control Centre")
            .setItems(options, (dialog, which) -> {
                if (which == 4) { dark = !dark; buildHome(); return; }
                String action;
                switch (which) {
                    case 0: action = "android.settings.WIFI_SETTINGS"; break;
                    case 1: action = "android.settings.BLUETOOTH_SETTINGS"; break;
                    case 2: action = "android.settings.DISPLAY_SETTINGS"; break;
                    default: action = "android.settings.SOUND_SETTINGS";
                }
                try { startActivity(new Intent(action)); } catch (Exception ignored) {}
            }).setNegativeButton("Close", null).show();
    }
}
