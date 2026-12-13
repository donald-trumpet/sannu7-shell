package com.sannu7.harness;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    static final String NL = String.valueOf((char) 10);
    TextView logView;
    File rulesDir;
    File extDir;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        File base = getExternalFilesDir(null);
        if (base == null) base = getFilesDir();
        rulesDir = new File(base, "rules");
        extDir = new File(base, "extensions");
        seedExamples();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
        TextView title = new TextView(this);
        title.setText("Sannu7 editable shell");
        title.setTextSize(22);
        root.addView(title);
        TextView sub = new TextView(this);
        sub.setText("Edit rule files, tap Apply. No rebuild. Rules folder: " + rulesDir.getAbsolutePath());
        root.addView(sub);
        root.addView(btn("Apply rules (1 second)", v -> runBg(() -> RuleEngine.applyRules(ctx()))));
        root.addView(btn("Run extension zips", v -> runBg(() -> RuleEngine.runExtensions(ctx()))));
        root.addView(btn("Install APKs in folder", v -> runBg(() -> RuleEngine.installApksInFolder(ctx()))));
        root.addView(btn("Copy rules path", v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("rules", rulesDir.getAbsolutePath()));
            toast("Rules path copied");
        }));
        logView = new TextView(this);
        logView.setMovementMethod(new ScrollingMovementMethod());
        ScrollView sc = new ScrollView(this);
        sc.addView(logView);
        root.addView(sc, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);
        log("Ready. Rules: " + countFiles(rulesDir, ".txt") + " txt, Extensions: " + countFiles(extDir, ".zip") + " zip");
        handleIntent(getIntent());
    }

    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        handleIntent(i);
    }

    void handleIntent(Intent i) {
        if (i == null) return;
        int st = i.getIntExtra(PackageInstaller.EXTRA_STATUS, -999);
        if (st != -999) {
            String msg = i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
            log("APK install status=" + st + (msg == null ? "" : " " + msg));
        }
    }

    RuleEngine.Ctx ctx() {
        return new RuleEngine.Ctx(this, rulesDir, extDir, getFilesDir(), this::log);
    }

    Button btn(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        int m = (int) (6 * getResources().getDisplayMetrics().density);
        lp.setMargins(0, m, 0, m);
        b.setLayoutParams(lp);
        return b;
    }

    void runBg(Runnable r) {
        new Thread(r).start();
    }

    public void log(String s) {
        runOnUiThread(() -> {
            if (logView == null) return;
            String t = s + NL + logView.getText().toString();
            if (t.length() > 6000) t = t.substring(0, 6000);
            logView.setText(t);
        });
    }

    void toast(String s) {
        runOnUiThread(() -> Toast.makeText(this, s, Toast.LENGTH_SHORT).show());
    }

    int countFiles(File d, String suffix) {
        File[] f = d.listFiles();
        if (f == null) return 0;
        int n = 0;
        for (File x : f) {
            if (x.isFile() && x.getName().toLowerCase().endsWith(suffix)) n++;
        }
        return n;
    }

    void seedExamples() {
        try {
            rulesDir.mkdirs();
            extDir.mkdirs();
            File rules = new File(rulesDir, "sannu7.txt");
            if (!rules.exists()) {
                String r = "# sannu7 rules - edit this file, tap Apply, done in 1 second. No rebuild." + NL
                        + "# Lines starting with # are comments." + NL
                        + "toast Sannu7 rules applied live" + NL
                        + "notify Sannu7: rules applied" + NL
                        + "# sh echo hello-from-sannu7 > sannu7-hello.txt" + NL
                        + "# launch com.android.settings" + NL
                        + "# open https://example.com" + NL
                        + "# setting global always_finish_activities 0" + NL
                        + "# acc back" + NL;
                writeText(rules, r);
            }
            File readme = new File(extDir, "README.txt");
            if (!readme.exists()) {
                writeText(readme,
                        "Drop extension ZIPs here. Zip contains main.sh (run on tap) and/or .apk files (installed on tap)." + NL
                        + "Drop .apk files here and tap Install APKs in folder." + NL);
            }
        } catch (Exception ignored) {
        }
    }

    static void writeText(File f, String s) throws Exception {
        FileOutputStream o = new FileOutputStream(f);
        o.write(s.getBytes(StandardCharsets.UTF_8));
        o.close();
    }
}
