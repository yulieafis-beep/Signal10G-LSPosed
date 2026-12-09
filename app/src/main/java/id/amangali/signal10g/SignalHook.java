package id.amangali.signal10g;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.TrafficStats;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class SignalHook implements IXposedHookLoadPackage {

    public static final String PKG_NAME = "id.amangali.signal10g";
    public static final String PREFS_NAME = "signal_prefs";
    public static final String ACTION_UPDATE_CONFIG = "id.amangali.signal10g.ACTION_UPDATE_CONFIG";

    public static final String KEY_LABEL = "custom_signal_text";
    public static final String KEY_SIZE = "custom_signal_size";
    public static final String KEY_COLOR = "custom_signal_color";
    public static final String KEY_STYLE = "custom_signal_style";
    public static final String KEY_HIDE_VOLTE = "hide_volte_icon";

    public static final String KEY_NET_ENABLE = "net_speed_enable";
    public static final String KEY_NET_SIZE = "net_speed_size";
    public static final String KEY_NET_HIDE_IDLE = "net_speed_hide_idle";

    private static XSharedPreferences xPrefs;
    private static boolean receiverRegistered = false;

    private static final List<WeakReference<ImageView>> trackedSignalImages = new ArrayList<>();
    private static final List<WeakReference<TextView>> trackedSignalTexts = new ArrayList<>();
    private static final List<WeakReference<ImageView>> trackedVolteImages = new ArrayList<>();
    private static final List<WeakReference<TextView>> trackedNetSpeedViews = new ArrayList<>();
    private static WeakReference<TextView> clockViewRef = null;

    private static Handler speedHandler;
    private static long lastRxBytes = -1;
    private static long lastTxBytes = -1;
    private static long lastTimestamp = 0;

    private static void ensurePrefs() {
        if (xPrefs == null) {
            xPrefs = new XSharedPreferences(PKG_NAME, PREFS_NAME);
            xPrefs.makeWorldReadable();
        }
        xPrefs.reload();
    }

    private static String getCustomLabel() {
        try {
            ensurePrefs();
            String val = xPrefs.getString(KEY_LABEL, "10G");
            return (val != null && !val.trim().isEmpty()) ? val.trim() : "10G";
        } catch (Throwable t) {
            return "10G";
        }
    }

    private static float getCustomSizeScale() {
        try {
            ensurePrefs();
            int pct = xPrefs.getInt(KEY_SIZE, 105);
            return Math.max(50, Math.min(160, pct)) / 100f;
        } catch (Throwable t) {
            return 1.05f;
        }
    }

    private static int getCustomColor() {
        try {
            ensurePrefs();
            String hex = xPrefs.getString(KEY_COLOR, "#FFFFFF");
            if (hex == null || hex.trim().isEmpty()) return Color.WHITE;
            if (!hex.startsWith("#")) hex = "#" + hex;
            return Color.parseColor(hex.trim());
        } catch (Throwable t) {
            return Color.WHITE;
        }
    }

    private static Typeface getCustomTypeface() {
        try {
            ensurePrefs();
            int style = xPrefs.getInt(KEY_STYLE, 0);
            if (style == 1) return Typeface.create("sans-serif-condensed", Typeface.NORMAL);
            if (style == 2) return Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC);
            return Typeface.create("sans-serif-condensed", Typeface.BOLD);
        } catch (Throwable t) {
            return Typeface.create("sans-serif-condensed", Typeface.BOLD);
        }
    }

    private static boolean isHideVolte() {
        try {
            ensurePrefs();
            return xPrefs.getBoolean(KEY_HIDE_VOLTE, false);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isNetSpeedEnabled() {
        try {
            ensurePrefs();
            return xPrefs.getBoolean(KEY_NET_ENABLE, true);
        } catch (Throwable t) {
            return true;
        }
    }

    private static float getNetSpeedTextSizeSp() {
        try {
            ensurePrefs();
            int sp = xPrefs.getInt(KEY_NET_SIZE, 12);
            return Math.max(8, Math.min(18, sp));
        } catch (Throwable t) {
            return 12f;
        }
    }

    private static boolean isNetSpeedHideIdle() {
        try {
            ensurePrefs();
            return xPrefs.getBoolean(KEY_NET_HIDE_IDLE, false);
        } catch (Throwable t) {
            return false;
        }
    }

    private static Drawable createCustomSignalDrawable(int widthPx, int heightPx) {
        final String label = getCustomLabel();
        final float scale = getCustomSizeScale();
        final int textColor = getCustomColor();
        final Typeface tf = getCustomTypeface();
        final int h = heightPx > 0 ? heightPx : 42;
        final float textSize = h * 0.78f * scale;

        final Paint measurePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        measurePaint.setTypeface(tf);
        measurePaint.setTextSize(textSize);
        final int textWidth = (int) Math.ceil(measurePaint.measureText(label)) + 10;
        final int w = Math.max(widthPx > 0 ? widthPx : 64, textWidth);

        return new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            public void draw(Canvas canvas) {
                paint.setColor(textColor);
                paint.setTypeface(tf);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTextSize(textSize);
                Paint.FontMetrics fm = paint.getFontMetrics();
                float y = (h / 2f) - ((fm.ascent + fm.descent) / 2f);
                canvas.drawText(label, w / 2f, y, paint);
            }

            @Override
            public void setAlpha(int alpha) {
                paint.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
                if (textColor == Color.WHITE) {
                    paint.setColorFilter(colorFilter);
                }
            }

            @Override
            @SuppressWarnings("deprecation")
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }

            @Override
            public int getIntrinsicWidth() {
                return w;
            }

            @Override
            public int getIntrinsicHeight() {
                return h;
            }
        };
    }

    private static boolean isVolteIconName(String resName) {
        if (resName == null) return false;
        String lower = resName.toLowerCase();
        return lower.contains("volte") || lower.contains("vowifi") || lower.contains("ims") || lower.contains("hd_voice");
    }

    private static boolean isTargetMobileIconName(String resName) {
        if (resName == null || isVolteIconName(resName)) return false;
        String lower = resName.toLowerCase();
        return (lower.contains("4g") || lower.contains("lte"))
                && (lower.contains("mobiledata") || lower.contains("signal") || lower.contains("ic_"));
    }

    private static void trackImageView(List<WeakReference<ImageView>> list, ImageView iv) {
        for (WeakReference<ImageView> ref : list) {
            if (ref.get() == iv) return;
        }
        list.add(new WeakReference<>(iv));
    }

    private static void trackTextView(List<WeakReference<TextView>> list, TextView tv) {
        for (WeakReference<TextView> ref : list) {
            if (ref.get() == tv) return;
        }
        list.add(new WeakReference<>(tv));
    }

    private static void refreshAllLiveViews() {
        ensurePrefs();
        String newLabel = getCustomLabel();
        int newColor = getCustomColor();
        Typeface newTf = getCustomTypeface();
        boolean hideVolte = isHideVolte();
        boolean netEnabled = isNetSpeedEnabled();
        float netSize = getNetSpeedTextSizeSp();

        Iterator<WeakReference<ImageView>> imgIt = trackedSignalImages.iterator();
        while (imgIt.hasNext()) {
            ImageView iv = imgIt.next().get();
            if (iv == null) {
                imgIt.remove();
            } else {
                iv.setImageDrawable(createCustomSignalDrawable(68, 42));
                iv.invalidate();
            }
        }

        Iterator<WeakReference<TextView>> txtIt = trackedSignalTexts.iterator();
        while (txtIt.hasNext()) {
            TextView tv = txtIt.next().get();
            if (tv == null) {
                txtIt.remove();
            } else {
                tv.setText(newLabel);
                tv.setTextColor(newColor);
                tv.setTypeface(newTf);
                tv.invalidate();
            }
        }

        Iterator<WeakReference<ImageView>> volteIt = trackedVolteImages.iterator();
        while (volteIt.hasNext()) {
            ImageView iv = volteIt.next().get();
            if (iv == null) {
                volteIt.remove();
            } else {
                iv.setVisibility(hideVolte ? View.GONE : View.VISIBLE);
            }
        }

        Iterator<WeakReference<TextView>> netIt = trackedNetSpeedViews.iterator();
        while (netIt.hasNext()) {
            TextView speedTv = netIt.next().get();
            if (speedTv == null) {
                netIt.remove();
            } else {
                speedTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, netSize);
                speedTv.setVisibility(netEnabled ? View.VISIBLE : View.GONE);
                if (clockViewRef != null && clockViewRef.get() != null) {
                    speedTv.setTextColor(clockViewRef.get().getCurrentTextColor());
                }
            }
        }
    }

    private static void registerLiveReceiver(Context ctx) {
        if (receiverRegistered || ctx == null) return;
        try {
            Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            IntentFilter filter = new IntentFilter(ACTION_UPDATE_CONFIG);
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            refreshAllLiveViews();
                        }
                    });
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                XposedHelpers.callMethod(appCtx, "registerReceiver", receiver, filter, 2);
            } else {
                appCtx.registerReceiver(receiver, filter);
            }
            receiverRegistered = true;
        } catch (Throwable ignored) {
        }
    }
// --- BATAS TEMPEL BAGIAN 2 DI BAWAH INI ---
    private static boolean isValidLeftClock(TextView clock) {
        if (clock == null) return false;
        // Tolak jika sudah ada Net Speed yang aktif di status bar
        if (!trackedNetSpeedViews.isEmpty()) {
            for (WeakReference<TextView> ref : trackedNetSpeedViews) {
                if (ref.get() != null && ref.get().isAttachedToWindow()) {
                    return false;
                }
            }
        }
        // Cek apakah berada di dalam QS Header (panel notifikasi yang ditarik)
        View curr = clock;
        while (curr != null) {
            int id = curr.getId();
            if (id != View.NO_ID) {
                try {
                    String name = curr.getResources().getResourceEntryName(id).toLowerCase();
                    if (name.contains("qs_") || name.contains("header") || name.contains("system_icons") || name.contains("end_side")) {
                        return false;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (!(curr.getParent() instanceof View)) break;
            curr = (View) curr.getParent();
        }
        // Pastikan berada di separuh kiri layar (bukan jam kanan)
        int[] loc = new int[2];
        clock.getLocationOnScreen(loc);
        int screenWidth = clock.getResources().getDisplayMetrics().widthPixels;
        return loc[0] >= 0 && loc[0] < (screenWidth / 2);
    }

    private static void setupNetSpeedView(final TextView clockView) {
        if (clockView == null) return;
        registerLiveReceiver(clockView.getContext());

        // Tunggu 1 frame layout selesai agar koordinat layar (loc[0]) akurat
        clockView.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (!isValidLeftClock(clockView)) return;

                    clockViewRef = new WeakReference<>(clockView);
                    View targetChild = clockView;
                    ViewGroup parent = (clockView.getParent() instanceof ViewGroup) ? (ViewGroup) clockView.getParent() : null;
                    while (parent != null && !(parent instanceof LinearLayout) && (parent.getParent() instanceof ViewGroup)) {
                        targetChild = parent;
                        parent = (ViewGroup) parent.getParent();
                    }
                    if (parent == null) return;

                    if (parent.findViewWithTag("fisbot69_netspeed") != null) return;

                    Context ctx = clockView.getContext();
                    TextView speedTv = new TextView(ctx);
                    speedTv.setTag("fisbot69_netspeed");
                    speedTv.setText("0 B/s");
                    speedTv.setTextColor(clockView.getCurrentTextColor());
                    speedTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, getNetSpeedTextSizeSp());
                    speedTv.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
                    speedTv.setSingleLine(true);
                    speedTv.setGravity(Gravity.CENTER_VERTICAL);
                    speedTv.setPadding(16, 0, 10, 0);
                    speedTv.setVisibility(isNetSpeedEnabled() ? View.VISIBLE : View.GONE);

                    int clockPos = parent.indexOfChild(targetChild);
                    int insertIndex = (clockPos >= 0) ? (clockPos + 1) : parent.getChildCount();
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
                    lp.gravity = Gravity.CENTER_VERTICAL;
                    parent.addView(speedTv, insertIndex, lp);

                    trackTextView(trackedNetSpeedViews, speedTv);
                    startSpeedMonitor();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void startSpeedMonitor() {
        if (speedHandler != null) return;
        speedHandler = new Handler(Looper.getMainLooper());
        lastRxBytes = TrafficStats.getTotalRxBytes();
        lastTxBytes = TrafficStats.getTotalTxBytes();
        lastTimestamp = System.currentTimeMillis();

        Runnable ticker = new Runnable() {
            @Override
            public void run() {
                try {
                    boolean enabled = isNetSpeedEnabled();
                    boolean hideIdle = isNetSpeedHideIdle();

                    long now = System.currentTimeMillis();
                    long currentRx = TrafficStats.getTotalRxBytes();
                    long currentTx = TrafficStats.getTotalTxBytes();
                    long elapsed = Math.max(200, now - lastTimestamp);

                    long deltaBytes = Math.max(0, (currentRx - lastRxBytes) + (currentTx - lastTxBytes));
                    long bytesPerSec = (deltaBytes * 1000L) / elapsed;

                    lastRxBytes = currentRx;
                    lastTxBytes = currentTx;
                    lastTimestamp = now;

                    String formatted = formatSpeed(bytesPerSec);
                    int clockColor = (clockViewRef != null && clockViewRef.get() != null)
                            ? clockViewRef.get().getCurrentTextColor() : Color.WHITE;

                    Iterator<WeakReference<TextView>> it = trackedNetSpeedViews.iterator();
                    while (it.hasNext()) {
                        TextView speedTv = it.next().get();
                        if (speedTv == null) {
                            it.remove();
                            continue;
                        }
                        if (!enabled || (bytesPerSec == 0 && hideIdle)) {
                            speedTv.setVisibility(View.GONE);
                        } else {
                            speedTv.setVisibility(View.VISIBLE);
                            speedTv.setText(formatted);
                            speedTv.setTextColor(clockColor);
                        }
                    }
                } catch (Throwable ignored) {
                }
                speedHandler.postDelayed(this, 1000);
            }
        };
        speedHandler.postDelayed(ticker, 1000);
    }

    private static String formatSpeed(long bytesPerSec) {
        if (bytesPerSec < 1024) {
            return bytesPerSec + " B/s";
        } else if (bytesPerSec < 1024 * 1024) {
            double kb = bytesPerSec / 1024.0;
            return String.format(Locale.US, kb >= 100 ? "%.0f KB/s" : "%.1f KB/s", kb);
        } else {
            double mb = bytesPerSec / (1024.0 * 1024.0);
            return String.format(Locale.US, "%.1f MB/s", mb);
        }
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.android.systemui".equals(lpparam.packageName)) {
            return;
        }

        // 1. Tameng Anti-Crash ROM (SecurityException READ_CONTACTS saat Soft Reboot)
        try {
            XposedHelpers.findAndHookMethod(
                    "com.android.systemui.statusbar.policy.UserInfoControllerImpl$3",
                    lpparam.classLoader,
                    "doInBackground",
                    Object[].class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            try {
                                Object outer = XposedHelpers.getSurroundingThis(param.thisObject);
                                Context ctx = (Context) XposedHelpers.getObjectField(outer, "mContext");
                                if (ctx != null && ctx.checkPermission("android.permission.READ_CONTACTS",
                                        Process.myPid(), Process.myUid()) != PackageManager.PERMISSION_GRANTED) {
                                    param.setResult(null);
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }
            );
        } catch (Throwable ignored) {
        }

        // 2. Hook Jam Status Bar Kiri Saja
        try {
            Class<?> clockClass = XposedHelpers.findClass(
                    "com.android.systemui.statusbar.policy.Clock", lpparam.classLoader);
            XposedHelpers.findAndHookMethod(
                    clockClass,
                    "onAttachedToWindow",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                TextView clock = (TextView) param.thisObject;
                                int id = clock.getId();
                                String resName = id != View.NO_ID ? clock.getResources().getResourceEntryName(id) : "";
                                if ("clock".equals(resName)) {
                                    setupNetSpeedView(clock);
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }
            );
        } catch (Throwable ignored) {
        }

        // 3. Hook Resources.getDrawable
        try {
            XposedHelpers.findAndHookMethod(
                    Resources.class,
                    "getDrawable",
                    int.class,
                    Resources.Theme.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                Resources res = (Resources) param.thisObject;
                                int id = (int) param.args[0];
                                if (id == 0) return;
                                String entryName = res.getResourceEntryName(id);
                                if (isTargetMobileIconName(entryName)) {
                                    Drawable orig = (Drawable) param.getResult();
                                    int w = orig != null ? orig.getIntrinsicWidth() : 64;
                                    int h = orig != null ? orig.getIntrinsicHeight() : 42;
                                    param.setResult(createCustomSignalDrawable(w, h));
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }
            );
        } catch (Throwable ignored) {
        }

        // 4. Hook ImageView.setImageResource
        try {
            XposedHelpers.findAndHookMethod(
                    ImageView.class,
                    "setImageResource",
                    int.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            try {
                                ImageView iv = (ImageView) param.thisObject;
                                registerLiveReceiver(iv.getContext());
                                int id = (int) param.args[0];
                                if (id == 0) return;
                                String entryName = iv.getResources().getResourceEntryName(id);

                                if (isVolteIconName(entryName)) {
                                    trackImageView(trackedVolteImages, iv);
                                    if (isHideVolte()) {
                                        iv.setVisibility(View.GONE);
                                    }
                                    return;
                                }

                                if (isTargetMobileIconName(entryName)) {
                                    trackImageView(trackedSignalImages, iv);
                                    iv.setImageDrawable(createCustomSignalDrawable(68, 42));
                                    param.setResult(null);
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }
            );
        } catch (Throwable ignored) {
        }

        // 5. Hook TextView.setText
        try {
            XposedHelpers.findAndHookMethod(
                    TextView.class,
                    "setText",
                    CharSequence.class,
                    TextView.BufferType.class,
                    boolean.class,
                    int.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            try {
                                CharSequence text = (CharSequence) param.args[0];
                                if (text != null) {
                                    String raw = text.toString().trim();
                                    if (raw.equals("4G") || raw.equals("4G+") || raw.equals("LTE") || raw.equals("LTE+")) {
                                        TextView tv = (TextView) param.thisObject;
                                        registerLiveReceiver(tv.getContext());
                                        trackTextView(trackedSignalTexts, tv);
                                        param.args[0] = getCustomLabel();
                                        tv.setTextColor(getCustomColor());
                                        tv.setTypeface(getCustomTypeface());
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }
            );
        } catch (Throwable ignored) {
        }
    }
}
