package com.custom.systemuiwaterfall;

import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.view.Display;
import android.view.DisplayCutout;
import android.view.WindowInsets;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    // Ketebalan padding kiri-kanan (72px ≈ 26dp di Galaxy A54)
    private static final int SIDE_PADDING_PX = 72;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!"com.android.systemui".equals(lpparam.packageName)) {
            return;
        }

        XC_MethodHook cutoutHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                DisplayCutout original = (DisplayCutout) param.getResult();
                param.setResult(createWaterfallCutout(original));
            }
        };

        try {
            XposedHelpers.findAndHookMethod(
                WindowInsets.class.getName(),
                lpparam.classLoader,
                "getDisplayCutout",
                cutoutHook
            );
        } catch (Throwable ignored) {}

        try {
            XposedHelpers.findAndHookMethod(
                Display.class.getName(),
                lpparam.classLoader,
                "getCutout",
                cutoutHook
            );
        } catch (Throwable ignored) {}
    }

    private DisplayCutout createWaterfallCutout(DisplayCutout original) {
        int topInset = (original != null) ? original.getSafeInsetTop() : 0;
        int bottomInset = (original != null) ? original.getSafeInsetBottom() : 0;
        Rect topRect = (original != null && !original.getBoundingRects().isEmpty())
                ? original.getBoundingRects().get(0) : new Rect();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Insets safeInsets = Insets.of(SIDE_PADDING_PX, topInset, SIDE_PADDING_PX, bottomInset);
            Insets waterfallInsets = Insets.of(SIDE_PADDING_PX, 0, SIDE_PADDING_PX, 0);
            return new DisplayCutout(
                    safeInsets,
                    new Rect(0, 0, SIDE_PADDING_PX, 2400),
                    topRect,
                    new Rect(1008, 0, 1080, 2400),
                    new Rect(),
                    waterfallInsets
            );
        }
        return original;
    }
}
