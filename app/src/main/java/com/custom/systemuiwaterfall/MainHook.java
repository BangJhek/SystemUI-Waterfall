package com.custom.systemuiwaterfall;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    // Jarak pinggir kiri & kanan dalam piksel (64px ≈ 24dp di layar 1080p)
    private static final int SIDE_PADDING_PX = 64;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!"com.android.systemui".equals(lpparam.packageName)) {
            return;
        }

        XC_MethodHook viewHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                try {
                    View view = (View) param.getClass().getField("thisObject").get(param);
                    int id = view.getId();
                    if (id == View.NO_ID) return;

                    Context ctx = view.getContext();
                    String entryName = ctx.getResources().getResourceEntryName(id);

                    if ("notification_panel".equals(entryName)
                            || "shared_notification_container".equals(entryName)) {
                        if (view.getPaddingLeft() != SIDE_PADDING_PX
                                || view.getPaddingRight() != SIDE_PADDING_PX) {
                            view.setPadding(
                                    SIDE_PADDING_PX,
                                    view.getPaddingTop(),
                                    SIDE_PADDING_PX,
                                    view.getPaddingBottom()
                            );
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        };

        XposedHelpers.findAndHookMethod(
                "android.view.View",
                lpparam.classLoader,
                "onLayout",
                boolean.class, int.class, int.class, int.class, int.class,
                viewHook
        );
    }
}
