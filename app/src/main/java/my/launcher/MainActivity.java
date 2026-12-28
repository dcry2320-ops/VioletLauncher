package my.launcher;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.widget.*;
import java.io.File;

public class MainActivity extends Activity {
    static final String GAME = "com.mojang.minecraftpe";
    static final int ADDON = 1, APK = 2;
    final Handler handler = new Handler(Looper.getMainLooper());
    TextView info, monitor;
    LinearLayout root;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 96, 48, 48);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#160B2E"));
        scroll.addView(root);
        setContentView(scroll);

        text("Violet Launcher", 28);
        info = text("", 15);
        button("Играть", () -> {
            Intent i = getPackageManager().getLaunchIntentForPackage(GAME);
            if (i == null) toast("Minecraft не установлен");
            else startActivity(i);
        });
        button("Установить аддон или мир", () -> pick(ADDON));
        button("Установить версию из APK", () -> pick(APK));
        button("Очистить кэш лаунчера", () -> {
            delete(getCacheDir());
            toast("Кэш лаунчера очищен");
        });
        monitor = text("", 15);
    }

    @Override protected void onResume() {
        super.onResume();
        String version;
        try { version = getPackageManager().getPackageInfo(GAME, 0).versionName; }
        catch (Exception e) { version = "не установлена"; }
        info.setText("Версия игры: " + version + "\nАрхитектуры устройства: "
                + String.join(", ", Build.SUPPORTED_ABIS));
        tick.run();
    }

    @Override protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
    }

    final Runnable tick = new Runnable() {
        public void run() {
            ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
            getSystemService(ActivityManager.class).getMemoryInfo(m);
            Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            int t = battery == null ? 0 : battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            monitor.setText("Свободно ОЗУ: " + m.availMem / 1048576 + " из " + m.totalMem / 1048576
                    + " МБ\nТемпература батареи: " + t / 10f + " °C");
            handler.postDelayed(this, 2000);
        }
    };

    void pick(int code) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        startActivityForResult(i, code);
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        if (result != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(uri, code == APK
                ? "application/vnd.android.package-archive" : "application/octet-stream");
        if (code == ADDON) i.setPackage(GAME);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try { startActivity(i); }
        catch (Exception e) { toast("Не удалось открыть файл"); }
    }

    TextView text(String s, int size) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setTextColor(Color.parseColor("#E9DDFF"));
        v.setPadding(0, 16, 0, 24);
        root.addView(v);
        return v;
    }

    void button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.parseColor("#5B21B6"));
        shape.setCornerRadius(24);
        b.setBackground(shape);
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 12, 0, 12);
        root.addView(b, p);
    }

    void delete(File f) {
        File[] children = f.listFiles();
        if (children != null) for (File c : children) { delete(c); c.delete(); }
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
