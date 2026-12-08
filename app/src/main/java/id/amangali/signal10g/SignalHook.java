package id.amangali.signal10g;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import android.widget.TextView;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class SignalHook implements IXposedHookLoadPackage {

    private static final String PKG_NAME = "id.amangali.signal10g";
    private static final String PREFS_NAME = "signal_prefs";
    private static final String KEY_LABEL = "custom_signal_text";
    private static final String KEY_SIZE = "custom_signal_size";
    private static XSharedPreferences xPrefs;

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

    private static Drawable createCustomSignalDrawable(int widthPx, int heightPx) {
        final String label = getCustomLabel();
        final float scale = getCustomSizeScale();
        final int h = heightPx > 0 ? heightPx : 42;
        final float textSize = h * 0.78f * scale;

        final Paint measurePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        measurePaint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        measurePaint.setTextSize(textSize);
        final int textWidth = (int) Math.ceil(measurePaint.measureText(label)) + 8;
        final int w = Math.max(widthPx > 0 ? widthPx : 64, textWidth);

        return new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            public void draw(Canvas canvas) {
                paint.setColor(Color.WHITE);
                paint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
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
                paint.setColorFilter(colorFilter);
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

    private static boolean isTargetMobileIconName(String resName) {
        if (resName == null) return false;
        String lower = resName.toLowerCase();
        if (lower.contains("volte") || lower.contains("vowifi") || lower.contains("ims")) {
            return false;
        }
        return (lower.contains("4g") || lower.contains("lte"))
                && (lower.contains("mobiledata") || lower.contains("signal") || lower.contains("ic_"));
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.android.systemui".equals(lpparam.packageName)) {
            return;
        }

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
                                int id = (int) param.args[0];
                                if (id == 0) return;
                                String entryName = iv.getResources().getResourceEntryName(id);
                                if (isTargetMobileIconName(entryName)) {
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
                            CharSequence text = (CharSequence) param.args[0];
                            if (text != null) {
                                String raw = text.toString().trim();
                                if (raw.equals("4G") || raw.equals("4G+") || raw.equals("LTE") || raw.equals("LTE+")) {
                                    param.args[0] = getCustomLabel();
                                }
                            }
                        }
                    }
            );
        } catch (Throwable ignored) {
        }
    }
}
