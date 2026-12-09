package id.amangali.signal10g;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "signal_prefs";
    private static final String ACTION_UPDATE_CONFIG = "id.amangali.signal10g.ACTION_UPDATE_CONFIG";

    private static final String KEY_LABEL = "custom_signal_text";
    private static final String KEY_SIZE = "custom_signal_size";
    private static final String KEY_COLOR = "custom_signal_color";
    private static final String KEY_STYLE = "custom_signal_style";
    private static final String KEY_HIDE_VOLTE = "hide_volte_icon";

    private static final String KEY_NET_ENABLE = "net_speed_enable";
    private static final String KEY_NET_SIZE = "net_speed_size";
    private static final String KEY_NET_HIDE_IDLE = "net_speed_hide_idle";

    @SuppressWarnings("deprecation")
    private SharedPreferences getPrefs() {
        try {
            return getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE);
        } catch (SecurityException e) {
            return getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    private void notifyLiveUpdate() {
        Intent intent = new Intent(ACTION_UPDATE_CONFIG);
        intent.setPackage("com.android.systemui");
        sendBroadcast(intent);
    }

    private TextView makeSectionHeader(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#81C784"));
        tv.setTextSize(16f);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setPadding(0, 32, 0, 12);
        return tv;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getPrefs();
        String current = prefs.getString(KEY_LABEL, "10G");
        int currentSize = prefs.getInt(KEY_SIZE, 105);
        String currentColor = prefs.getString(KEY_COLOR, "#FFFFFF");
        int currentStyle = prefs.getInt(KEY_STYLE, 0);
        boolean hideVolte = prefs.getBoolean(KEY_HIDE_VOLTE, false);

        boolean netEnable = prefs.getBoolean(KEY_NET_ENABLE, true);
        int netSize = prefs.getInt(KEY_NET_SIZE, 12);
        boolean netHideIdle = prefs.getBoolean(KEY_NET_HIDE_IDLE, false);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#121212"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 56, 48, 56);

        TextView title = new TextView(this);
        title.setText("Signal & StatusBar Customizer v2");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22f);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView authorBadge = new TextView(this);
        authorBadge.setText("Official Build by fisbot_69 • Live Apply Active");
        authorBadge.setTextColor(Color.parseColor("#4CAF50"));
        authorBadge.setTextSize(13f);
        authorBadge.setTypeface(null, Typeface.BOLD);
        authorBadge.setPadding(0, 4, 0, 12);
        root.addView(authorBadge);

        TextView status = new TextView(this);
        status.setText("Aktif: " + current + " (" + currentSize + "%) | Warna: " + currentColor);
        status.setTextColor(Color.parseColor("#B0B0B0"));
        status.setTextSize(13f);
        status.setPadding(0, 0, 0, 16);
        root.addView(status);

        // ================= BAGIAN 1: TEKS & UKURAN SINYAL =================
        root.addView(makeSectionHeader("1. Kustomisasi Ikon Sinyal"));

        EditText input = new EditText(this);
        input.setText(current);
        input.setHint("Teks jaringan (misal: 5G+, 6G, 10G)");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setBackgroundColor(Color.parseColor("#1E1E1E"));
        input.setPadding(32, 24, 32, 24);
        root.addView(input);

        TextView sizeLabel = new TextView(this);
        sizeLabel.setText("Ukuran Teks Sinyal: " + currentSize + "%");
        sizeLabel.setTextColor(Color.WHITE);
        sizeLabel.setTextSize(14f);
        sizeLabel.setPadding(0, 20, 0, 8);
        root.addView(sizeLabel);

        SeekBar sizeSeek = new SeekBar(this);
        sizeSeek.setMax(110);
        sizeSeek.setProgress(Math.max(0, Math.min(110, currentSize - 50)));
        root.addView(sizeSeek);

        // Input Warna Hex
        TextView colorLabel = new TextView(this);
        colorLabel.setText("Warna Teks Sinyal (Hex, contoh #FFFFFF / #FFD700):");
        colorLabel.setTextColor(Color.WHITE);
        colorLabel.setTextSize(14f);
        colorLabel.setPadding(0, 20, 0, 8);
        root.addView(colorLabel);

        EditText colorInput = new EditText(this);
        colorInput.setText(currentColor);
        colorInput.setHint("#FFFFFF");
        colorInput.setTextColor(Color.WHITE);
        colorInput.setHintTextColor(Color.GRAY);
        colorInput.setBackgroundColor(Color.parseColor("#1E1E1E"));
        colorInput.setPadding(32, 22, 32, 22);
        root.addView(colorInput);

        // Tombol Preset Warna Cepat
        LinearLayout colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        colorRow.setPadding(0, 12, 0, 12);
        String[][] colorPresets = {
                {"Putih", "#FFFFFF"},
                {"Emas", "#FFD700"},
                {"Hijau", "#00E676"},
                {"Cyan", "#00E5FF"},
                {"Merah", "#FF5252"}
        };
        for (String[] cp : colorPresets) {
            Button cb = new Button(this);
            cb.setText(cp[0]);
            cb.setTextSize(11f);
            cb.setTextColor(Color.parseColor(cp[1]));
            cb.setBackgroundColor(Color.parseColor("#262626"));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(4, 0, 4, 0);
            cb.setLayoutParams(lp);
            cb.setOnClickListener(v -> {
                colorInput.setText(cp[1]);
                prefs.edit().putString(KEY_COLOR, cp[1]).apply();
                notifyLiveUpdate();
                Toast.makeText(this, "Warna: " + cp[0], Toast.LENGTH_SHORT).show();
            });
            colorRow.addView(cb);
        }
        root.addView(colorRow);

        // Pilihan Gaya Font
        final int[] selectedStyle = {currentStyle};
        Button btnStyle = new Button(this);
        String[] styleNames = {"Gaya Font: BOLD (Tebal)", "Gaya Font: NORMAL", "Gaya Font: BOLD ITALIC (Miring)"};
        btnStyle.setText(styleNames[selectedStyle[0]]);
        btnStyle.setBackgroundColor(Color.parseColor("#262626"));
        btnStyle.setTextColor(Color.WHITE);
        btnStyle.setOnClickListener(v -> {
            selectedStyle[0] = (selectedStyle[0] + 1) % 3;
            btnStyle.setText(styleNames[selectedStyle[0]]);
            prefs.edit().putInt(KEY_STYLE, selectedStyle[0]).apply();
            notifyLiveUpdate();
        });
        root.addView(btnStyle);

        // Checkbox Sembunyikan VoLTE
        CheckBox cbHideVolte = new CheckBox(this);
        cbHideVolte.setText("Sembunyikan Ikon VoLTE / HD");
        cbHideVolte.setTextColor(Color.WHITE);
        cbHideVolte.setChecked(hideVolte);
        cbHideVolte.setPadding(0, 16, 0, 8);
        cbHideVolte.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_HIDE_VOLTE, isChecked).apply();
            notifyLiveUpdate();
        });
        root.addView(cbHideVolte);

        // ================= BAGIAN 2: NET SPEED METER (KIRI) =================
        root.addView(makeSectionHeader("2. Net Speed Meter (Samping Jam Kiri)"));

        CheckBox cbNetEnable = new CheckBox(this);
        cbNetEnable.setText("Aktifkan Net Speed di Sebelah Jam");
        cbNetEnable.setTextColor(Color.WHITE);
        cbNetEnable.setChecked(netEnable);
        cbNetEnable.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_NET_ENABLE, isChecked).apply();
            notifyLiveUpdate();
        });
        root.addView(cbNetEnable);

        CheckBox cbNetIdle = new CheckBox(this);
        cbNetIdle.setText("Sembunyikan Otomatis Saat 0 B/s");
        cbNetIdle.setTextColor(Color.WHITE);
        cbNetIdle.setChecked(netHideIdle);
        cbNetIdle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_NET_HIDE_IDLE, isChecked).apply();
            notifyLiveUpdate();
        });
        root.addView(cbNetIdle);

        TextView netSizeLabel = new TextView(this);
        netSizeLabel.setText("Ukuran Font Net Speed: " + netSize + " sp");
        netSizeLabel.setTextColor(Color.WHITE);
        netSizeLabel.setTextSize(14f);
        netSizeLabel.setPadding(0, 12, 0, 8);
        root.addView(netSizeLabel);

        SeekBar netSizeSeek = new SeekBar(this);
        netSizeSeek.setMax(10); // 8sp .. 18sp
        netSizeSeek.setProgress(Math.max(0, Math.min(10, netSize - 8)));
        netSizeSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int sp = progress + 8;
                netSizeLabel.setText("Ukuran Font Net Speed: " + sp + " sp");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int sp = seekBar.getProgress() + 8;
                prefs.edit().putInt(KEY_NET_SIZE, sp).apply();
                notifyLiveUpdate();
            }
        });
        root.addView(netSizeSeek);

        sizeSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int pct = progress + 50;
                sizeLabel.setText("Ukuran Teks Sinyal: " + pct + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int pct = seekBar.getProgress() + 50;
                prefs.edit().putInt(KEY_SIZE, pct).apply();
                notifyLiveUpdate();
            }
        });

        // Tombol Terapkan Utama
        Button btnSave = new Button(this);
        btnSave.setText("TERAPKAN LANGSUNG (LIVE APPLY)");
        btnSave.setBackgroundColor(Color.parseColor("#2E7D32"));
        btnSave.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams lpSave = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpSave.setMargins(0, 32, 0, 28);
        btnSave.setLayoutParams(lpSave);
        btnSave.setOnClickListener(v -> {
            String val = input.getText().toString().trim();
            if (val.isEmpty()) val = "10G";
            String hex = colorInput.getText().toString().trim();
            if (hex.isEmpty()) hex = "#FFFFFF";
            if (!hex.startsWith("#")) hex = "#" + hex;
            int pct = sizeSeek.getProgress() + 50;

            prefs.edit()
                    .putString(KEY_LABEL, val)
                    .putInt(KEY_SIZE, pct)
                    .putString(KEY_COLOR, hex)
                    .putInt(KEY_STYLE, selectedStyle[0])
                    .putBoolean(KEY_HIDE_VOLTE, cbHideVolte.isChecked())
                    .putBoolean(KEY_NET_ENABLE, cbNetEnable.isChecked())
                    .putBoolean(KEY_NET_HIDE_IDLE, cbNetIdle.isChecked())
                    .putInt(KEY_NET_SIZE, netSizeSeek.getProgress() + 8)
                    .apply();

            notifyLiveUpdate();
            status.setText("Aktif: " + val + " (" + pct + "%) | Warna: " + hex);
            Toast.makeText(this, "Diterapkan ke Status Bar: " + val, Toast.LENGTH_SHORT).show();
        });
        root.addView(btnSave);

        // Preset Teks Cepat
        root.addView(makeSectionHeader("3. Pilihan Cepat Teks Jaringan"));
        String[] presets = {"5G", "5G+", "5G UC", "6G", "7G", "8G", "9G", "10G"};
        for (String p : presets) {
            Button btn = new Button(this);
            btn.setText("Gunakan " + p);
            btn.setGravity(Gravity.CENTER);
            btn.setBackgroundColor(Color.parseColor("#262626"));
            btn.setTextColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 6, 0, 6);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                input.setText(p);
                int pct = sizeSeek.getProgress() + 50;
                prefs.edit().putString(KEY_LABEL, p).putInt(KEY_SIZE, pct).apply();
                notifyLiveUpdate();
                status.setText("Aktif: " + p + " (" + pct + "%) | Warna: " + colorInput.getText().toString());
                Toast.makeText(this, "Dipilih: " + p, Toast.LENGTH_SHORT).show();
            });
            root.addView(btn);
        }

        TextView footer = new TextView(this);
        footer.setText("Module Build & Signature: fisbot_69\nAll Rights Reserved");
        footer.setTextColor(Color.parseColor("#757575"));
        footer.setTextSize(12f);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 48, 0, 16);
        root.addView(footer);

        scroll.addView(root);
        setContentView(scroll);
    }
}
