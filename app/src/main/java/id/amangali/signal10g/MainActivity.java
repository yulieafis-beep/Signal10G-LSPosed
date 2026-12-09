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
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.animation.AlphaAnimation;
import android.view.animation.AnimationSet;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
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

    // Kunci Monitor Lalu Lintas Jaringan (Extra)
    private static final String KEY_NET_ENABLE = "net_speed_enable";
    private static final String KEY_NET_MODE = "net_speed_mode";
    private static final String KEY_NET_UNIT = "net_speed_unit";
    private static final String KEY_NET_SIZE = "net_speed_size";
    private static final String KEY_NET_HIDE_IDLE = "net_speed_hide_idle";

    private int currentTab = 0; // 0 = Signal Customizer, 1 = Extra
    private float touchStartX = 0f;
    private float touchStartY = 0f;

    private Button tabBtnSignal;
    private Button tabBtnExtra;
    private ScrollView pageSignal;
    private ScrollView pageExtra;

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
        card.setPadding(42, 38, 42, 42);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 24);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView makeCardTitle(String title, String subtitle) {
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextColor(Color.parseColor("#F5EFEA"));
        tv.setTextSize(17f);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setPadding(0, 0, 0, subtitle != null ? 4 : 18);
        return tv;
    }

    private TextView makeSubLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#B8AFA6"));
        tv.setTextSize(13f);
        tv.setPadding(0, 0, 0, 18);
        return tv;
    }

    private TextView makeFieldLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#E6DFD8"));
        tv.setTextSize(14f);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setPadding(0, 20, 0, 10);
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
        btn.setPadding(26, 20, 26, 20);
        return btn;
    }

    private void switchTab(int targetTab, boolean animate) {
        if (targetTab == currentTab && animate) return;
        boolean movingRight = targetTab > currentTab;
        currentTab = targetTab;

        if (currentTab == 0) {
            tabBtnSignal.setBackground(makeRoundedBg("#2E7D32", 14f));
            tabBtnSignal.setTextColor(Color.WHITE);
            tabBtnExtra.setBackground(makeRoundedBg("#00000000", 14f));
            tabBtnExtra.setTextColor(Color.parseColor("#B8AFA6"));

            pageExtra.setVisibility(View.GONE);
            pageSignal.setVisibility(View.VISIBLE);
            if (animate) playSlideAnimation(pageSignal, movingRight);
        } else {
            tabBtnExtra.setBackground(makeRoundedBg("#2E7D32", 14f));
            tabBtnExtra.setTextColor(Color.WHITE);
            tabBtnSignal.setBackground(makeRoundedBg("#00000000", 14f));
            tabBtnSignal.setTextColor(Color.parseColor("#B8AFA6"));

            pageSignal.setVisibility(View.GONE);
            pageExtra.setVisibility(View.VISIBLE);
            if (animate) playSlideAnimation(pageExtra, movingRight);
        }
    }

    private void playSlideAnimation(View targetView, boolean fromRight) {
        AnimationSet set = new AnimationSet(true);
        set.setInterpolator(new DecelerateInterpolator());
        set.setDuration(240);

        float startX = fromRight ? 0.18f : -0.18f;
        TranslateAnimation slide = new TranslateAnimation(
                TranslateAnimation.RELATIVE_TO_SELF, startX,
                TranslateAnimation.RELATIVE_TO_SELF, 0f,
                TranslateAnimation.RELATIVE_TO_SELF, 0f,
                TranslateAnimation.RELATIVE_TO_SELF, 0f
        );
        AlphaAnimation fade = new AlphaAnimation(0.25f, 1.0f);
        set.addAnimation(slide);
        set.addAnimation(fade);
        targetView.startAnimation(set);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchStartX = ev.getX();
                touchStartY = ev.getY();
                break;
            case MotionEvent.ACTION_UP:
                float dx = ev.getX() - touchStartX;
                float dy = ev.getY() - touchStartY;
                if (Math.abs(dx) > 140 && Math.abs(dx) > Math.abs(dy) * 1.6f) {
                    if (dx < 0 && currentTab == 0) {
                        switchTab(1, true);
                        return true;
                    } else if (dx > 0 && currentTab == 1) {
                        switchTab(0, true);
                        return true;
                    }
                }
                break;
        }
        return super.dispatchTouchEvent(ev);
    }
// --- BATAS TEMPEL BAGIAN 2 DI BAWAH INI ---
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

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

        LinearLayout mainRoot = new LinearLayout(this);
        mainRoot.setOrientation(LinearLayout.VERTICAL);
        mainRoot.setBackgroundColor(Color.parseColor("#141210"));
        mainRoot.setPadding(40, 44, 40, 24);

        // ================= HEADER TUNGGAL + TOMBOL RESTART SYSTEMUI =================
        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setPadding(4, 0, 4, 20);

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView headerTitle = new TextView(this);
        headerTitle.setText("Signal Customizer");
        headerTitle.setTextColor(Color.parseColor("#F5EFEA"));
        headerTitle.setTextSize(24f);
        headerTitle.setTypeface(null, Typeface.BOLD);
        titleBox.addView(headerTitle);

        TextView badge = new TextView(this);
        badge.setText("v3.1 • Build Signature: fisbot_69");
        badge.setTextColor(Color.parseColor("#A5D6A7"));
        badge.setTextSize(12.5f);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setPadding(0, 4, 0, 0);
        titleBox.addView(badge);
        headerRow.addView(titleBox);

        Button btnRestartSysUI = makePillButton("↻ SystemUI", "#3A2323", "#FF8A80");
        btnRestartSysUI.setTextSize(12.5f);
        btnRestartSysUI.setPadding(26, 18, 26, 18);
        btnRestartSysUI.setOnClickListener(v -> {
            Toast.makeText(this, "Memulai ulang SystemUI...", Toast.LENGTH_SHORT).show();
            try {
                Runtime.getRuntime().exec(new String[]{"su", "-c", "pkill -f com.android.systemui"});
            } catch (Exception e) {
                Toast.makeText(this, "Akses root diperlukan untuk restart otomatis", Toast.LENGTH_SHORT).show();
            }
        });
        headerRow.addView(btnRestartSysUI);
        mainRoot.addView(headerRow);

        // ================= TAB BAR GESER (2 TAB) =================
        LinearLayout tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setBackground(makeRoundedBg("#221E1B", 18f));
        tabBar.setPadding(10, 10, 10, 10);
        LinearLayout.LayoutParams lpTabBar = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpTabBar.setMargins(0, 0, 0, 22);
        tabBar.setLayoutParams(lpTabBar);

        tabBtnSignal = makePillButton("Signal Customizer", "#2E7D32", "#FFFFFF");
        tabBtnSignal.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tabBtnSignal.setOnClickListener(v -> switchTab(0, true));

        tabBtnExtra = makePillButton("Extra", "#00000000", "#B8AFA6");
        tabBtnExtra.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tabBtnExtra.setOnClickListener(v -> switchTab(1, true));

        tabBar.addView(tabBtnSignal);
        tabBar.addView(tabBtnExtra);
        mainRoot.addView(tabBar);

        // ================= KONTENER HALAMAN TAB (FRAME) =================
        FrameLayout tabContentFrame = new FrameLayout(this);
        LinearLayout.LayoutParams lpFrame = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        tabContentFrame.setLayoutParams(lpFrame);

        // -----------------------------------------------------------
        // HALAMAN TAB 1: SIGNAL CUSTOMIZER
        // -----------------------------------------------------------
        pageSignal = new ScrollView(this);
        pageSignal.setVerticalScrollBarEnabled(false);
        LinearLayout signalContainer = new LinearLayout(this);
        signalContainer.setOrientation(LinearLayout.VERTICAL);

        LinearLayout signalCard = makeCardContainer();
        signalCard.addView(makeCardTitle("Ikon & Teks Jaringan", "Ubah indikator 4G/LTE menjadi 5G+ hingga 10G"));

        final EditText input = new EditText(this);
        input.setText(current);
        input.setHint("Teks bebas (misal: 5G+, 6G, 10G)");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.parseColor("#8C8279"));
        input.setBackground(makeRoundedBg("#2A2521", 14f));
        input.setPadding(30, 22, 30, 22);
        signalCard.addView(input);

        HorizontalScrollView presetScroll = new HorizontalScrollView(this);
        presetScroll.setHorizontalScrollBarEnabled(false);
        presetScroll.setPadding(0, 16, 0, 4);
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
                Toast.makeText(this, "Sinyal diubah ke " + p, Toast.LENGTH_SHORT).show();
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
                prefs.edit().putInt(KEY_SIZE, seekBar.getProgress() + 50).apply();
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
        colorInput.setPadding(30, 20, 30, 20);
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
            cb.setPadding(8, 16, 8, 16);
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
        cbHideVolte.setPadding(8, 20, 0, 4);
        cbHideVolte.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_HIDE_VOLTE, isChecked).apply();
            notifyLiveUpdate();
        });
        signalCard.addView(cbHideVolte);
        signalContainer.addView(signalCard);
        pageSignal.addView(signalContainer);

        // -----------------------------------------------------------
        // HALAMAN TAB 2: EXTRA (NET SPEED & FITUR TAMBAHAN)
        // -----------------------------------------------------------
        pageExtra = new ScrollView(this);
        pageExtra.setVerticalScrollBarEnabled(false);
        pageExtra.setVisibility(View.GONE);
        LinearLayout extraContainer = new LinearLayout(this);
        extraContainer.setOrientation(LinearLayout.VERTICAL);

        LinearLayout netCard = makeCardContainer();
        netCard.addView(makeCardTitle("Monitor lalu lintas jaringan", "Kecepatan internet real-time di sebelah jam kiri"));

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
        cbNetIdle.setPadding(8, 20, 0, 8);
        cbNetIdle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_NET_HIDE_IDLE, isChecked).apply();
            notifyLiveUpdate();
        });
        netCard.addView(cbNetIdle);

        final TextView netSizeLabel = makeFieldLabel("Ukuran Font Net Speed: " + netSize + " sp");
        netCard.addView(netSizeLabel);

        final SeekBar netSizeSeek = new SeekBar(this);
        netSizeSeek.setMax(11);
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
                prefs.edit().putInt(KEY_NET_SIZE, seekBar.getProgress() + 7).apply();
                notifyLiveUpdate();
            }
        });
        netCard.addView(netSizeSeek);
        extraContainer.addView(netCard);

        LinearLayout futureCard = makeCardContainer();
        futureCard.addView(makeCardTitle("Slot Ekspansi Fitur Extra", "Geser ke kiri untuk kembali ke Signal Customizer"));
        futureCard.addView(makeSubLabel("Area ini siap menampung fitur tambahan berikutnya seperti detik jam status bar, custom nama operator, atau indikator baterai."));
        extraContainer.addView(futureCard);
        pageExtra.addView(extraContainer);

        tabContentFrame.addView(pageSignal);
        tabContentFrame.addView(pageExtra);
        mainRoot.addView(tabContentFrame);

        // ================= TOMBOL TERAPKAN TETAP DI BAWAH =================
        Button btnSave = makePillButton("TERAPKAN LANGSUNG (LIVE APPLY)", "#2E7D32", "#FFFFFF");
        btnSave.setTextSize(14.5f);
        btnSave.setPadding(28, 28, 28, 28);
        LinearLayout.LayoutParams lpSave = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpSave.setMargins(0, 14, 0, 6);
        btnSave.setLayoutParams(lpSave);
        btnSave.setOnClickListener(v -> {
            String val = input.getText().toString().trim();
            if (val.isEmpty()) val = "10G";
            String hex = colorInput.getText().toString().trim();
            if (hex.isEmpty()) hex = "#FFFFFF";
            if (!hex.startsWith("#")) hex = "#" + hex;

            prefs.edit()
                    .putString(KEY_LABEL, val)
                    .putInt(KEY_SIZE, sizeSeek.getProgress() + 50)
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
            Toast.makeText(this, "Diterapkan ke Status Bar: " + val, Toast.LENGTH_SHORT).show();
        });
        mainRoot.addView(btnSave);

        setContentView(mainRoot);
    }
}
