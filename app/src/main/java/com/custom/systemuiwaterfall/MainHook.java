package com.custom.systemuiwaterfall;

import android.content.res.Resources;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    // Tambahan padding kiri-kanan QS dalam piksel (72px ≈ 26dp)
    private static final int SIDE_PADDING_PX = 72;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!"com.android.systemui".equals(lpparam.packageName)) {
            return;
        }

        XposedHelpers.findAndHookMethod(
            Resources.class,
            "getDimensionPixelSize",
            int.class,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    Resources res = (Resources) param.thisObject;
                    int id = (int) param.args[0];
                    try {
                        String name = res.getResourceEntryName(id);
                        if ("notification_side_paddings".equals(name)
                                || "qs_horizontal_margin".equals(name)
                                || "qqs_layout_margin_horizontal".equals(name)
                                || "qs_panel_padding_top".equals(name)) {
                            if (!"qs_panel_padding_top".equals(name)) {
                                param.setResult(SIDE_PADDING_PX);
                            }
                        } else if ("qs_panel_width".equals(name)
                                || "notification_panel_width".equals(name)) {
                            int screenWidth = res.getDisplayMetrics().widthPixels;
                            param.setResult(screenWidth - (SIDE_PADDING_PX * 2));
                        }
                    } catch (Throwable ignored) {}
                }
            }
        );
    }
}
