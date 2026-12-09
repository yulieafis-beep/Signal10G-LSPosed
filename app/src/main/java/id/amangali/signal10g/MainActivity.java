package id.amangali.signal10g;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "signal_prefs";
    private static final String ACTION_UPDATE_CONFIG = "id.amangali.signal10g.ACTION_UPDATE_CONFIG";

    // Kunci Kustomisasi Sinyal & VoLTE
    private static final String KEY_LABEL = "custom_signal_text";
    private static final String KEY_SIZE = "custom_signal_size";
    private static final String KEY_COLOR = "custom_signal_color";
    private static final String KEY_STYLE = "custom_signal_style";
    private static final String KEY_HIDE_VOLTE = "hide_volte_icon";

    // Kunci Monitor Lalu Lintas Jaringan (Ala Infinity X)
    private static final String KEY_NET_ENABLE = "net_speed_enable";
    private static final String KEY_NET_MODE = "net_speed_mode";
    private static final String KEY_NET_UNIT = "net_speed_unit";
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

    private GradientDrawable makeRoundedBg(String hexColor, float radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(hexColor));
        float density = getResources().getDisplayMetrics().density;
        gd.setCornerRadius(radiusDp * density);
        return gd;
    }

    private LinearLayout makeCardContainer() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(makeRoundedBg("#1E1B18", 22f));
        card.setPadding(44, 40, 44, 44);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 28);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView makeCardTitle(String title, String subtitle) {
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextColor(Color.parseColor("#F5EFEA"));
        tv.setTextSize(17f);
        tv.setTypeface(null, Typeface.BOLD);
        if (subtitle != null) {
            tv.setPadding(0, 0, 0, 4);
        } else {
            tv.setPadding(0, 0, 0, 20);
        }
        return tv;
    }

    private TextView makeSubLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#B8AFA6"));
        tv.setTextSize(13f);
        tv.setPadding(0, 0, 0, 20);
        return tv;
    }

    private TextView makeFieldLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#E6DFD8"));
        tv.setTextSize(14f);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setPadding(0, 22, 0, 10);
        return tv;
    }

    private Button makePillButton(String text, String bgHex, String textHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(Color.parseColor(textHex));
        btn.setTextSize(13.5f);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setBackground(makeRoundedBg(bgHex, 16f));
        btn.setPadding(28, 22, 28, 22);
        return btn;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final SharedPreferences prefs = getPrefs();
        String current = prefs.getString(KEY_LABEL, "10G");
        int currentSize = prefs.getInt(KEY_SIZE, 105);
        String currentColor = prefs.getString(KEY_COLOR, "#FFFFFF");
        final int[] selectedStyle = {prefs.getInt(KEY_STYLE, 0)};
        boolean hideVolte = prefs.getBoolean(KEY_HIDE_VOLTE, false);

        boolean netEnable = prefs.getBoolean(KEY_NET_ENABLE, true);
        final int[] selectedNetMode = {prefs.getInt(KEY_NET_MODE, 1)};
        final int[] selectedNetUnit = {prefs.getInt(KEY_NET_UNIT, 0)};
        int netSize = prefs.getInt(KEY_NET_SIZE, 9);
        boolean netHideIdle = prefs.getBoolean(KEY_NET_HIDE_IDLE, false);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#141210"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(44, 64, 44, 64);

        // ================= HEADER ALA INFINITY X =================
        TextView headerTitle = new TextView(this);
        headerTitle.setText("Status Bar &\nSignal Customizer");
        headerTitle.setTextColor(Color.parseColor("#F5EFEA"));
        headerTitle.setTextSize(28f);
        headerTitle.setTypeface(null, Typeface.BOLD);
        headerTitle.setLineSpacing(0f, 1.08f);
        root.addView(headerTitle);

        TextView badge = new TextView(this);
        badge.setText("v3.0 • Build Signature: fisbot_69");
        badge.setTextColor(Color.parseColor("#A5D6A7"));
        badge.setTextSize(13f);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setPadding(0, 10, 0, 24);
        root.addView(badge);

        // Status Card Ringkas
        LinearLayout statusCard = new LinearLayout(this);
        statusCard.setOrientation(LinearLayout.VERTICAL);
        statusCard.setBackground(makeRoundedBg("#28231E", 18f));
        statusCard.setPadding(36, 26, 36, 26);
        LinearLayout.LayoutParams lpStatus = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpStatus.setMargins(0, 0, 0, 28);
        statusCard.setLayoutParams(lpStatus);

        final TextView statusText = new TextView(this);
        statusText.setText("Sinyal Aktif: " + current + " (" + currentSize + "%) • Warna: " + currentColor);
        statusText.setTextColor(Color.parseColor("#E6DFD8"));
        statusText.setTextSize(13.5f);
        statusText.setTypeface(null, Typeface.BOLD);
        statusCard.addView(statusText);
        root.addView(statusCard);
// --- BATAS TEMPEL BAGIAN 2 DI BAWAH INI ---
        // ================= CARD 1: KUSTOMISASI IKON SINYAL =================
        LinearLayout signalCard = makeCardContainer();
        signalCard.addView(makeCardTitle("Ikon & Teks Jaringan", "Ubah indikator 4G/LTE menjadi 5G+ hingga 10G"));

        final EditText input = new EditText(this);
        input.setText(current);
        input.setHint("Teks bebas (misal: 5G+, 6G, 10G)");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.parseColor("#8C8279"));
        input.setBackground(makeRoundedBg("#2A2521", 14f));
        input.setPadding(32, 24, 32, 24);
        signalCard.addView(input);

        // Preset Teks Horizontal Scroll
        HorizontalScrollView presetScroll = new HorizontalScrollView(this);
        presetScroll.setHorizontalScrollBarEnabled(false);
        presetScroll.setPadding(0, 18, 0, 6);
        LinearLayout presetRow = new LinearLayout(this);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] presets = {"5G", "5G+", "5G UC", "6G", "7G", "8G", "9G", "10G"};
        for (final String p : presets) {
            Button chip = makePillButton(p, "#2E2924", "#F5EFEA");
            LinearLayout.LayoutParams lpChip = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpChip.setMargins(0, 0, 12, 0);
            chip.setLayoutParams(lpChip);
            chip.setOnClickListener(v -> {
                input.setText(p);
                prefs.edit().putString(KEY_LABEL, p).apply();
                notifyLiveUpdate();
                statusText.setText("Sinyal Aktif: " + p + " • Live Applied");
                Toast.makeText(this, "Dipilih: " + p, Toast.LENGTH_SHORT).show();
            });
            presetRow.addView(chip);
        }
        presetScroll.addView(presetRow);
        signalCard.addView(presetScroll);

        final TextView sizeLabel = makeFieldLabel("Ukuran Teks Sinyal: " + currentSize + "%");
        signalCard.addView(sizeLabel);

        final SeekBar sizeSeek = new SeekBar(this);
        sizeSeek.setMax(110);
        sizeSeek.setProgress(Math.max(0, Math.min(110, currentSize - 50)));
        sizeSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                sizeLabel.setText("Ukuran Teks Sinyal: " + (progress + 50) + "%");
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
        signalCard.addView(sizeSeek);

        signalCard.addView(makeFieldLabel("Warna Teks Sinyal (Hex)"));
        final EditText colorInput = new EditText(this);
        colorInput.setText(currentColor);
        colorInput.setHint("#FFFFFF");
        colorInput.setTextColor(Color.WHITE);
        colorInput.setHintTextColor(Color.parseColor("#8C8279"));
        colorInput.setBackground(makeRoundedBg("#2A2521", 14f));
        colorInput.setPadding(32, 22, 32, 22);
        signalCard.addView(colorInput);

        LinearLayout colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        colorRow.setPadding(0, 14, 0, 18);
        String[][] colorPresets = {
                {"Putih", "#FFFFFF"},
                {"Emas", "#FFD700"},
                {"Hijau", "#00E676"},
                {"Cyan", "#00E5FF"},
                {"Merah", "#FF5252"}
        };
        for (final String[] cp : colorPresets) {
            Button cb = makePillButton(cp[0], "#2A2521", cp[1]);
            cb.setTextSize(11.5f);
            cb.setPadding(8, 18, 8, 18);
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
        signalCard.addView(colorRow);

        final String[] styleNames = {"Gaya Font: BOLD (Tebal)", "Gaya Font: NORMAL", "Gaya Font: BOLD ITALIC (Miring)"};
        final Button btnStyle = makePillButton(styleNames[selectedStyle[0]], "#2E2924", "#F5EFEA");
        btnStyle.setOnClickListener(v -> {
            selectedStyle[0] = (selectedStyle[0] + 1) % 3;
            btnStyle.setText(styleNames[selectedStyle[0]]);
            prefs.edit().putInt(KEY_STYLE, selectedStyle[0]).apply();
            notifyLiveUpdate();
        });
        signalCard.addView(btnStyle);

        final CheckBox cbHideVolte = new CheckBox(this);
        cbHideVolte.setText("Sembunyikan Ikon VoLTE / HD");
        cbHideVolte.setTextColor(Color.parseColor("#F5EFEA"));
        cbHideVolte.setChecked(hideVolte);
        cbHideVolte.setPadding(8, 22, 0, 4);
        cbHideVolte.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_HIDE_VOLTE, isChecked).apply();
            notifyLiveUpdate();
        });
        signalCard.addView(cbHideVolte);
        root.addView(signalCard);

        // ================= CARD 2: MONITOR LALU LINTAS JARINGAN =================
        LinearLayout netCard = makeCardContainer();
        netCard.addView(makeCardTitle("Monitor lalu lintas jaringan", "Tampilan kecepatan internet di sebelah jam kiri"));

        final CheckBox cbNetEnable = new CheckBox(this);
        cbNetEnable.setText("Aktifkan monitor lalu lintas");
        cbNetEnable.setTextColor(Color.parseColor("#F5EFEA"));
        cbNetEnable.setChecked(netEnable);
        cbNetEnable.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_NET_ENABLE, isChecked).apply();
            notifyLiveUpdate();
        });
        netCard.addView(cbNetEnable);

        netCard.addView(makeFieldLabel("Mode tampilan"));
        final String[] modeLabels = {
                "1 Baris Gabung (882 B/s)",
                "Unggah & Unduh 2 Baris (Angka / kB/s)",
                "Upload ↑ & Download ↓ (2 Baris)"
        };
        final Button btnNetMode = makePillButton(modeLabels[selectedNetMode[0]], "#2E2924", "#F5EFEA");
        btnNetMode.setOnClickListener(v -> {
            selectedNetMode[0] = (selectedNetMode[0] + 1) % 3;
            btnNetMode.setText(modeLabels[selectedNetMode[0]]);
            prefs.edit().putInt(KEY_NET_MODE, selectedNetMode[0]).apply();
            notifyLiveUpdate();
        });
        netCard.addView(btnNetMode);

        netCard.addView(makeFieldLabel("Unit pengukuran lalu lintas"));
        final String[] unitLabels = {
                "Kilobyte per detik (kB/s)",
                "Kilobit per detik (kbps)"
        };
        final Button btnNetUnit = makePillButton(unitLabels[selectedNetUnit[0]], "#2E2924", "#F5EFEA");
        btnNetUnit.setOnClickListener(v -> {
            selectedNetUnit[0] = (selectedNetUnit[0] + 1) % 2;
            btnNetUnit.setText(unitLabels[selectedNetUnit[0]]);
            prefs.edit().putInt(KEY_NET_UNIT, selectedNetUnit[0]).apply();
            notifyLiveUpdate();
        });
        netCard.addView(btnNetUnit);

        final CheckBox cbNetIdle = new CheckBox(this);
        cbNetIdle.setText("Sembunyikan otomatis saat tidak ada aktivitas");
        cbNetIdle.setTextColor(Color.parseColor("#F5EFEA"));
        cbNetIdle.setChecked(netHideIdle);
        cbNetIdle.setPadding(8, 22, 0, 8);
        cbNetIdle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_NET_HIDE_IDLE, isChecked).apply();
            notifyLiveUpdate();
        });
        netCard.addView(cbNetIdle);

        final TextView netSizeLabel = makeFieldLabel("Ukuran Font Net Speed: " + netSize + " sp");
        netCard.addView(netSizeLabel);

        final SeekBar netSizeSeek = new SeekBar(this);
        netSizeSeek.setMax(11); // 7sp .. 18sp
        netSizeSeek.setProgress(Math.max(0, Math.min(11, netSize - 7)));
        netSizeSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                netSizeLabel.setText("Ukuran Font Net Speed: " + (progress + 7) + " sp");
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int sp = seekBar.getProgress() + 7;
                prefs.edit().putInt(KEY_NET_SIZE, sp).apply();
                notifyLiveUpdate();
            }
        });
        netCard.addView(netSizeSeek);
        root.addView(netCard);

        // ================= TOMBOL AKSI UTAMA =================
        Button btnSave = makePillButton("TERAPKAN LANGSUNG (LIVE APPLY)", "#2E7D32", "#FFFFFF");
        btnSave.setTextSize(15f);
        btnSave.setPadding(32, 32, 32, 32);
        LinearLayout.LayoutParams lpSave = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpSave.setMargins(0, 8, 0, 18);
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
                    .putInt(KEY_NET_MODE, selectedNetMode[0])
                    .putInt(KEY_NET_UNIT, selectedNetUnit[0])
                    .putBoolean(KEY_NET_HIDE_IDLE, cbNetIdle.isChecked())
                    .putInt(KEY_NET_SIZE, netSizeSeek.getProgress() + 7)
                    .apply();

            notifyLiveUpdate();
            statusText.setText("Sinyal Aktif: " + val + " (" + pct + "%) • Warna: " + hex);
            Toast.makeText(this, "Diterapkan ke Status Bar: " + val, Toast.LENGTH_SHORT).show();
        });
        root.addView(btnSave);

        Button btnRestartSysUI = makePillButton("Restart SystemUI (Root)", "#3A2323", "#FF8A80");
        LinearLayout.LayoutParams lpRestart = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpRestart.setMargins(0, 0, 0, 24);
        btnRestartSysUI.setLayoutParams(lpRestart);
        btnRestartSysUI.setOnClickListener(v -> {
            try {
                Runtime.getRuntime().exec(new String[]{"su", "-c", "pkill -f com.android.systemui"});
            } catch (Exception e) {
                Toast.makeText(this, "Gagal menjalankan perintah root", Toast.LENGTH_SHORT).show();
            }
        });
        root.addView(btnRestartSysUI);

        TextView footer = new TextView(this);
        footer.setText("Module Build & Signature: fisbot_69\nProject Infinity X Edition");
        footer.setTextColor(Color.parseColor("#7A7168"));
        footer.setTextSize(12f);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 16, 0, 16);
        root.addView(footer);

        scroll.addView(root);
        setContentView(scroll);
    }
}
