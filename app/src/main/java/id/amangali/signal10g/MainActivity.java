package id.amangali.signal10g;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "signal_prefs";
    private static final String KEY_LABEL = "custom_signal_text";

    @SuppressWarnings("deprecation")
    private SharedPreferences getPrefs() {
        try {
            return getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE);
        } catch (SecurityException e) {
            return getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getPrefs();
        String current = prefs.getString(KEY_LABEL, "10G");

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#121212"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 64, 48, 64);

        TextView title = new TextView(this);
        title.setText("Custom Ikon Jaringan");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22f);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView status = new TextView(this);
        status.setText("Aktif saat ini: " + current + "\n(Matikan-nyalakan Mode Pesawat setelah mengganti agar ikon langsung berubah)");
        status.setTextColor(Color.parseColor("#AAAAAA"));
        status.setTextSize(14f);
        status.setPadding(0, 12, 0, 36);
        root.addView(status);

        EditText input = new EditText(this);
        input.setText(current);
        input.setHint("Ketik teks bebas (misal: 6G, 10G, 5G+)");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setBackgroundColor(Color.parseColor("#1E1E1E"));
        input.setPadding(32, 28, 32, 28);
        root.addView(input);

        Button btnSave = new Button(this);
        btnSave.setText("SIMPAN TEKS CUSTOM");
        btnSave.setBackgroundColor(Color.parseColor("#2E7D32"));
        btnSave.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams lpSave = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpSave.setMargins(0, 24, 0, 40);
        btnSave.setLayoutParams(lpSave);
        btnSave.setOnClickListener(v -> {
            String val = input.getText().toString().trim();
            if (val.isEmpty()) val = "10G";
            prefs.edit().putString(KEY_LABEL, val).apply();
            status.setText("Aktif saat ini: " + val + "\n(Toggle Mode Pesawat untuk menerapkan)");
            Toast.makeText(this, "Disimpan: " + val + " (Toggle Mode Pesawat)", Toast.LENGTH_SHORT).show();
        });
        root.addView(btnSave);

        TextView presetTitle = new TextView(this);
        presetTitle.setText("Pilihan Cepat:");
        presetTitle.setTextColor(Color.WHITE);
        presetTitle.setTextSize(16f);
        presetTitle.setTypeface(null, Typeface.BOLD);
        presetTitle.setPadding(0, 0, 0, 16);
        root.addView(presetTitle);

        String[] presets = {"5G", "5G+", "5G UC", "6G", "7G", "8G", "9G", "10G"};
        for (String p : presets) {
            Button btn = new Button(this);
            btn.setText("Gunakan " + p);
            btn.setGravity(Gravity.CENTER);
            btn.setBackgroundColor(Color.parseColor("#262626"));
            btn.setTextColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 8, 0, 8);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                input.setText(p);
                prefs.edit().putString(KEY_LABEL, p).apply();
                status.setText("Aktif saat ini: " + p + "\n(Toggle Mode Pesawat untuk menerapkan)");
                Toast.makeText(this, "Dipilih: " + p + " (Toggle Mode Pesawat)", Toast.LENGTH_SHORT).show();
            });
            root.addView(btn);
        }

        scroll.addView(root);
        setContentView(scroll);
    }
}
