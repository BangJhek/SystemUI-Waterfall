package com.custom.systemuiwaterfall;

import android.content.res.Resources;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    private static final int SIDE_PADDING_PX = 72;

    private static final Set<String> SIDE_PADDING_NAMES = new HashSet<>(Arrays.asList(
            "notification_side_paddings",
            "notification_panel_margin_horizontal",
            "qs_horizontal_margin",
            "qqs_layout_margin_horizontal",
            "qs_content_horizontal_padding",
            "qs_tiles_page_horizontal_margin",
            "qs_footer_horizontal_margin",
            "qs_header_horizontal_padding",
            "status_bar_padding_start",
            "status_bar_padding_end"
    ));

    private static final Set<String> PANEL_WIDTH_NAMES = new HashSet<>(Arrays.asList(
            "qs_panel_width",
            "notification_panel_width"
    ));

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!"com.android.systemui".equals(lpparam.packageName)) {
            return;
        }

        XC_MethodHook dimenHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                Resources res = (Resources) param.thisObject;
                int id = (Integer) param.args[0];
                try {
                    String name = res.getResourceEntryName(id);
                    if (SIDE_PADDING_NAMES.contains(name)) {
                        if (param.getResult() instanceof Float) {
                            param.setResult((float) SIDE_PADDING_PX);
                        } else {
                            param.setResult(SIDE_PADDING_PX);
                        }
                    } else if (PANEL_WIDTH_NAMES.contains(name)) {
                        int screenWidth = res.getDisplayMetrics().widthPixels;
                        int newWidth = screenWidth - (SIDE_PADDING_PX * 2);
                        if (param.getResult() instanceof Float) {
                            param.setResult((float) newWidth);
                        } else {
                            param.setResult(newWidth);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        };

        XposedHelpers.findAndHookMethod(
                "android.content.res.Resources",
                lpparam.classLoader,
                "getDimensionPixelSize",
                int.class,
                dimenHook
        );

        XposedHelpers.findAndHookMethod(
                "android.content.res.Resources",
                lpparam.classLoader,
                "getDimensionPixelOffset",
                int.class,
                dimenHook
        );

        XposedHelpers.findAndHookMethod(
                "android.content.res.Resources",
                lpparam.classLoader,
                "getDimension",
                int.class,
                dimenHook
        );
    }
}
