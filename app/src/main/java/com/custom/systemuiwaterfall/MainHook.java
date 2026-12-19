package com.custom.systemuiwaterfall;

import android.content.res.Resources;
import android.util.TypedValue;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    // Sama persis dengan bawaan ROM (20.000000dp)
    private static final float WATERFALL_EDGE_DP = 20.0f;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!"com.android.systemui".equals(lpparam.packageName)) {
            return;
        }

        XC_MethodHook waterfallDimenHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                try {
                    Resources res = (Resources) param.getClass().getField("thisObject").get(param);
                    Object[] args = (Object[]) param.getClass().getField("args").get(param);
                    int id = (Integer) args[0];

                    String name = res.getResourceEntryName(id);
                    if ("waterfall_display_left_edge_size".equals(name)
                            || "waterfall_display_right_edge_size".equals(name)) {
                        float px = TypedValue.applyDimension(
                                TypedValue.COMPLEX_UNIT_DIP,
                                WATERFALL_EDGE_DP,
                                res.getDisplayMetrics()
                        );
                        if (param.getResult() instanceof Float) {
                            param.setResult(px);
                        } else {
                            param.setResult(Math.round(px));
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
                waterfallDimenHook
        );

        XposedHelpers.findAndHookMethod(
                "android.content.res.Resources",
                lpparam.classLoader,
                "getDimensionPixelOffset",
                int.class,
                waterfallDimenHook
        );

        XposedHelpers.findAndHookMethod(
                "android.content.res.Resources",
                lpparam.classLoader,
                "getDimension",
                int.class,
                waterfallDimenHook
        );
    }
}
