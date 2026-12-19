package com.custom.systemuiwaterfall;

import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.view.DisplayCutout;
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

        XposedHelpers.findAndHookMethod(
            "android.view.ViewRootImpl",
            lpparam.classLoader,
            "getDisplayCutout",
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    DisplayCutout original = (DisplayCutout) param.getResult();
                    int topInset = (original != null) ? original.getSafeInsetTop() : 0;
                    int bottomInset = (original != null) ? original.getSafeInsetBottom() : 0;
                    Rect topRect = (original != null && !original.getBoundingRects().isEmpty())
                            ? original.getBoundingRects().get(0) : new Rect();

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        Insets safeInsets = Insets.of(SIDE_PADDING_PX, topInset, SIDE_PADDING_PX, bottomInset);
                        Insets waterfallInsets = Insets.of(SIDE_PADDING_PX, 0, SIDE_PADDING_PX, 0);
                        DisplayCutout customCutout = new DisplayCutout(
                                safeInsets,
                                new Rect(0, 0, SIDE_PADDING_PX, 2400),
                                topRect,
                                new Rect(1000, 0, 1080, 2400),
                                new Rect(),
                                waterfallInsets
                        );
                        param.setResult(customCutout);
                    }
                }
            }
        );
    }
}
