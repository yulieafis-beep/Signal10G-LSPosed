package id.fisbot.v69;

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

    public static final String PKG_NAME = "id.fisbot.v69";
    public static final String PREFS_NAME = "signal_prefs";
    public static final String ACTION_UPDATE_CONFIG = "id.fisbot.v69.ACTION_UPDATE_CONFIG";

    // Kunci Kustomisasi Sinyal & VoLTE
    public static final String KEY_LABEL = "custom_signal_text";
    public static final String KEY_SIZE = "custom_signal_size";
    public static final String KEY_COLOR = "custom_signal_color";
    public static final String KEY_STYLE = "custom_signal_style";
    public static final String KEY_HIDE_VOLTE = "hide_volte_icon";

    // Kunci Monitor Lalu Lintas Jaringan (Ala Infinity X)
    public static final String KEY_NET_ENABLE = "net_speed_enable";
    public static final String KEY_NET_MODE = "net_speed_mode"; // 0=1 Baris Gabung, 1=2 Baris (Angka/Satuan), 2=2 Baris (Up/Down)
    public static final String KEY_NET_UNIT = "net_speed_unit"; // 0=Byte (kB/s), 1=Bit (kbps)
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
        try { ensurePrefs(); return Math.max(50, Math.min(160, xPrefs.getInt(KEY_SIZE, 105))) / 100f; }
        catch (Throwable t) { return 1.05f; }
    }
    private static int getCustomColor() {
        try {
            ensurePrefs();
            String hex = xPrefs.getString(KEY_COLOR, "#FFFFFF");
            if (hex == null || hex.trim().isEmpty()) return Color.WHITE;
            return Color.parseColor(hex.trim().startsWith("#") ? hex.trim() : "#" + hex.trim());
        } catch (Throwable t) { return Color.WHITE; }
    }
    private static Typeface getCustomTypeface() {
        try {
            ensurePrefs();
            int s = xPrefs.getInt(KEY_STYLE, 0);
            return Typeface.create("sans-serif-condensed", s == 1 ? Typeface.NORMAL : (s == 2 ? Typeface.BOLD_ITALIC : Typeface.BOLD));
        } catch (Throwable t) { return Typeface.create("sans-serif-condensed", Typeface.BOLD); }
    }
    private static boolean isHideVolte() { try { ensurePrefs(); return xPrefs.getBoolean(KEY_HIDE_VOLTE, false); } catch (Throwable t) { return false; } }
    private static boolean isNetSpeedEnabled() { try { ensurePrefs(); return xPrefs.getBoolean(KEY_NET_ENABLE, true); } catch (Throwable t) { return true; } }
    private static int getNetSpeedMode() { try { ensurePrefs(); return xPrefs.getInt(KEY_NET_MODE, 1); } catch (Throwable t) { return 1; } }
    private static int getNetSpeedUnit() { try { ensurePrefs(); return xPrefs.getInt(KEY_NET_UNIT, 0); } catch (Throwable t) { return 0; } }
    private static float getNetSpeedTextSizeSp() {
        try { ensurePrefs(); int m = getNetSpeedMode(); return Math.max(7, Math.min(18, xPrefs.getInt(KEY_NET_SIZE, m == 0 ? 12 : 9))); }
        catch (Throwable t) { return 9f; }
    }
    private static boolean isNetSpeedHideIdle() { try { ensurePrefs(); return xPrefs.getBoolean(KEY_NET_HIDE_IDLE, false); } catch (Throwable t) { return false; } }

    private static Drawable createCustomSignalDrawable(int widthPx, int heightPx) {
        final String label = getCustomLabel();
        final float scale = getCustomSizeScale();
        final int textColor = getCustomColor();
        final Typeface tf = getCustomTypeface();
        final int h = heightPx > 0 ? heightPx : 42;
        final float textSize = h * 0.78f * scale;
        final Paint mp = new Paint(Paint.ANTI_ALIAS_FLAG);
        mp.setTypeface(tf); mp.setTextSize(textSize);
        final int w = Math.max(widthPx > 0 ? widthPx : 64, (int) Math.ceil(mp.measureText(label)) + 10);
        return new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override public void draw(Canvas canvas) {
                paint.setColor(textColor); paint.setTypeface(tf); paint.setTextAlign(Paint.Align.CENTER); paint.setTextSize(textSize);
                Paint.FontMetrics fm = paint.getFontMetrics();
                canvas.drawText(label, w / 2f, (h / 2f) - ((fm.ascent + fm.descent) / 2f), paint);
            }
            @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
            @Override public void setColorFilter(ColorFilter cf) { if (textColor == Color.WHITE) paint.setColorFilter(cf); }
            @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
            @Override public int getIntrinsicWidth() { return w; }
            @Override public int getIntrinsicHeight() { return h; }
        };
      }
      private static boolean isVolteIconName(String n) {
        if (n == null) return false;
        String l = n.toLowerCase();
        return l.contains("volte") || l.contains("vowifi") || l.contains("ims") || l.contains("hd_voice");
    }
    private static boolean isTargetMobileIconName(String n) {
        if (n == null || isVolteIconName(n)) return false;
        String l = n.toLowerCase();
        return (l.contains("4g") || l.contains("lte")) && (l.contains("mobiledata") || l.contains("signal") || l.contains("ic_"));
    }
    private static <T> void trackView(List<WeakReference<T>> list, T v) {
        for (WeakReference<T> ref : list) if (ref.get() == v) return;
        list.add(new WeakReference<>(v));
    }
    private static void applyNetSpeedLayoutStyle(TextView tv) {
        int m = getNetSpeedMode(); float sp = getNetSpeedTextSizeSp();
        tv.setSingleLine(m == 0); tv.setMaxLines(m == 0 ? 1 : 2);
        tv.setLineSpacing(0f, m == 0 ? 1.0f : 0.85f);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, m == 0 ? sp : (sp > 11f ? 9f : sp));
    }
    private static void refreshAllLiveViews() {
        ensurePrefs(); String lbl = getCustomLabel(); int col = getCustomColor(); Typeface tf = getCustomTypeface();
        boolean hv = isHideVolte(), ne = isNetSpeedEnabled();
        for (Iterator<WeakReference<ImageView>> it = trackedSignalImages.iterator(); it.hasNext(); ) {
            ImageView iv = it.next().get();
            if (iv == null) it.remove(); else { iv.setImageDrawable(createCustomSignalDrawable(68, 42)); iv.invalidate(); }
        }
        for (Iterator<WeakReference<TextView>> it = trackedSignalTexts.iterator(); it.hasNext(); ) {
            TextView tv = it.next().get();
            if (tv == null) it.remove(); else { tv.setText(lbl); tv.setTextColor(col); tv.setTypeface(tf); tv.invalidate(); }
        }
        for (Iterator<WeakReference<ImageView>> it = trackedVolteImages.iterator(); it.hasNext(); ) {
            ImageView iv = it.next().get();
            if (iv == null) it.remove(); else iv.setVisibility(hv ? View.GONE : View.VISIBLE);
        }
        for (Iterator<WeakReference<TextView>> it = trackedNetSpeedViews.iterator(); it.hasNext(); ) {
            TextView tv = it.next().get();
            if (tv == null) it.remove();
            else {
                applyNetSpeedLayoutStyle(tv); tv.setVisibility(ne ? View.VISIBLE : View.GONE);
                if (clockViewRef != null && clockViewRef.get() != null) tv.setTextColor(clockViewRef.get().getCurrentTextColor());
            }
        }
    }
    private static void registerLiveReceiver(Context ctx) {
        if (receiverRegistered || ctx == null) return;
        try {
            Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            IntentFilter f = new IntentFilter(ACTION_UPDATE_CONFIG);
            BroadcastReceiver r = new BroadcastReceiver() {
                @Override public void onReceive(Context c, Intent i) { new Handler(Looper.getMainLooper()).post(SignalHook::refreshAllLiveViews); }
            };
            if (Build.VERSION.SDK_INT >= 33) XposedHelpers.callMethod(appCtx, "registerReceiver", r, f, 2);
            else appCtx.registerReceiver(r, f);
            receiverRegistered = true;
        } catch (Throwable ignored) {}
}
                 private static boolean isValidLeftClock(TextView clock) {
        if (clock == null) return false;
        for (WeakReference<TextView> ref : trackedNetSpeedViews)
            if (ref.get() != null && ref.get().isAttachedToWindow()) return false;
        View curr = clock;
        while (curr != null) {
            int id = curr.getId();
            if (id != View.NO_ID) {
                try {
                    String n = curr.getResources().getResourceEntryName(id).toLowerCase();
                    if (n.contains("qs_") || n.contains("header") || n.contains("system_icons") || n.contains("end_side")) return false;
                } catch (Throwable ignored) {}
            }
            if (!(curr.getParent() instanceof View)) break;
            curr = (View) curr.getParent();
        }
        int[] loc = new int[2]; clock.getLocationOnScreen(loc);
        return loc[0] >= 0 && loc[0] < (clock.getResources().getDisplayMetrics().widthPixels / 2);
    }

    private static void setupNetSpeedView(final TextView clockView) {
        if (clockView == null) return;
        registerLiveReceiver(clockView.getContext());
        clockView.post(() -> {
            try {
                if (!isValidLeftClock(clockView)) return;
                clockViewRef = new WeakReference<>(clockView);
                View targetChild = clockView;
                ViewGroup parent = (clockView.getParent() instanceof ViewGroup) ? (ViewGroup) clockView.getParent() : null;
                while (parent != null && !(parent instanceof LinearLayout) && (parent.getParent() instanceof ViewGroup)) {
                    targetChild = parent; parent = (ViewGroup) parent.getParent();
                }
                if (parent == null || parent.findViewWithTag("fisbot69_netspeed") != null) return;
                TextView speedTv = new TextView(clockView.getContext());
                speedTv.setTag("fisbot69_netspeed"); speedTv.setText("0\nkB/s");
                speedTv.setTextColor(clockView.getCurrentTextColor());
                speedTv.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
                speedTv.setGravity(Gravity.CENTER); speedTv.setIncludeFontPadding(false);
                                speedTv.setPadding(16, 0, 10, 0); applyNetSpeedLayoutStyle(speedTv);
                speedTv.setVisibility(isNetSpeedEnabled() ? View.VISIBLE : View.GONE);
                int pos = parent.indexOfChild(targetChild);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
                lp.gravity = Gravity.CENTER_VERTICAL;
                parent.addView(speedTv, pos >= 0 ? pos + 1 : parent.getChildCount(), lp);
                trackView(trackedNetSpeedViews, speedTv);
                startSpeedMonitor();
            } catch (Throwable ignored) {}
        });
    }

    private static void startSpeedMonitor() {
        if (speedHandler != null) return;

    }

    private static void startSpeedMonitor() {

            } catch (Throwable ignored) {}
        });
    }

    private static void startSpeedMonitor() {

                          private static void startSpeedMonitor() {
        if (speedHandler != null) return;
        speedHandler = new Handler(Looper.getMainLooper());
        lastRxBytes = TrafficStats.getTotalRxBytes(); lastTxBytes = TrafficStats.getTotalTxBytes(); lastTimestamp = System.currentTimeMillis();
        speedHandler.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    boolean en = isNetSpeedEnabled(), hi = isNetSpeedHideIdle(); int m = getNetSpeedMode(), u = getNetSpeedUnit();
                    long now = System.currentTimeMillis(), cRx = TrafficStats.getTotalRxBytes(), cTx = TrafficStats.getTotalTxBytes();
                    long el = Math.max(200, now - lastTimestamp);
                    long rx = (Math.max(0, cRx - lastRxBytes) * 1000L) / el, tx = (Math.max(0, cTx - lastTxBytes) * 1000L) / el, tot = rx + tx;
                    lastRxBytes = cRx; lastTxBytes = cTx; lastTimestamp = now;
                    String fmt = formatInfinitySpeed(rx, tx, tot, m, u);
                    int col = (clockViewRef != null && clockViewRef.get() != null) ? clockViewRef.get().getCurrentTextColor() : Color.WHITE;
                    for (Iterator<WeakReference<TextView>> it = trackedNetSpeedViews.iterator(); it.hasNext(); ) {
                        TextView tv = it.next().get();
                        if (tv == null) it.remove();
                        else if (!en || (tot == 0 && hi)) tv.setVisibility(View.GONE);
                        else { tv.setVisibility(View.VISIBLE); tv.setText(fmt); tv.setTextColor(col); }
                    }
                } catch (Throwable ignored) {}
                speedHandler.postDelayed(this, 1000);
            }
        }, 1000);
    }

    private static String[] splitValueAndUnit(long bps, int u) {
        if (u == 1) {
            long b = bps * 8L;
            if (b < 1000) return new String[]{String.valueOf(b), "bps"};
            if (b < 1000000) { double k = b / 1000.0; return new String[]{String.format(Locale.US, k >= 100 ? "%.0f" : "%.1f", k), "kbps"}; }
            return new String[]{String.format(Locale.US, "%.1f", b / 1000000.0), "Mbps"};
        }
        if (bps < 1024) return new String[]{String.valueOf(bps), "B/s"};
        if (bps < 1048576) { double k = bps / 1024.0; return new String[]{String.format(Locale.US, k >= 100 ? "%.0f" : "%.1f", k), "kB/s"}; }
        return new String[]{String.format(Locale.US, "%.1f", bps / 1048576.0), "MB/s"};
    }

    private static String formatInfinitySpeed(long rx, long tx, long tot, int m, int u) {
        if (m == 2) { String[] up = splitValueAndUnit(tx, u), dn = splitValueAndUnit(rx, u); return "↑" + up[0] + " " + up[1] + "\n↓" + dn[0] + " " + dn[1]; }
        String[] p = splitValueAndUnit(tot, u);
        return m == 1 ? (p[0] + "\n" + p[1]) : (p[0] + " " + p[1]);
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.android.systemui".equals(lpparam.packageName)) return;
        try {
            XposedHelpers.findAndHookMethod("com.android.systemui.statusbar.policy.UserInfoControllerImpl$3", lpparam.classLoader, "doInBackground", Object[].class, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    try {
                        Context ctx = (Context) XposedHelpers.getObjectField(XposedHelpers.getSurroundingThis(p.thisObject), "mContext");
                        if (ctx != null && ctx.checkPermission("android.permission.READ_CONTACTS", Process.myPid(), Process.myUid()) != PackageManager.PERMISSION_GRANTED) p.setResult(null);
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}
        try {
            XposedHelpers.findAndHookMethod(XposedHelpers.findClass("com.android.systemui.statusbar.policy.Clock", lpparam.classLoader), "onAttachedToWindow", new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    try {
                        TextView c = (TextView) p.thisObject;
                        if (c.getId() != View.NO_ID && "clock".equals(c.getResources().getResourceEntryName(c.getId()))) setupNetSpeedView(c);
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}
        try {
            XposedHelpers.findAndHookMethod(Resources.class, "getDrawable", int.class, Resources.Theme.class, new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    try {
                        int id = (int) p.args[0]; if (id == 0) return;
                        if (isTargetMobileIconName(((Resources) p.thisObject).getResourceEntryName(id))) {
                            Drawable o = (Drawable) p.getResult();
                            p.setResult(createCustomSignalDrawable(o != null ? o.getIntrinsicWidth() : 64, o != null ? o.getIntrinsicHeight() : 42));
                        }
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}
        try {
                        XposedHelpers.findAndHookMethod(ImageView.class, "setImageResource", int.class, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    try {
                        ImageView iv = (ImageView) p.thisObject; registerLiveReceiver(iv.getContext());
                        int id = (int) p.args[0]; if (id == 0) return;
                        String n = iv.getResources().getResourceEntryName(id);
                        if (isVolteIconName(n)) { trackView(trackedVolteImages, iv); if (isHideVolte()) iv.setVisibility(View.GONE); return; }
                        if (isTargetMobileIconName(n)) { trackView(trackedSignalImages, iv); iv.setImageDrawable(createCustomSignalDrawable(68, 42)); p.setResult(null); }
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}
        try {
            XposedHelpers.findAndHookMethod(TextView.class, "setText", CharSequence.class, TextView.BufferType.class, boolean.class, int.class, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam p) {
                    try {
                        CharSequence t = (CharSequence) p.args[0];
                        if (t != null) {
                            String r = t.toString().trim();
                            if (r.equals("4G") || r.equals("4G+") || r.equals("LTE") || r.equals("LTE+")) {
                                TextView tv = (TextView) p.thisObject; registerLiveReceiver(tv.getContext());
                                trackView(trackedSignalTexts, tv); p.args[0] = getCustomLabel();
                                tv.setTextColor(getCustomColor()); tv.setTypeface(getCustomTypeface());
                            }
                        }
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}
    }
                                            }

        } catch (Throwable ignored) {}
    }
            }
              
