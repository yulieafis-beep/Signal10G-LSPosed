package id.amangali.signal10g;

import android.widget.TextView;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class SignalHook implements IXposedHookLoadPackage {

    private static final Set<String> TARGET_LABELS = new HashSet<>(
            Arrays.asList("4G", "4G+", "LTE", "LTE+", "4.5G")
    );

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.android.systemui".equals(lpparam.packageName)) {
            return;
        }

        // Hook 1: Pencegatan aman pada TextView di dalam proses SystemUI saja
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
                                if (TARGET_LABELS.contains(raw)) {
                                    param.args[0] = "10G";
                                }
                            }
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log("Signal10G TextView hook skip: " + t.getMessage());
        }

        // Hook 2: Pencegatan pemetaan ikon jaringan seluler modern (Android 14-17)
        String[] mappingClasses = new String[]{
                "com.android.settingslib.mobile.MobileMappings",
                "com.android.systemui.statusbar.pipeline.mobile.data.model.NetworkNameModel",
                "com.android.systemui.statusbar.policy.MobileSignalController"
        };

        for (String clsName : mappingClasses) {
            try {
                Class<?> cls = XposedHelpers.findClassIfExists(clsName, lpparam.classLoader);
                if (cls != null) {
                    XposedBridge.hookAllMethods(cls, "toString", new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            Object res = param.getResult();
                            if (res instanceof String) {
                                String str = (String) res;
                                if (str.contains("4G+")) {
                                    param.setResult(str.replace("4G+", "10G"));
                                } else if (str.contains("4G")) {
                                    param.setResult(str.replace("4G", "10G"));
                                }
                            }
                        }
                    });
                }
            } catch (Throwable ignored) {
            }
        }
    }
}
