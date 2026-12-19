package com.custom.systemuiwaterfall;

import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.WindowInsets;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if ("com.android.systemui".equals(lpparam.packageName)
                || "android".equals(lpparam.packageName)) {
            return;
        }

        // 1. Bersihkan safeInset kiri-kanan pada getDisplayCutout()
        XposedHelpers.findAndHookMethod(
                "android.view.WindowInsets",
                lpparam.classLoader,
                "getDisplayCutout",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                        DisplayCutout orig = (DisplayCutout) param.getResult();
                        if (orig == null) return;

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            Insets cleanInsets = Insets.of(0, orig.getSafeInsetTop(), 0, orig.getSafeInsetBottom());
                            DisplayCutout cleanCutout = new DisplayCutout(
                                    cleanInsets,
                                    new Rect(),
                                    orig.getBoundingRectTop(),
                                    new Rect(),
                                    orig.getBoundingRectBottom(),
                                    Insets.NONE
                            );
                            param.setResult(cleanCutout);
                        }
                    }
                }
        );

        // 2. Bersihkan inset kiri-kanan pada getInsets(int) (untuk Android 15-17 / Gboard / Telegram)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            XposedHelpers.findAndHookMethod(
                    "android.view.WindowInsets",
                    lpparam.classLoader,
                    "getInsets",
                    int.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                            try {
                                Object[] args = (Object[]) param.getClass().getField("args").get(param);
                                int typeMask = (Integer) args[0];
                                if ((typeMask & WindowInsets.Type.displayCutout()) != 0) {
                                    Insets orig = (Insets) param.getResult();
                                    if (orig != null && (orig.left > 0 || orig.right > 0)) {
                                        param.setResult(Insets.of(0, orig.top, 0, orig.bottom));
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }
            );
        }
    }
}
